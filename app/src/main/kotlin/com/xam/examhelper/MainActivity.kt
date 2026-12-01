package com.xam.examhelper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xam.examhelper.data.ExamPaper
import com.xam.examhelper.data.ExamRepository
import com.xam.examhelper.data.MockAttempt
import com.xam.examhelper.data.PracticeFilter
import com.xam.examhelper.data.Question
import com.xam.examhelper.data.RevisionNote
import com.xam.examhelper.data.UserProgress
import com.xam.examhelper.ui.screens.ChapterHubScreen
import com.xam.examhelper.ui.screens.CustomTestScreen
import com.xam.examhelper.ui.screens.ExamPaperTestScreen
import com.xam.examhelper.ui.screens.HomeScreen
import com.xam.examhelper.ui.screens.LoginScreen
import com.xam.examhelper.ui.screens.NoteDetailScreen
import com.xam.examhelper.ui.screens.NotesScreen
import com.xam.examhelper.ui.screens.NotebookScreen
import com.xam.examhelper.ui.screens.OnboardingScreen
import com.xam.examhelper.ui.screens.PapersScreen
import com.xam.examhelper.ui.screens.PyqPracticeScreen
import com.xam.examhelper.ui.screens.PyqsScreen
import com.xam.examhelper.ui.screens.RevisionScreen
import com.xam.examhelper.ui.screens.SearchOverlay
import com.xam.examhelper.ui.theme.LocalXamPalette
import com.xam.examhelper.ui.theme.XamTheme

private enum class MainTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Rounded.Home),
    TESTS("Tests", Icons.AutoMirrored.Rounded.Assignment),
    REVISION("Revision", Icons.Rounded.Replay),
    NOTEBOOK("Notebook", Icons.AutoMirrored.Rounded.MenuBook),
}

private sealed interface ActiveDestination {
    data object Tabs : ActiveDestination
    data class NoteDetail(val noteId: String) : ActiveDestination
    data class ChapterHub(val subject: String, val chapter: String) : ActiveDestination
    data class ChapterPyqs(
        val subject: String,
        val chapter: String,
        val difficultyFilter: String? = null,
        val practiceFilter: PracticeFilter = PracticeFilter.ALL,
    ) : ActiveDestination
    data object BookmarkedPyqs : ActiveDestination
    data object MistakePyqs : ActiveDestination
    data object BlurPyqs : ActiveDestination
    data class SubjectChapters(val subject: String) : ActiveDestination
    data class PracticeBucket(val title: String, val questions: List<Question>, val initialIndex: Int = 0) : ActiveDestination
    data object CustomTestBuilder : ActiveDestination
    data class CustomTestSession(
        val title: String,
        val questions: List<Question>,
        val timed: Boolean,
    ) : ActiveDestination
    data class PaperTest(val paperId: String) : ActiveDestination
    data class PastAttemptReport(val attempt: MockAttempt) : ActiveDestination
    data object Search : ActiveDestination
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = ExamRepository(applicationContext)

        setContent {
            val progress by repository.progress.collectAsState()
            val papers by repository.papers.collectAsState()
            val questions by repository.questions.collectAsState()
            val notes by repository.notes.collectAsState()

            XamTheme(isDarkAtmospheric = progress.isDarkAtmospheric) {
                var passedLogin by androidx.compose.runtime.saveable.rememberSaveable {
                    mutableStateOf(false)
                }
                if (!passedLogin) {
                    LoginScreen(
                        onContinueWithoutSignIn = { passedLogin = true },
                    )
                } else if (!progress.hasCompletedOnboarding) {
                    OnboardingScreen(
                        onCompleteProfile = { exam, name, currentClass, targetYear, state, targetScore, dailyGoal ->
                            repository.completeOnboarding(
                                exam = exam,
                                userName = name,
                                currentClass = currentClass,
                                targetYear = targetYear,
                                userState = state,
                                targetScoreLabel = targetScore,
                                dailyGoalTarget = dailyGoal,
                            )
                        }
                    )
                } else {
                    XamAppShell(
                        repository = repository,
                        progress = progress,
                        papers = papers,
                        notes = notes,
                        totalQuestions = questions.size,
                    )
                }
            }
        }
    }
}

@Composable
private fun XamAppShell(
    repository: ExamRepository,
    progress: UserProgress,
    papers: List<ExamPaper>,
    notes: List<RevisionNote>,
    totalQuestions: Int,
) {
    val palette = LocalXamPalette.current
    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var destination by remember { mutableStateOf<ActiveDestination>(ActiveDestination.Tabs) }
    var selectedPyqSubject by remember(progress.selectedExam) {
        mutableStateOf(progress.selectedExam.subjects.first())
    }
    val subjectCounts = remember(totalQuestions, progress.selectedExam) { repository.getSubjectQuestionCounts() }
    val examPapers = remember(papers, progress.selectedExam) {
        val targetTag = progress.selectedExam.name
        papers.filter { it.exam == targetTag }
            .ifEmpty { papers }
    }

    BackHandler(enabled = destination != ActiveDestination.Tabs) {
        destination = ActiveDestination.Tabs
    }

    when (val dest = destination) {
        is ActiveDestination.NoteDetail -> {
            val note = notes.firstOrNull { it.id == dest.noteId } ?: notes.first()
            NoteDetailScreen(
                note = note,
                isRead = note.id in progress.readNoteIds,
                onToggleRead = { repository.toggleNoteRead(note.id) },
                onBack = { destination = ActiveDestination.Tabs },
            )
            return
        }
        is ActiveDestination.ChapterHub -> {
            val summaries = remember(dest.subject, progress.solvedQuestionIds, totalQuestions) {
                repository.getChapterSummaries(dest.subject)
            }
            val summary = summaries.firstOrNull { it.chapter == dest.chapter }
                ?: summaries.firstOrNull()
            val qs = remember(dest.subject, dest.chapter, totalQuestions) {
                repository.getQuestionsForChapter(dest.subject, dest.chapter)
            }
            val resumeKey = "${dest.subject}|${dest.chapter}"
            val resumeIdx = repository.getChapterPosition(resumeKey)
            val matchingNote = notes.firstOrNull {
                it.chapter.contains(dest.chapter, ignoreCase = true) ||
                    dest.chapter.contains(it.chapter, ignoreCase = true)
            } ?: notes.firstOrNull { it.subject.equals(dest.subject, ignoreCase = true) }

            if (summary != null) {
                ChapterHubScreen(
                    summary = summary,
                    questions = qs,
                    selectedExam = progress.selectedExam,
                    solvedQuestionIds = progress.solvedQuestionIds,
                    resumeIndex = resumeIdx,
                    hasMatchingNote = matchingNote != null,
                    onStartPractice = { diff, pf ->
                        destination = ActiveDestination.ChapterPyqs(dest.subject, dest.chapter, diff, pf)
                    },
                    onStartTopicQuestions = { topicTitle, topicQs ->
                        destination = ActiveDestination.PracticeBucket(topicTitle, topicQs)
                    },
                    onOpenQuestionAt = { list, idx ->
                        destination = ActiveDestination.PracticeBucket(dest.chapter, list, idx)
                    },
                    onOpenNotes = {
                        if (matchingNote != null) {
                            destination = ActiveDestination.NoteDetail(matchingNote.id)
                        } else {
                            destination = ActiveDestination.SubjectChapters(dest.subject)
                        }
                    },
                    onBack = { destination = ActiveDestination.SubjectChapters(dest.subject) },
                )
                return
            } else {
                destination = ActiveDestination.Tabs
            }
        }
        is ActiveDestination.ChapterPyqs -> {
            val qs = remember(dest.subject, dest.chapter, dest.difficultyFilter, dest.practiceFilter, totalQuestions) {
                repository.getQuestionsForChapter(
                    subject = dest.subject,
                    chapter = dest.chapter,
                    difficultyFilter = dest.difficultyFilter,
                    practiceFilter = dest.practiceFilter,
                )
            }
            val resumeKey = "${dest.subject}|${dest.chapter}"
            val initialIdx = if (dest.difficultyFilter == null && dest.practiceFilter == PracticeFilter.ALL) {
                repository.getChapterPosition(resumeKey)
            } else 0
            val suffix = buildList {
                dest.difficultyFilter?.let { add(it) }
                if (dest.practiceFilter != PracticeFilter.ALL) add(dest.practiceFilter.label)
            }.joinToString(" • ")
            val titleSuffix = if (suffix.isNotEmpty()) " ($suffix)" else ""

            PyqPracticeScreen(
                title = "${dest.chapter}$titleSuffix",
                questions = qs,
                initialIndex = initialIdx,
                bookmarkedIds = progress.bookmarkedQuestionIds,
                bookmarkTags = progress.bookmarkTags,
                questionNotes = progress.questionNotes,
                onAnswer = { q, correct, secs -> repository.recordQuestionAttempt(q, correct, secs) },
                onPositionChanged = { idx ->
                    if (dest.difficultyFilter == null && dest.practiceFilter == PracticeFilter.ALL) {
                        repository.saveChapterPosition(resumeKey, idx)
                    }
                },
                onToggleBookmark = { repository.toggleBookmark(it) },
                onSelectBookmarkTag = { qid, tag -> repository.setBookmarkTag(qid, tag) },
                onSaveNote = { qid, note -> repository.saveQuestionNote(qid, note) },
                onScheduleMemoryReview = { qid, days -> repository.scheduleMemoryReview(qid, days) },
                onBack = { destination = ActiveDestination.ChapterHub(dest.subject, dest.chapter) },
            )
            return
        }
        ActiveDestination.BookmarkedPyqs -> {
            val qs = remember(progress.bookmarkedQuestionIds, totalQuestions) {
                repository.getBookmarkedQuestions()
            }
            PyqPracticeScreen(
                title = "Bookmarked PYQs",
                questions = qs,
                bookmarkedIds = progress.bookmarkedQuestionIds,
                bookmarkTags = progress.bookmarkTags,
                questionNotes = progress.questionNotes,
                onAnswer = { q, correct, secs -> repository.recordQuestionAttempt(q, correct, secs) },
                onToggleBookmark = { repository.toggleBookmark(it) },
                onSelectBookmarkTag = { qid, tag -> repository.setBookmarkTag(qid, tag) },
                onSaveNote = { qid, note -> repository.saveQuestionNote(qid, note) },
                onBack = { destination = ActiveDestination.Tabs },
            )
            return
        }
        ActiveDestination.MistakePyqs -> {
            val qs = remember(progress.solvedQuestionIds, progress.correctQuestionIds, totalQuestions) {
                repository.getMistakeQuestions()
            }
            PyqPracticeScreen(
                title = "Oops! Zone",
                questions = qs,
                bookmarkedIds = progress.bookmarkedQuestionIds,
                bookmarkTags = progress.bookmarkTags,
                questionNotes = progress.questionNotes,
                onAnswer = { q, correct, secs -> repository.recordQuestionAttempt(q, correct, secs) },
                onToggleBookmark = { repository.toggleBookmark(it) },
                onSelectBookmarkTag = { qid, tag -> repository.setBookmarkTag(qid, tag) },
                onSaveNote = { qid, note -> repository.saveQuestionNote(qid, note) },
                onBack = { destination = ActiveDestination.Tabs },
            )
            return
        }
        ActiveDestination.BlurPyqs -> {
            val qs = remember(progress.blurQuestionIds, totalQuestions) {
                repository.getBlurQuestions()
            }
            PyqPracticeScreen(
                title = "Blur Zone (>90s)",
                questions = qs,
                bookmarkedIds = progress.bookmarkedQuestionIds,
                bookmarkTags = progress.bookmarkTags,
                questionNotes = progress.questionNotes,
                onAnswer = { q, correct, secs -> repository.recordQuestionAttempt(q, correct, secs) },
                onToggleBookmark = { repository.toggleBookmark(it) },
                onSelectBookmarkTag = { qid, tag -> repository.setBookmarkTag(qid, tag) },
                onSaveNote = { qid, note -> repository.saveQuestionNote(qid, note) },
                onBack = { destination = ActiveDestination.Tabs },
            )
            return
        }
        ActiveDestination.CustomTestBuilder -> {
            CustomTestScreen(
                progress = progress,
                getChapters = { repository.getChapterSummaries(it) },
                onStartCustomTest = { subj, chaps, cnt, unattempted, timed ->
                    val qs = repository.buildCustomTestQuestions(subj, chaps, cnt, unattempted)
                    val title = if (chaps.isEmpty()) "$subj Custom Test" else "$subj (${chaps.size} chaps)"
                    destination = ActiveDestination.CustomTestSession(title, qs, timed)
                },
                onBack = { destination = ActiveDestination.Tabs },
            )
            return
        }
        is ActiveDestination.CustomTestSession -> {
            if (dest.timed) {
                val customPaper = ExamPaper(
                    id = "custom_test",
                    exam = progress.selectedExam.displayName,
                    title = dest.title,
                    year = 2026,
                    durationMinutes = dest.questions.size.coerceAtLeast(1),
                    questionCount = dest.questions.size,
                )
                ExamPaperTestScreen(
                    paper = customPaper,
                    questions = dest.questions,
                    selectedExam = progress.selectedExam,
                    onRecordAttempt = { repository.recordMockAttempt(it) },
                    onRetryWrongAndSkipped = { title, missed ->
                        destination = ActiveDestination.PracticeBucket(title, missed)
                    },
                    onExit = { destination = ActiveDestination.Tabs },
                )
            } else {
                PyqPracticeScreen(
                    title = dest.title,
                    questions = dest.questions,
                    bookmarkedIds = progress.bookmarkedQuestionIds,
                    bookmarkTags = progress.bookmarkTags,
                    questionNotes = progress.questionNotes,
                    onAnswer = { q, correct, secs -> repository.recordQuestionAttempt(q, correct, secs) },
                    onToggleBookmark = { repository.toggleBookmark(it) },
                    onSelectBookmarkTag = { qid, tag -> repository.setBookmarkTag(qid, tag) },
                    onSaveNote = { qid, note -> repository.saveQuestionNote(qid, note) },
                    onBack = { destination = ActiveDestination.Tabs },
                )
            }
            return
        }
        is ActiveDestination.PaperTest -> {
            val paper = papers.firstOrNull { it.id == dest.paperId }
            if (paper != null) {
                val qs = remember(paper.id, totalQuestions) {
                    repository.getQuestionsForPaper(paper.id)
                }
                ExamPaperTestScreen(
                    paper = paper,
                    questions = qs,
                    selectedExam = progress.selectedExam,
                    onRecordAttempt = { repository.recordMockAttempt(it) },
                    onRetryWrongAndSkipped = { title, missed ->
                        destination = ActiveDestination.PracticeBucket(title, missed)
                    },
                    onExit = { destination = ActiveDestination.Tabs },
                )
                return
            } else {
                destination = ActiveDestination.Tabs
            }
        }
        is ActiveDestination.PastAttemptReport -> {
            val attempt = dest.attempt
            val paper = papers.firstOrNull { it.id == attempt.paperId } ?: ExamPaper(
                id = attempt.paperId,
                exam = progress.selectedExam.displayName,
                title = attempt.paperTitle,
                year = 2026,
                durationMinutes = 180,
                questionCount = attempt.correct + attempt.wrong + attempt.skipped,
            )
            val qs = remember(attempt.id, totalQuestions) {
                if (attempt.paperId == "custom_test") {
                    repository.questions.value.filter { it.id in attempt.answers }
                } else {
                    repository.getQuestionsForPaper(attempt.paperId)
                }
            }
            ExamPaperTestScreen(
                paper = paper,
                questions = qs,
                selectedExam = progress.selectedExam,
                initialAttempt = attempt,
                onRecordAttempt = { repository.recordMockAttempt(it) },
                onRetryWrongAndSkipped = { title, missed ->
                    destination = ActiveDestination.PracticeBucket(title, missed)
                },
                onExit = { destination = ActiveDestination.Tabs },
            )
            return
        }
        is ActiveDestination.SubjectChapters -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.backgroundBrush)
                    .statusBarsPadding(),
            ) {
                PyqsScreen(
                    progress = progress,
                    selectedSubject = selectedPyqSubject,
                    onSelectSubject = { selectedPyqSubject = it },
                    getChapters = { repository.getChapterSummaries(it) },
                    onStartChapter = { subj, chap ->
                        destination = ActiveDestination.ChapterHub(subj, chap)
                    },
                    onStartCustomTest = { destination = ActiveDestination.CustomTestBuilder },
                    onStartBookmarks = { destination = ActiveDestination.BookmarkedPyqs },
                    onStartMistakes = { destination = ActiveDestination.MistakePyqs },
                    onBack = { destination = ActiveDestination.Tabs },
                    onOpenSearch = { destination = ActiveDestination.Search },
                )
            }
            return
        }
        is ActiveDestination.PracticeBucket -> {
            PyqPracticeScreen(
                title = dest.title,
                questions = dest.questions,
                initialIndex = dest.initialIndex,
                bookmarkedIds = progress.bookmarkedQuestionIds,
                bookmarkTags = progress.bookmarkTags,
                questionNotes = progress.questionNotes,
                onAnswer = { q, correct, secs -> repository.recordQuestionAttempt(q, correct, secs) },
                onToggleBookmark = { repository.toggleBookmark(it) },
                onSelectBookmarkTag = { qid, tag -> repository.setBookmarkTag(qid, tag) },
                onSaveNote = { qid, note -> repository.saveQuestionNote(qid, note) },
                onBack = { destination = ActiveDestination.Tabs },
            )
            return
        }
        ActiveDestination.Search -> {
            SearchOverlay(
                searchAll = { repository.searchAll(it) },
                onOpenNote = { destination = ActiveDestination.NoteDetail(it) },
                onOpenChapterPyqs = { s, c -> destination = ActiveDestination.ChapterHub(s, c) },
                onDismiss = { destination = ActiveDestination.Tabs },
            )
            return
        }
        ActiveDestination.Tabs -> Unit
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.backgroundBrush)
            .statusBarsPadding(),
    ) {
        when (currentTab) {
            MainTab.HOME -> HomeScreen(
                progress = progress,
                totalQuestions = totalQuestions,
                notes = notes,
                subjectQuestionCounts = subjectCounts,
                latestPaper = examPapers.firstOrNull(),
                onToggleTheme = { repository.toggleTheme() },
                onSwitchExam = { repository.selectExam(it) },
                onOpenSubject = { subj ->
                    selectedPyqSubject = subj
                    destination = ActiveDestination.SubjectChapters(subj)
                },
                onStartFocusPyqs = { subj, chap ->
                    destination = ActiveDestination.ChapterHub(subj, chap)
                },
                onOpenNextNote = { noteId ->
                    destination = ActiveDestination.NoteDetail(noteId)
                },
                onOpenLatestPaper = { paperId ->
                    destination = ActiveDestination.PaperTest(paperId)
                },
                onOpenMistakes = { destination = ActiveDestination.MistakePyqs },
                onOpenBlurZone = { destination = ActiveDestination.BlurPyqs },
                onOpenBookmarks = { destination = ActiveDestination.BookmarkedPyqs },
                onOpenSearch = { destination = ActiveDestination.Search },
                onUpdateProfile = { name, exam, cls, year, goal ->
                    repository.updateProfile(name, exam, cls, year, goal)
                },
                onExportBackup = { repository.exportProgressJson() },
                onImportBackup = { repository.importProgressJson(it) },
            )
            MainTab.REVISION -> {
                val allQs = remember(totalQuestions) { repository.questions.value }
                RevisionScreen(
                    progress = progress,
                    allQuestions = allQs,
                    onOpenOopsZone = { subj ->
                        val qs = repository.getMistakeQuestions().let { list ->
                            if (subj == "All") list else list.filter { it.subject.equals(subj, ignoreCase = true) }
                        }
                        destination = ActiveDestination.PracticeBucket("Oops! Zone ($subj)", qs)
                    },
                    onOpenBlurZone = { subj ->
                        val qs = repository.getBlurQuestions().let { list ->
                            if (subj == "All") list else list.filter { it.subject.equals(subj, ignoreCase = true) }
                        }
                        destination = ActiveDestination.PracticeBucket("Blur Zone ($subj)", qs)
                    },
                    onOpenMemoryVault = { subj ->
                        val qs = repository.getDueMemoryVaultQuestions(subj)
                        destination = ActiveDestination.PracticeBucket("Memory Vault ($subj)", qs)
                    },
                )
            }
            MainTab.TESTS -> PapersScreen(
                papers = examPapers,
                mockHistory = progress.mockHistory,
                onStartCustomTest = { destination = ActiveDestination.CustomTestBuilder },
                onOpenPastAttempt = { destination = ActiveDestination.PastAttemptReport(it) },
                onStartPaper = { paperId ->
                    destination = ActiveDestination.PaperTest(paperId)
                },
            )
            MainTab.NOTEBOOK -> {
                val bookmarkedQs = remember(progress.bookmarkedQuestionIds, totalQuestions) {
                    repository.getBookmarkedQuestions()
                }
                val notedQs = remember(progress.questionNotes, totalQuestions) {
                    repository.questions.value.filter { it.id in progress.questionNotes }
                }
                NotebookScreen(
                    progress = progress,
                    bookmarkedQuestions = bookmarkedQs,
                    notedQuestions = notedQs,
                    onOpenBookmarks = { destination = ActiveDestination.BookmarkedPyqs },
                    onOpenChapterBookmarks = { subj, chap ->
                        val qs = bookmarkedQs.filter { it.subject == subj && it.chapter == chap }
                        destination = ActiveDestination.PracticeBucket(chap, qs)
                    },
                    onOpenMyNotes = {
                        destination = ActiveDestination.PracticeBucket("My Notes", notedQs)
                    },
                )
            }
        }

        // Bottom Scrim + 4-Tab Bar (adapts to Light & Dark Atmospheric themes)
        val isDark = palette.isDarkAtmospheric
        val scrimMid = if (isDark) Color(0xD90B1426) else Color(0xD9F2F5F9)
        val scrimEnd = if (isDark) Color(0xFA0B1426) else Color(0xFAF2F5F9)
        val barSurface = if (isDark) Color(0xFA162238) else Color(0xFAFFFFFF)
        val barBorder = if (isDark) Color(0x33FFFFFF) else palette.cardBorder
        val activeBg = if (isDark) Color(0x29A78BFA) else Color(0xFFEDE9FE)
        val activeFg = if (isDark) Color(0xFFC4B5FD) else Color(0xFF6D28D9)
        val inactiveFg = if (isDark) Color(0xB3CBD5E1) else palette.textSecondary

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, scrimMid, scrimEnd)
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = barSurface,
                    border = BorderStroke(1.dp, barBorder),
                    shadowElevation = 0.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (selected) activeBg else Color.Transparent)
                                    .clickable { currentTab = tab }
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    tint = if (selected) activeFg else inactiveFg,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = tab.label,
                                    color = if (selected) activeFg else inactiveFg,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
