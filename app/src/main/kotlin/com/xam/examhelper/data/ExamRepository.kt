package com.xam.examhelper.data

import android.content.Context
import android.content.SharedPreferences
import android.util.JsonReader
import android.util.JsonToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStreamReader
import java.time.LocalDate

class ExamRepository(context: Context) {
    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences("xam_progress_prefs", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _papers = MutableStateFlow<List<ExamPaper>>(emptyList())
    val papers: StateFlow<List<ExamPaper>> = _papers.asStateFlow()

    private val _questions = MutableStateFlow<List<Question>>(emptyList())
    val questions: StateFlow<List<Question>> = _questions.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _progress = MutableStateFlow(loadProgress())
    val progress: StateFlow<UserProgress> = _progress.asStateFlow()

    private val _notes = MutableStateFlow(NotesCatalog.notes)
    val notes: StateFlow<List<RevisionNote>> = _notes.asStateFlow()

    init {
        loadPyqs()
        loadNotes()
    }

    private fun loadPyqs() {
        scope.launch {
            try {
                val loadedPapers = mutableListOf<ExamPaper>()
                val loadedQuestions = mutableListOf<Question>()

                listOf("pyqs.json", "eng_pyqs.json").forEach { assetName ->
                    try {
                        JsonReader(InputStreamReader(appContext.assets.open(assetName), Charsets.UTF_8)).use { reader ->
                            reader.beginObject()
                            while (reader.hasNext()) {
                                when (reader.nextName()) {
                                    "papers" -> readPapersArray(reader, loadedPapers)
                                    "questions" -> readQuestionsArray(reader, loadedQuestions)
                                    else -> reader.skipValue()
                                }
                            }
                            reader.endObject()
                        }
                    } catch (_: Exception) {
                        // Ignore missing optional asset
                    }
                }

                val trustworthy = loadedQuestions
                    .distinctBy { it.id }
                    .filter(::isTrustworthyQuestion)
                val byPaper = trustworthy.groupBy { it.paperId }
                _papers.value = loadedPapers
                    .mapNotNull { p ->
                        val pQs = byPaper[p.id].orEmpty()
                        if (pQs.isEmpty()) null
                        else p.copy(
                            questionCount = pQs.size,
                            isVerifiedComplete = isVerifiedCompletePaper(p, pQs),
                        )
                    }
                _questions.value = trustworthy
            } catch (_: Exception) {
                // Keep empty lists on failure
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun readPapersArray(reader: JsonReader, out: MutableList<ExamPaper>) {
        reader.beginArray()
        while (reader.hasNext()) {
            var id = ""
            var exam = ""
            var title = ""
            var year = 0
            var durationMinutes = 0
            var questionCount = 0
            reader.beginObject()
            while (reader.hasNext()) {
                when (reader.nextName()) {
                    "id" -> id = reader.nextString()
                    "exam" -> exam = reader.nextString()
                    "title" -> title = reader.nextString()
                    "year" -> year = reader.nextInt()
                    "durationMinutes" -> durationMinutes = reader.nextInt()
                    "questionCount" -> questionCount = reader.nextInt()
                    else -> reader.skipValue()
                }
            }
            reader.endObject()
            out.add(ExamPaper(id, exam, title, year, durationMinutes, questionCount))
        }
        reader.endArray()
    }

    private fun readQuestionsArray(reader: JsonReader, out: MutableList<Question>) {
        reader.beginArray()
        while (reader.hasNext()) {
            var id = ""
            var exam = ""
            var paperId = ""
            var year = 0
            var questionNumber = 0
            var subject = ""
            var chapter = ""
            var difficulty = "Moderate"
            var question = ""
            var options = emptyList<String>()
            var correctIndex = 0
            var solution = ""
            var numericalAnswer: String? = null
            var questionImage: String? = null
            var acceptedIndices = emptyList<Int>()
            var isQuarantined = false
            reader.beginObject()
            while (reader.hasNext()) {
                when (reader.nextName()) {
                    "id" -> id = reader.nextString()
                    "exam" -> exam = reader.nextString()
                    "paperId" -> paperId = reader.nextString()
                    "year" -> year = reader.nextInt()
                    "questionNumber" -> questionNumber = reader.nextInt()
                    "subject" -> subject = reader.nextString()
                    "chapter" -> chapter = reader.nextString()
                    "difficulty" -> difficulty = reader.nextString()
                    "question" -> question = reader.nextString()
                    "options" -> options = readStringArray(reader)
                    "correctIndex" -> correctIndex = reader.nextInt()
                    "solution" -> solution = reader.nextString()
                    "numericalAnswer" -> numericalAnswer = if (reader.peek() == JsonToken.NULL) { reader.nextNull(); null } else reader.nextString()
                    "questionImage" -> questionImage = if (reader.peek() == JsonToken.NULL) { reader.nextNull(); null } else reader.nextString()
                    "acceptedIndices" -> acceptedIndices = readIntArray(reader)
                    "isQuarantined" -> isQuarantined = reader.nextBoolean()
                    else -> reader.skipValue()
                }
            }
            reader.endObject()
            out.add(
                Question(
                    id = id,
                    exam = exam,
                    paperId = paperId,
                    year = year,
                    questionNumber = questionNumber,
                    subject = subject,
                    chapter = chapter,
                    difficulty = difficulty,
                    question = question,
                    options = options,
                    correctIndex = correctIndex,
                    solution = solution,
                    numericalAnswer = numericalAnswer,
                    questionImage = questionImage,
                    acceptedIndices = acceptedIndices,
                    isQuarantined = isQuarantined,
                )
            )
        }
        reader.endArray()
    }

    private fun readStringArray(reader: JsonReader): List<String> {
        val list = mutableListOf<String>()
        reader.beginArray()
        while (reader.hasNext()) {
            list.add(reader.nextString())
        }
        reader.endArray()
        return list
    }

    private fun loadNotes() {
        scope.launch {
            try {
                val loaded = mutableListOf<RevisionNote>()
                JsonReader(InputStreamReader(appContext.assets.open("notes.json"), Charsets.UTF_8)).use { reader ->
                    reader.beginObject()
                    while (reader.hasNext()) {
                        if (reader.nextName() == "notes") {
                            reader.beginArray()
                            while (reader.hasNext()) {
                                var id = ""
                                var subject = ""
                                var chapter = ""
                                var title = ""
                                var summary = ""
                                var formulas = emptyList<String>()
                                var keyPoints = emptyList<String>()
                                var fullGuide = ""
                                var readTimeMinutes = 12
                                reader.beginObject()
                                while (reader.hasNext()) {
                                    when (reader.nextName()) {
                                        "id" -> id = reader.nextString()
                                        "subject" -> subject = reader.nextString()
                                        "chapter" -> chapter = reader.nextString()
                                        "title" -> title = reader.nextString()
                                        "summary" -> summary = reader.nextString()
                                        "formulas" -> formulas = readStringArray(reader)
                                        "keyPoints" -> keyPoints = readStringArray(reader)
                                        "fullGuide" -> fullGuide = reader.nextString()
                                        "readTimeMinutes" -> readTimeMinutes = reader.nextInt()
                                        else -> reader.skipValue()
                                    }
                                }
                                reader.endObject()
                                loaded.add(
                                    RevisionNote(
                                        id = id,
                                        subject = subject,
                                        chapter = chapter,
                                        title = title,
                                        summary = summary,
                                        formulas = formulas,
                                        keyPoints = keyPoints,
                                        fullGuide = fullGuide,
                                        readTimeMinutes = readTimeMinutes,
                                    )
                                )
                            }
                            reader.endArray()
                        } else {
                            reader.skipValue()
                        }
                    }
                    reader.endObject()
                }
                val loadedKeys = loaded.map { "${it.subject}|${it.chapter}" }.toSet()
                val remaining = NotesCatalog.notes.filter {
                    !it.subject.equals("Physics", ignoreCase = true) &&
                        "${it.subject}|${it.chapter}" !in loadedKeys
                }
                _notes.value = loaded + remaining
            } catch (_: Exception) {
                // Fallback to NotesCatalog
            }
        }
    }

    private fun loadMap(key: String): Map<String, String> {
        val raw = prefs.getString(key, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { k -> put(k, obj.getString(k)) }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun saveMap(key: String, map: Map<String, String>) {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        prefs.edit().putString(key, obj.toString()).apply()
    }

    private fun loadProgress(): UserProgress {
        val examName = prefs.getString("selected_exam", ExamType.NEET.name) ?: ExamType.NEET.name
        val exam = ExamType.entries.find { it.name == examName } ?: ExamType.NEET
        val todayIndex = (LocalDate.now().dayOfWeek.value - 1).coerceIn(0, 6)
        val defaultDays = setOf(todayIndex.toString())
        val dayIndices = (prefs.getStringSet("practiced_days", defaultDays) ?: defaultDays)
            .mapNotNull { it.toIntOrNull() }
            .toSet()

        val tagsRaw = loadMap("bookmark_tags")
        val tags = tagsRaw.mapNotNull { (qid, name) ->
            BookmarkTag.entries.find { it.name == name }?.let { qid to it }
        }.toMap()

        val lastIdxRaw = loadMap("chapter_last_idx")
        val lastIdx = lastIdxRaw.mapNotNull { (k, v) ->
            v.toIntOrNull()?.let { k to it }
        }.toMap()

        val todayKey = LocalDate.now().toString()
        val storedDateKey = prefs.getString("today_date_key", "") ?: ""
        val todaySolved = if (storedDateKey == todayKey) prefs.getInt("today_solved_count", 0) else 0

        return UserProgress(
            hasCompletedOnboarding = prefs.getBoolean("onboarded", false),
            selectedExam = exam,
            userName = prefs.getString("user_name", "") ?: "",
            currentClass = prefs.getString("current_class", "12th") ?: "12th",
            targetYear = prefs.getInt("target_year", 2027),
            userState = prefs.getString("user_state", "Maharashtra") ?: "Maharashtra",
            targetScoreLabel = prefs.getString("target_score_label", "650+ / 720") ?: "650+ / 720",
            dailyGoalTarget = prefs.getInt("daily_goal_target", 30),
            todayDateKey = todayKey,
            todaySolvedCount = todaySolved,
            isDarkAtmospheric = prefs.getBoolean("dark_atmospheric", false),
            solvedQuestionIds = prefs.getStringSet("solved_q", emptySet())?.toSet() ?: emptySet(),
            correctQuestionIds = prefs.getStringSet("correct_q", emptySet())?.toSet() ?: emptySet(),
            blurQuestionIds = prefs.getStringSet("blur_q", emptySet())?.toSet() ?: emptySet(),
            bookmarkedQuestionIds = prefs.getStringSet("bookmarked_q", emptySet())?.toSet() ?: emptySet(),
            bookmarkTags = tags,
            questionNotes = loadMap("question_notes"),
            memoryDueDates = loadMap("memory_due_dates"),
            dailyActivityCounts = loadMap("daily_activity_counts").mapNotNull { (k, v) -> v.toIntOrNull()?.let { k to it } }.toMap(),
            mockHistory = loadMockHistory(),
            chapterLastIndex = lastIdx,
            totalTimeSeconds = prefs.getLong("total_time_sec", 0L),
            readNoteIds = prefs.getStringSet("read_notes", emptySet())?.toSet() ?: emptySet(),
            practicedDayIndices = dayIndices,
            focusSubject = prefs.getString("focus_subject", "Physics") ?: "Physics",
            focusChapter = prefs.getString("focus_chapter", "Electrostatics") ?: "Electrostatics",
        )
    }

    fun completeOnboarding(
        exam: ExamType,
        userName: String = "",
        currentClass: String = "12th",
        targetYear: Int = 2027,
        userState: String = "Maharashtra",
        targetScoreLabel: String = "650+ / 720",
        dailyGoalTarget: Int = 30,
    ) {
        val cleanName = userName.trim()
        val cleanGoal = dailyGoalTarget.coerceIn(5, 200)
        val firstSubject = exam.subjects.first()
        val firstChapter = NeetSyllabus.chapters.firstOrNull { it.subject == firstSubject }?.name
            ?: _notes.value.firstOrNull { it.subject == firstSubject }?.chapter
            ?: "General $firstSubject"
        _progress.update {
            it.copy(
                hasCompletedOnboarding = true,
                selectedExam = exam,
                userName = cleanName,
                currentClass = currentClass,
                targetYear = targetYear,
                userState = userState,
                targetScoreLabel = targetScoreLabel,
                dailyGoalTarget = cleanGoal,
                focusSubject = firstSubject,
                focusChapter = firstChapter,
            )
        }
        prefs.edit()
            .putBoolean("onboarded", true)
            .putString("selected_exam", exam.name)
            .putString("user_name", cleanName)
            .putString("current_class", currentClass)
            .putInt("target_year", targetYear)
            .putString("user_state", userState)
            .putString("target_score_label", targetScoreLabel)
            .putInt("daily_goal_target", cleanGoal)
            .putString("focus_subject", firstSubject)
            .putString("focus_chapter", firstChapter)
            .apply()
    }

    fun selectExam(exam: ExamType) {
        _progress.update { it.copy(selectedExam = exam) }
        prefs.edit().putString("selected_exam", exam.name).apply()
    }

    fun toggleTheme() {
        val next = !_progress.value.isDarkAtmospheric
        _progress.update { it.copy(isDarkAtmospheric = next) }
        prefs.edit().putBoolean("dark_atmospheric", next).apply()
    }

    fun recordQuestionAttempt(question: Question, isCorrect: Boolean, elapsedSeconds: Int = 0) {
        val today = LocalDate.now()
        val todayKey = today.toString()
        val todayIndex = (today.dayOfWeek.value - 1).coerceIn(0, 6)
        _progress.update { cur ->
            val isNewAttempt = question.id !in cur.solvedQuestionIds
            val newSolved = cur.solvedQuestionIds + question.id
            val newCorrect = if (isCorrect) {
                cur.correctQuestionIds + question.id
            } else {
                cur.correctQuestionIds - question.id
            }
            val newBlur = when {
                elapsedSeconds > 90 -> cur.blurQuestionIds + question.id
                isCorrect && elapsedSeconds in 1..60 -> cur.blurQuestionIds - question.id
                else -> cur.blurQuestionIds
            }
            val baseTodayCount = if (cur.todayDateKey == todayKey) cur.todaySolvedCount else 0
            val newTodayCount = if (isNewAttempt || cur.todayDateKey != todayKey) baseTodayCount + 1 else baseTodayCount
            val newDays = cur.practicedDayIndices + todayIndex
            val newDailyActivity = cur.dailyActivityCounts + (todayKey to ((cur.dailyActivityCounts[todayKey] ?: 0) + 1))
            val newTime = cur.totalTimeSeconds + elapsedSeconds.coerceIn(0, 600)
            saveMap("daily_activity_counts", newDailyActivity.mapValues { it.value.toString() })
            prefs.edit()
                .putStringSet("solved_q", newSolved)
                .putStringSet("correct_q", newCorrect)
                .putStringSet("blur_q", newBlur)
                .putString("today_date_key", todayKey)
                .putInt("today_solved_count", newTodayCount)
                .putStringSet("practiced_days", newDays.map { it.toString() }.toSet())
                .putLong("total_time_sec", newTime)
                .putString("focus_subject", question.subject)
                .putString("focus_chapter", question.chapter)
                .apply()
            cur.copy(
                solvedQuestionIds = newSolved,
                correctQuestionIds = newCorrect,
                blurQuestionIds = newBlur,
                todayDateKey = todayKey,
                todaySolvedCount = newTodayCount,
                practicedDayIndices = newDays,
                dailyActivityCounts = newDailyActivity,
                totalTimeSeconds = newTime,
                focusSubject = question.subject,
                focusChapter = question.chapter,
            )
        }
    }

    fun saveChapterPosition(key: String, index: Int) {
        _progress.update { cur ->
            val updated = cur.chapterLastIndex + (key to index)
            saveMap("chapter_last_idx", updated.mapValues { it.value.toString() })
            cur.copy(chapterLastIndex = updated)
        }
    }

    fun getChapterPosition(key: String): Int = _progress.value.chapterLastIndex[key] ?: 0

    fun toggleBookmark(questionId: String, tag: BookmarkTag = BookmarkTag.IMPORTANT) {
        _progress.update { cur ->
            val removing = questionId in cur.bookmarkedQuestionIds && cur.bookmarkTags[questionId] == tag
            val updatedIds = if (removing) {
                cur.bookmarkedQuestionIds - questionId
            } else {
                cur.bookmarkedQuestionIds + questionId
            }
            val updatedTags = if (removing) {
                cur.bookmarkTags - questionId
            } else {
                cur.bookmarkTags + (questionId to tag)
            }
            prefs.edit().putStringSet("bookmarked_q", updatedIds).apply()
            saveMap("bookmark_tags", updatedTags.mapValues { it.value.name })
            cur.copy(bookmarkedQuestionIds = updatedIds, bookmarkTags = updatedTags)
        }
    }

    fun setBookmarkTag(questionId: String, tag: BookmarkTag) {
        _progress.update { cur ->
            val updatedIds = cur.bookmarkedQuestionIds + questionId
            val updatedTags = cur.bookmarkTags + (questionId to tag)
            prefs.edit().putStringSet("bookmarked_q", updatedIds).apply()
            saveMap("bookmark_tags", updatedTags.mapValues { it.value.name })
            cur.copy(bookmarkedQuestionIds = updatedIds, bookmarkTags = updatedTags)
        }
    }

    fun saveQuestionNote(questionId: String, note: String) {
        val trimmed = note.trim()
        _progress.update { cur ->
            val updated = if (trimmed.isEmpty()) {
                cur.questionNotes - questionId
            } else {
                cur.questionNotes + (questionId to trimmed)
            }
            saveMap("question_notes", updated)
            cur.copy(questionNotes = updated)
        }
    }

    fun toggleNoteRead(noteId: String) {
        val todayIndex = (LocalDate.now().dayOfWeek.value - 1).coerceIn(0, 6)
        _progress.update { cur ->
            val updated = if (noteId in cur.readNoteIds) {
                cur.readNoteIds - noteId
            } else {
                cur.readNoteIds + noteId
            }
            val newDays = cur.practicedDayIndices + todayIndex
            prefs.edit()
                .putStringSet("read_notes", updated)
                .putStringSet("practiced_days", newDays.map { it.toString() }.toSet())
                .apply()
            cur.copy(readNoteIds = updated, practicedDayIndices = newDays)
        }
    }

    private fun examQuestions(): List<Question> {
        val target = _progress.value.selectedExam.name
        return _questions.value.filter { it.exam == target }
    }

    fun getChapterSummaries(subject: String): List<ChapterSummary> {
        val cur = _progress.value
        val solved = cur.solvedQuestionIds
        val correct = cur.correctQuestionIds
        val byChapter = examQuestions()
            .filter { it.subject.equals(subject, ignoreCase = true) }
            .groupBy { it.chapter }

        val syllabus = if (cur.selectedExam == ExamType.NEET) {
            NeetSyllabus.chapters.filter { it.subject.equals(subject, ignoreCase = true) }
        } else {
            emptyList()
        }
        if (syllabus.isNotEmpty()) {
            return syllabus.map { sc ->
                val qs = byChapter[sc.name].orEmpty()
                val sCount = qs.count { it.id in solved }
                val cCount = qs.count { it.id in correct }
                val wCount = sCount - cCount
                val weak = sCount >= 3 && (cCount * 100 / sCount) < 60
                ChapterSummary(
                    number = sc.number,
                    subject = sc.subject,
                    chapter = sc.name,
                    classLevel = sc.classLevel,
                    isRemoved = sc.isRemoved,
                    totalQuestions = qs.size,
                    solvedCount = sCount,
                    correctCount = cCount,
                    wrongCount = wCount,
                    isWeak = weak,
                    q2026Count = qs.count { it.year == 2026 },
                    q2025Count = qs.count { it.year == 2025 },
                )
            }
        }
        return byChapter.entries.mapIndexed { idx, (chapter, qs) ->
            val sCount = qs.count { it.id in solved }
            val cCount = qs.count { it.id in correct }
            val wCount = sCount - cCount
            ChapterSummary(
                number = idx + 1,
                subject = subject,
                chapter = chapter,
                classLevel = NeetSyllabus.classLevelFor(subject, chapter),
                isRemoved = false,
                totalQuestions = qs.size,
                solvedCount = sCount,
                correctCount = cCount,
                wrongCount = wCount,
                isWeak = sCount >= 3 && (cCount * 100 / sCount) < 60,
                q2026Count = qs.count { it.year == 2026 },
                q2025Count = qs.count { it.year == 2025 },
            )
        }
    }

    fun getQuestionsForChapter(
        subject: String,
        chapter: String,
        difficultyFilter: String? = null,
        practiceFilter: PracticeFilter = PracticeFilter.ALL,
    ): List<Question> {
        val cur = _progress.value
        return examQuestions().filter { q ->
            val matchBase = q.subject.equals(subject, ignoreCase = true) &&
                q.chapter == chapter &&
                (difficultyFilter == null || q.difficulty.equals(difficultyFilter, ignoreCase = true))
            if (!matchBase) return@filter false
            when (practiceFilter) {
                PracticeFilter.ALL -> true
                PracticeFilter.UNATTEMPTED -> q.id !in cur.solvedQuestionIds
                PracticeFilter.WRONG -> q.id in cur.solvedQuestionIds && q.id !in cur.correctQuestionIds
                PracticeFilter.RECENT -> q.year >= 2020
            }
        }.sortedByDescending { it.year }
    }

    fun buildCustomTestQuestions(
        subject: String,
        chapters: Set<String>,
        count: Int,
        unattemptedOnly: Boolean,
    ): List<Question> {
        val solved = _progress.value.solvedQuestionIds
        val pool = examQuestions().filter { q ->
            q.subject.equals(subject, ignoreCase = true) &&
                (chapters.isEmpty() || q.chapter in chapters) &&
                (!unattemptedOnly || q.id !in solved)
        }
        return pool.shuffled().take(count)
    }

    fun getQuestionsForPaper(paperId: String): List<Question> =
        _questions.value.filter { it.paperId == paperId }.sortedBy { it.questionNumber }

    fun getSubjectQuestionCounts(): Map<String, Int> =
        examQuestions().groupingBy { it.subject }.eachCount()

    fun getBookmarkedQuestions(tagFilter: BookmarkTag? = null): List<Question> {
        val cur = _progress.value
        return _questions.value.filter { q ->
            q.id in cur.bookmarkedQuestionIds &&
                (tagFilter == null || cur.bookmarkTags[q.id] == tagFilter)
        }
    }

    fun getMistakeQuestions(): List<Question> {
        val cur = _progress.value
        val mistakeIds = cur.solvedQuestionIds - cur.correctQuestionIds
        return _questions.value.filter { it.id in mistakeIds }
    }

    fun getBlurQuestions(): List<Question> {
        val cur = _progress.value
        return _questions.value.filter { it.id in cur.blurQuestionIds }
    }

    fun updateProfile(
        userName: String,
        exam: ExamType,
        currentClass: String,
        targetYear: Int,
        dailyGoalTarget: Int,
    ) {
        val cleanName = userName.trim()
        val cleanGoal = dailyGoalTarget.coerceIn(5, 200)
        _progress.update {
            it.copy(
                userName = cleanName,
                selectedExam = exam,
                currentClass = currentClass,
                targetYear = targetYear,
                dailyGoalTarget = cleanGoal,
            )
        }
        prefs.edit()
            .putString("user_name", cleanName)
            .putString("selected_exam", exam.name)
            .putString("current_class", currentClass)
            .putInt("target_year", targetYear)
            .putInt("daily_goal_target", cleanGoal)
            .apply()
    }

    fun scheduleMemoryReview(questionId: String, daysFromNow: Int) {
        val due = LocalDate.now().plusDays(daysFromNow.toLong().coerceAtLeast(1L)).toString()
        _progress.update { cur ->
            val updatedIds = cur.bookmarkedQuestionIds + questionId
            val updatedDue = cur.memoryDueDates + (questionId to due)
            prefs.edit().putStringSet("bookmarked_q", updatedIds).apply()
            saveMap("memory_due_dates", updatedDue)
            cur.copy(bookmarkedQuestionIds = updatedIds, memoryDueDates = updatedDue)
        }
    }

    fun getDueMemoryVaultQuestions(subject: String = "All"): List<Question> {
        val cur = _progress.value
        val today = LocalDate.now().toString()
        return _questions.value.filter { q ->
            q.id in cur.bookmarkedQuestionIds &&
                (subject == "All" || q.subject.equals(subject, ignoreCase = true)) &&
                (cur.memoryDueDates[q.id]?.let { it <= today } ?: true)
        }
    }

    fun recordMockAttempt(attempt: MockAttempt) {
        _progress.update { cur ->
            val updated = (listOf(attempt) + cur.mockHistory).take(40)
            saveMockHistory(updated)
            cur.copy(mockHistory = updated)
        }
    }

    private fun loadMockHistory(): List<MockAttempt> {
        val raw = prefs.getString("mock_history_json", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val ansObj = o.optJSONObject("answers")
                    val ansMap = buildMap<String, Int> {
                        ansObj?.keys()?.forEach { k -> put(k, ansObj.getInt(k)) }
                    }
                    val numAnsObj = o.optJSONObject("numericalAnswers")
                    val numAnsMap = buildMap<String, String> {
                        numAnsObj?.keys()?.forEach { k -> put(k, numAnsObj.getString(k)) }
                    }
                    add(
                        MockAttempt(
                            id = o.getString("id"),
                            paperId = o.getString("paperId"),
                            paperTitle = o.getString("paperTitle"),
                            timestampMs = o.getLong("timestampMs"),
                            score = o.getInt("score"),
                            maxScore = o.getInt("maxScore"),
                            correct = o.getInt("correct"),
                            wrong = o.getInt("wrong"),
                            skipped = o.getInt("skipped"),
                            accuracyPercent = o.getInt("accuracyPercent"),
                            timeSpentSeconds = o.getInt("timeSpentSeconds"),
                            answers = ansMap,
                            numericalAnswers = numAnsMap,
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveMockHistory(list: List<MockAttempt>) {
        val arr = JSONArray()
        list.forEach { a ->
            arr.put(
                JSONObject().apply {
                    put("id", a.id)
                    put("paperId", a.paperId)
                    put("paperTitle", a.paperTitle)
                    put("timestampMs", a.timestampMs)
                    put("score", a.score)
                    put("maxScore", a.maxScore)
                    put("correct", a.correct)
                    put("wrong", a.wrong)
                    put("skipped", a.skipped)
                    put("accuracyPercent", a.accuracyPercent)
                    put("timeSpentSeconds", a.timeSpentSeconds)
                    val ansObj = JSONObject()
                    a.answers.forEach { (k, v) -> ansObj.put(k, v) }
                    put("answers", ansObj)
                    val numAnsObj = JSONObject()
                    a.numericalAnswers.forEach { (k, v) -> numAnsObj.put(k, v) }
                    put("numericalAnswers", numAnsObj)
                }
            )
        }
        prefs.edit().putString("mock_history_json", arr.toString()).apply()
    }

    fun exportProgressJson(): String {
        val cur = _progress.value
        val root = JSONObject().apply {
            put("version", 1)
            put("userName", cur.userName)
            put("selectedExam", cur.selectedExam.name)
            put("currentClass", cur.currentClass)
            put("targetYear", cur.targetYear)
            put("dailyGoalTarget", cur.dailyGoalTarget)
            put("totalTimeSeconds", cur.totalTimeSeconds)
            put("solvedQuestionIds", JSONArray(cur.solvedQuestionIds.toList()))
            put("correctQuestionIds", JSONArray(cur.correctQuestionIds.toList()))
            put("blurQuestionIds", JSONArray(cur.blurQuestionIds.toList()))
            put("bookmarkedQuestionIds", JSONArray(cur.bookmarkedQuestionIds.toList()))
            put("bookmarkTags", JSONObject(cur.bookmarkTags.mapValues { it.value.name }))
            put("questionNotes", JSONObject(cur.questionNotes))
            put("memoryDueDates", JSONObject(cur.memoryDueDates))
            val histArr = JSONArray()
            cur.mockHistory.forEach { a ->
                histArr.put(
                    JSONObject().apply {
                        put("id", a.id)
                        put("paperId", a.paperId)
                        put("paperTitle", a.paperTitle)
                        put("timestampMs", a.timestampMs)
                        put("score", a.score)
                        put("maxScore", a.maxScore)
                        put("correct", a.correct)
                        put("wrong", a.wrong)
                        put("skipped", a.skipped)
                        put("accuracyPercent", a.accuracyPercent)
                        put("timeSpentSeconds", a.timeSpentSeconds)
                        put("answers", JSONObject(a.answers))
                        put("numericalAnswers", JSONObject(a.numericalAnswers))
                    }
                )
            }
            put("mockHistory", histArr)
        }
        return root.toString(2)
    }

    fun importProgressJson(raw: String): Boolean {
        return try {
            val root = JSONObject(raw)
            fun strSet(key: String): Set<String> {
                val arr = root.optJSONArray(key) ?: return emptySet()
                return buildSet {
                    for (i in 0 until arr.length()) add(arr.getString(i))
                }
            }
            fun strMap(key: String): Map<String, String> {
                val obj = root.optJSONObject(key) ?: return emptyMap()
                return buildMap { obj.keys().forEach { k -> put(k, obj.getString(k)) } }
            }

            val examName = root.optString("selectedExam", ExamType.NEET.name)
            val exam = ExamType.entries.find { it.name == examName } ?: ExamType.NEET
            val userName = root.optString("userName", "")
            val currentClass = root.optString("currentClass", "12th")
            val targetYear = root.optInt("targetYear", 2027)
            val dailyGoal = root.optInt("dailyGoalTarget", 30).coerceIn(5, 200)
            val totalTime = root.optLong("totalTimeSeconds", 0L)

            val solved = strSet("solvedQuestionIds")
            val correct = strSet("correctQuestionIds")
            val blur = strSet("blurQuestionIds")
            val bookmarked = strSet("bookmarkedQuestionIds")
            val tagsRaw = strMap("bookmarkTags")
            val tags = tagsRaw.mapNotNull { (qid, name) ->
                BookmarkTag.entries.find { it.name == name }?.let { qid to it }
            }.toMap()
            val notesMap = strMap("questionNotes")
            val dueMap = strMap("memoryDueDates")

            val histArr = root.optJSONArray("mockHistory") ?: JSONArray()
            val hist = buildList {
                for (i in 0 until histArr.length()) {
                    val o = histArr.getJSONObject(i)
                    val ansObj = o.optJSONObject("answers")
                    val ansMap = buildMap<String, Int> {
                        ansObj?.keys()?.forEach { k -> put(k, ansObj.getInt(k)) }
                    }
                    val numAnsObj = o.optJSONObject("numericalAnswers")
                    val numAnsMap = buildMap<String, String> {
                        numAnsObj?.keys()?.forEach { k -> put(k, numAnsObj.getString(k)) }
                    }
                    add(
                        MockAttempt(
                            id = o.getString("id"),
                            paperId = o.getString("paperId"),
                            paperTitle = o.getString("paperTitle"),
                            timestampMs = o.getLong("timestampMs"),
                            score = o.getInt("score"),
                            maxScore = o.getInt("maxScore"),
                            correct = o.getInt("correct"),
                            wrong = o.getInt("wrong"),
                            skipped = o.getInt("skipped"),
                            accuracyPercent = o.getInt("accuracyPercent"),
                            timeSpentSeconds = o.getInt("timeSpentSeconds"),
                            answers = ansMap,
                            numericalAnswers = numAnsMap,
                        )
                    )
                }
            }

            prefs.edit()
                .putBoolean("onboarded", true)
                .putString("user_name", userName)
                .putString("selected_exam", exam.name)
                .putString("current_class", currentClass)
                .putInt("target_year", targetYear)
                .putInt("daily_goal_target", dailyGoal)
                .putLong("total_time_sec", totalTime)
                .putStringSet("solved_q", solved)
                .putStringSet("correct_q", correct)
                .putStringSet("blur_q", blur)
                .putStringSet("bookmarked_q", bookmarked)
                .apply()
            saveMap("bookmark_tags", tags.mapValues { it.value.name })
            saveMap("question_notes", notesMap)
            saveMap("memory_due_dates", dueMap)
            saveMockHistory(hist)

            _progress.update { cur ->
                cur.copy(
                    hasCompletedOnboarding = true,
                    userName = userName,
                    selectedExam = exam,
                    currentClass = currentClass,
                    targetYear = targetYear,
                    dailyGoalTarget = dailyGoal,
                    totalTimeSeconds = totalTime,
                    solvedQuestionIds = solved,
                    correctQuestionIds = correct,
                    blurQuestionIds = blur,
                    bookmarkedQuestionIds = bookmarked,
                    bookmarkTags = tags,
                    questionNotes = notesMap,
                    memoryDueDates = dueMap,
                    mockHistory = hist,
                )
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun searchAll(query: String): Pair<List<RevisionNote>, List<Question>> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList<RevisionNote>() to emptyList()
        val matchedNotes = _notes.value.filter {
            it.title.lowercase().contains(q) ||
                it.chapter.lowercase().contains(q) ||
                it.subject.lowercase().contains(q) ||
                it.summary.lowercase().contains(q)
        }.take(6)
        val matchedQs = examQuestions().filter {
            it.question.lowercase().contains(q) ||
                it.chapter.lowercase().contains(q) ||
                it.subject.lowercase().contains(q)
        }.take(20)
        return matchedNotes to matchedQs
    }

    private fun readIntArray(reader: JsonReader): List<Int> {
        val list = mutableListOf<Int>()
        reader.beginArray()
        while (reader.hasNext()) {
            list.add(reader.nextInt())
        }
        reader.endArray()
        return list
    }

    companion object {
        private val missingDiagramRegex = Regex(
            """\b(shown in (the )?(figure|diagram|circuit|graph)|given (figure|diagram|circuit|graph)|above (figure|diagram)|below (figure|diagram)|adjacent (figure|diagram)|in the figure|as shown)\b""",
            RegexOption.IGNORE_CASE,
        )

        fun isTrustworthyQuestion(q: Question): Boolean {
            if (q.isQuarantined) return false
            val text = q.question.trim()
            if (text.length < 10) return false
            if (missingDiagramRegex.containsMatchIn(text) && q.questionImage.isNullOrBlank()) return false
            if (q.isNumerical) {
                return !q.numericalAnswer.isNullOrBlank()
            }
            if (q.options.size < 4 || q.options.any { it.isBlank() }) return false
            if (q.options.map { it.trim() }.distinct().size < q.options.size) return false
            val validIndices = if (q.acceptedIndices.isNotEmpty()) q.acceptedIndices else listOf(q.correctIndex)
            return validIndices.all { it in q.options.indices }
        }

        fun isVerifiedCompletePaper(paper: ExamPaper, questions: List<Question>): Boolean {
            if (paper.id.startsWith("custom_") || paper.id.startsWith("orig_") || paper.year <= 0) return false
            val expectedCounts = when (paper.exam) {
                "NEET" -> setOf(180, 200)
                "JEE_MAIN" -> setOf(75, 90)
                "JEE_ADVANCED" -> setOf(54, 60)
                "MHT_CET" -> setOf(150)
                else -> emptySet()
            }
            if (questions.size !in expectedCounts) return false
            val numbers = questions.map { it.questionNumber }.sorted()
            return numbers == (1..questions.size).toList()
        }
    }
}
