package com.xam.examhelper.data

enum class ExamType(
    val displayName: String,
    val subtitle: String,
    val subjects: List<String>,
    val correctMarks: Int = 4,
    val wrongPenalty: Int = 1,
) {
    NEET(
        displayName = "NEET-UG",
        subtitle = "Physics • Chemistry • Botany • Zoology (720 Marks)",
        subjects = listOf("Physics", "Chemistry", "Botany", "Zoology"),
        correctMarks = 4,
        wrongPenalty = 1,
    ),
    JEE_MAIN(
        displayName = "JEE Main",
        subtitle = "Physics • Chemistry • Mathematics (300 Marks)",
        subjects = listOf("Physics", "Chemistry", "Mathematics"),
        correctMarks = 4,
        wrongPenalty = 1,
    ),
    JEE_ADVANCED(
        displayName = "JEE Advanced",
        subtitle = "Physics • Chemistry • Mathematics (360 Marks)",
        subjects = listOf("Physics", "Chemistry", "Mathematics"),
        correctMarks = 4,
        wrongPenalty = 1,
    ),
    MHT_CET(
        displayName = "MHT-CET",
        subtitle = "Physics • Chemistry • Mathematics (200 Marks • No Negative)",
        subjects = listOf("Physics", "Chemistry", "Mathematics"),
        correctMarks = 1,
        wrongPenalty = 0,
    ),
}

enum class BookmarkTag(val label: String) {
    IMPORTANT("Important"),
    SILLY_MISTAKE("Silly Mistake"),
    REVISE("Revise Later"),
}

enum class PracticeFilter(val label: String) {
    ALL("All"),
    UNATTEMPTED("Unattempted"),
    WRONG("Wrong"),
    RECENT("2020–2026"),
}

data class Question(
    val id: String,
    val exam: String,
    val paperId: String,
    val year: Int,
    val questionNumber: Int,
    val subject: String,
    val chapter: String,
    val difficulty: String = "Moderate",
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val solution: String,
    val numericalAnswer: String? = null,
    val questionImage: String? = null,
    val acceptedIndices: List<Int> = emptyList(),
    val isQuarantined: Boolean = false,
) {
    val isNumerical: Boolean get() = numericalAnswer != null

    fun isCorrectOption(index: Int): Boolean =
        if (acceptedIndices.isNotEmpty()) index in acceptedIndices else index == correctIndex

    fun primaryCorrectIndex(): Int = acceptedIndices.firstOrNull() ?: correctIndex

    fun isKeyOnlySolution(): Boolean {
        val trimmed = solution.trim()
        return trimmed.isEmpty() ||
            trimmed.startsWith("Official ", ignoreCase = true) && trimmed.contains("Answer Key:", ignoreCase = true) ||
            trimmed.startsWith("Official ", ignoreCase = true) && trimmed.contains("Final Key", ignoreCase = true)
    }
}

enum class PaperCategory(val label: String) {
    FULL_EXAM("Full Exam"),
    IMPORTED_PRACTICE_SET("Imported practice set"),
    ORIGINAL_PRACTICE("Original Practice"),
}

data class ExamPaper(
    val id: String,
    val exam: String,
    val title: String,
    val year: Int,
    val durationMinutes: Int,
    val questionCount: Int,
    val isVerifiedComplete: Boolean = false,
) {
    val category: PaperCategory
        get() = when {
            id.startsWith("custom_") || id.startsWith("orig_") -> PaperCategory.ORIGINAL_PRACTICE
            isVerifiedComplete -> PaperCategory.FULL_EXAM
            else -> PaperCategory.IMPORTED_PRACTICE_SET
        }
}

data class RevisionNote(
    val id: String,
    val subject: String,
    val chapter: String,
    val title: String,
    val summary: String,
    val formulas: List<String>,
    val keyPoints: List<String>,
    val fullGuide: String,
    val readTimeMinutes: Int,
)

data class MockAttempt(
    val id: String,
    val paperId: String,
    val paperTitle: String,
    val timestampMs: Long,
    val score: Int,
    val maxScore: Int,
    val correct: Int,
    val wrong: Int,
    val skipped: Int,
    val accuracyPercent: Int,
    val timeSpentSeconds: Int,
    val answers: Map<String, Int> = emptyMap(),
    val numericalAnswers: Map<String, String> = emptyMap(),
)

data class UserProgress(
    val hasCompletedOnboarding: Boolean = false,
    val selectedExam: ExamType = ExamType.NEET,
    val userName: String = "",
    val currentClass: String = "12th",
    val targetYear: Int = 2027,
    val userState: String = "Maharashtra",
    val targetScoreLabel: String = "650+ / 720",
    val dailyGoalTarget: Int = 30,
    val todayDateKey: String = "",
    val todaySolvedCount: Int = 0,
    val isDarkAtmospheric: Boolean = false,
    val solvedQuestionIds: Set<String> = emptySet(),
    val correctQuestionIds: Set<String> = emptySet(),
    val blurQuestionIds: Set<String> = emptySet(),
    val bookmarkedQuestionIds: Set<String> = emptySet(),
    val bookmarkTags: Map<String, BookmarkTag> = emptyMap(),
    val questionNotes: Map<String, String> = emptyMap(),
    val memoryDueDates: Map<String, String> = emptyMap(),
    val dailyActivityCounts: Map<String, Int> = emptyMap(),
    val mockHistory: List<MockAttempt> = emptyList(),
    val chapterLastIndex: Map<String, Int> = emptyMap(),
    val totalTimeSeconds: Long = 0L,
    val readNoteIds: Set<String> = emptySet(),
    val practicedDayIndices: Set<Int> = setOf(0, 1, 2),
    val focusSubject: String = "Physics",
    val focusChapter: String = "Electrostatics",
)

data class ChapterSummary(
    val number: Int,
    val subject: String,
    val chapter: String,
    val classLevel: Int,
    val isRemoved: Boolean,
    val totalQuestions: Int,
    val solvedCount: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val isWeak: Boolean,
    val q2026Count: Int,
    val q2025Count: Int,
)
