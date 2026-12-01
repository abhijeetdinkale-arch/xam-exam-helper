package com.xam.examhelper.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import android.content.Intent
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xam.examhelper.data.BookmarkTag
import com.xam.examhelper.data.ChapterSummary
import com.xam.examhelper.data.ChapterWeightage
import com.xam.examhelper.data.ExamType
import com.xam.examhelper.data.Question
import com.xam.examhelper.data.UserProgress
import com.xam.examhelper.data.WeightageTier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.xam.examhelper.ui.components.QuestionDiagramImage
import com.xam.examhelper.ui.components.isNumericalAnswerMatch
import com.xam.examhelper.ui.components.BlackPillButton
import com.xam.examhelper.ui.components.ExamMathText
import com.xam.examhelper.ui.components.FrostedCard
import com.xam.examhelper.ui.components.PeriodicTableSheet
import com.xam.examhelper.ui.components.PixelSubjectIcon
import com.xam.examhelper.ui.components.formatExamMath
import java.util.Locale
import com.xam.examhelper.ui.theme.CorrectGreen
import com.xam.examhelper.ui.theme.CorrectGreenBg
import com.xam.examhelper.ui.theme.LocalXamPalette
import com.xam.examhelper.ui.theme.WrongRed
import com.xam.examhelper.ui.theme.WrongRedBg
import kotlinx.coroutines.delay

@Composable
fun PyqsScreen(
    progress: UserProgress,
    selectedSubject: String,
    onSelectSubject: (String) -> Unit,
    getChapters: (String) -> List<ChapterSummary>,
    onStartChapter: (subject: String, chapter: String) -> Unit,
    onStartCustomTest: () -> Unit,
    onStartBookmarks: () -> Unit,
    onStartMistakes: () -> Unit,
    onBack: (() -> Unit)? = null,
    onOpenSearch: (() -> Unit)? = null,
) {
    val palette = LocalXamPalette.current
    val isDark = palette.isDarkAtmospheric
    val screenBg = if (isDark) Color.Transparent else Color(0xFFF7F5F0)
    val cardBg = if (isDark) palette.cardSurface else Color(0xFFFCFBF9)
    val borderSubtle = if (isDark) palette.cardBorder else Color(0x1F1C1917)
    val dividerSubtle = if (isDark) palette.cardBorder else Color(0x171C1917)
    val brandPurple = if (isDark) Color(0xFFA78BFA) else Color(0xFF6D28D9)
    val heroPurple = Color(0xFF1E1248)

    val chapters = remember(selectedSubject, progress.solvedQuestionIds, progress.correctQuestionIds) {
        getChapters(selectedSubject)
    }
    val class11Chapters = remember(chapters) { chapters.filter { it.classLevel == 11 } }
    val class12Chapters = remember(chapters) { chapters.filter { it.classLevel == 12 } }
    var selectedClass by remember { mutableIntStateOf(if (class11Chapters.isNotEmpty()) 11 else 12) }
    var sortByWeightage by remember { mutableStateOf(false) }

    val displayedChapters = remember(class11Chapters, class12Chapters, selectedClass, sortByWeightage, progress.selectedExam) {
        val base = if (selectedClass == 11) class11Chapters else class12Chapters
        if (!sortByWeightage) {
            base
        } else {
            base.sortedWith(
                compareBy<ChapterSummary> { ch ->
                    when (ChapterWeightage.forChapter(progress.selectedExam, ch.subject, ch.chapter)?.tier) {
                        WeightageTier.HIGH -> 0
                        WeightageTier.MEDIUM -> 1
                        WeightageTier.LOW -> 2
                        null -> 3
                    }
                }.thenByDescending { it.totalQuestions }
            )
        }
    }

    val totalPyqs = remember(chapters) { chapters.sumOf { it.totalQuestions } }
    val subjectNumber = remember(progress.selectedExam, selectedSubject) {
        val idx = progress.selectedExam.subjects.indexOfFirst { it.equals(selectedSubject, ignoreCase = true) }
        if (idx >= 0) idx + 1 else 1
    }
    val mistakeCount = (progress.solvedQuestionIds - progress.correctQuestionIds).size
    val bookmarkCount = progress.bookmarkedQuestionIds.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 60.dp),
    ) {
        // Top Bar: Back | EXAM NAME | Search
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .then(if (onBack != null) Modifier.clickable(onClick = onBack) else Modifier),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (onBack != null) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Text(
                    text = progress.selectedExam.displayName.uppercase(),
                    color = palette.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .then(if (onOpenSearch != null) Modifier.clickable(onClick = onOpenSearch) else Modifier),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    if (onOpenSearch != null) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // Hero Subject Header: QUESTION BANK / 01 + Subject + Pixel Icon
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "QUESTION BANK / %02d".format(subjectNumber),
                        color = palette.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = selectedSubject,
                        color = palette.textPrimary,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${chapters.size} chapters · ${String.format(Locale.US, "%,d", totalPyqs)} PYQs",
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                    )
                }
                PixelSubjectIcon(
                    subject = selectedSubject,
                    tint = brandPurple,
                    modifier = Modifier.size(58.dp),
                )
            }
        }

        // Deep Purple "BUILD YOUR OWN TEST" Hero Card
        item {
            Surface(
                onClick = onStartCustomTest,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(18.dp),
                color = heroPurple,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "BUILD YOUR OWN TEST",
                            color = Color(0xFFC4B5FD),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.9.sp,
                        )
                        Text(
                            text = "Custom practice",
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Choose chapters, questions & time.",
                            color = Color(0xFFD1D5DB),
                            fontSize = 12.sp,
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("15 Qs", "30 Qs", "45 Qs").forEach { chip ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0x14FFFFFF),
                                    border = BorderStroke(1.dp, Color(0x3DFFFFFF)),
                                ) {
                                    Text(
                                        text = chip,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.NorthEast,
                        contentDescription = "Start Custom Practice",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        // 2-Column Utility Row: Bookmarks + Mistake Bank
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    onClick = onStartBookmarks,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, borderSubtle),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkBorder,
                            contentDescription = null,
                            tint = brandPurple,
                            modifier = Modifier.size(18.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Bookmarks",
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "$bookmarkCount saved ${if (bookmarkCount == 1) "question" else "questions"}",
                                color = palette.textSecondary,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
                Surface(
                    onClick = onStartMistakes,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, borderSubtle),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = brandPurple,
                            modifier = Modifier.size(18.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Mistake bank",
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "$mistakeCount ${if (mistakeCount == 1) "question" else "questions"} to retry",
                                color = palette.textSecondary,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
            }
        }

        // Class 11 / Class 12 Segmented Toggle Buttons
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                listOf(11 to class11Chapters.size, 12 to class12Chapters.size).forEach { (cls, count) ->
                    val active = selectedClass == cls
                    Surface(
                        onClick = { selectedClass = cls },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) palette.ctaContainer else cardBg,
                        border = if (active) null else BorderStroke(1.dp, borderSubtle),
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Class $cls · $count",
                                color = if (active) palette.ctaContent else palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }

        // Chapters Section Header + Sort by weightage toggle
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Chapters",
                    color = palette.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { sortByWeightage = !sortByWeightage }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FilterAlt,
                        contentDescription = null,
                        tint = if (sortByWeightage) brandPurple else palette.textSecondary,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = if (sortByWeightage) "Sorted by weightage" else "Sort by weightage",
                        color = if (sortByWeightage) brandPurple else palette.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (sortByWeightage) FontWeight.SemiBold else FontWeight.Medium,
                    )
                }
            }
        }

        if (displayedChapters.isEmpty()) {
            item {
                Text(
                    text = "No Class $selectedClass chapters available in $selectedSubject.",
                    color = palette.textSecondary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 20.dp),
                )
            }
        } else {
            itemsIndexed(
                items = displayedChapters,
                key = { _, ch -> "${ch.subject}_${ch.classLevel}_${ch.number}_${ch.chapter}" },
            ) { idx, ch ->
                ChapterEditorialRow(
                    displayNumber = idx + 1,
                    ch = ch,
                    selectedExam = progress.selectedExam,
                    brandPurple = brandPurple,
                    onClick = { onStartChapter(ch.subject, ch.chapter) },
                )
                if (idx < displayedChapters.lastIndex) {
                    HorizontalDivider(color = dividerSubtle, thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
private fun ChapterEditorialRow(
    displayNumber: Int,
    ch: ChapterSummary,
    selectedExam: ExamType,
    brandPurple: Color,
    onClick: () -> Unit,
) {
    val palette = LocalXamPalette.current
    val weightInfo = if (!ch.isRemoved) {
        ChapterWeightage.forChapter(selectedExam, ch.subject, ch.chapter)
    } else null
    val progressFraction = if (ch.totalQuestions > 0) {
        (ch.solvedCount.toFloat() / ch.totalQuestions).coerceIn(0f, 1f)
    } else 0f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "%02d".format(displayNumber),
            color = palette.textSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(30.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = ch.chapter,
                color = palette.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = if (weightInfo != null) {
                    "${ch.totalQuestions} PYQs  ·  ${weightInfo.weightagePercent} est. weightage"
                } else {
                    "${ch.totalQuestions} PYQs"
                },
                color = palette.textSecondary,
                fontSize = 12.sp,
            )
            if (ch.isRemoved) {
                Text(
                    text = "Removed from syllabus",
                    color = WrongRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                )
            } else if (weightInfo?.tier == WeightageTier.HIGH) {
                Text(
                    text = "✦ High yield",
                    color = brandPurple,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "${ch.solvedCount}/${ch.totalQuestions}",
                color = palette.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(2.5.dp)
                    .clip(CircleShape)
                    .background(palette.cardBorder),
            ) {
                if (progressFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFraction)
                            .height(2.5.dp)
                            .clip(CircleShape)
                            .background(brandPurple),
                    )
                }
            }
        }
        Spacer(Modifier.width(6.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = palette.textSecondary,
            modifier = Modifier.size(16.dp),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PyqPracticeScreen(
    title: String,
    questions: List<Question>,
    initialIndex: Int = 0,
    bookmarkedIds: Set<String>,
    bookmarkTags: Map<String, BookmarkTag> = emptyMap(),
    questionNotes: Map<String, String> = emptyMap(),
    onAnswer: (Question, Boolean, Int) -> Unit,
    onPositionChanged: (Int) -> Unit = {},
    onToggleBookmark: (String) -> Unit,
    onSelectBookmarkTag: (String, BookmarkTag) -> Unit = { _, _ -> },
    onSaveNote: (String, String) -> Unit = { _, _ -> },
    onScheduleMemoryReview: (String, Int) -> Unit = { _, _ -> },
    onBack: () -> Unit,
) {
    val palette = LocalXamPalette.current
    val isDark = palette.isDarkAtmospheric
    val screenBg = if (isDark) Color.Transparent else Color(0xFFF7F5F0)
    val cardBg = if (isDark) palette.cardSurface else Color(0xFFFCFBF9)
    val chipBg = if (isDark) palette.cardSecondarySurface else Color(0xFFEAE5DC)
    val borderSubtle = if (isDark) palette.cardBorder else Color(0x1F1C1917)
    val dividerSubtle = if (isDark) palette.cardBorder else Color(0x171C1917)
    val brandPurple = if (isDark) Color(0xFFA78BFA) else Color(0xFF6D28D9)

    val context = LocalContext.current
    var currentIndex by remember(questions.size) {
        mutableIntStateOf(initialIndex.coerceIn(0, (questions.lastIndex).coerceAtLeast(0)))
    }
    val pendingSelections = remember { mutableStateMapOf<String, Int>() }
    val selectedAnswers = remember { mutableStateMapOf<String, Int>() }
    val pendingNumerical = remember { mutableStateMapOf<String, String>() }
    val submittedNumerical = remember { mutableStateMapOf<String, String>() }
    val revealedSolutions = remember { mutableStateMapOf<String, Boolean>() }
    val eliminatedOptions = remember { mutableStateMapOf<String, Set<Int>>() }
    var showConstantsSheet by remember { mutableStateOf(false) }
    var showPeriodicTable by remember { mutableStateOf(false) }
    var showJumpGrid by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var reportedIds by remember { mutableStateOf(emptySet<String>()) }
    val questionSeconds = remember { mutableStateMapOf<String, Int>() }
    val stripState = rememberLazyListState()

    LaunchedEffect(currentIndex) {
        onPositionChanged(currentIndex)
        if (questions.isNotEmpty()) {
            stripState.animateScrollToItem(currentIndex.coerceIn(0, questions.lastIndex))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (isDark) Modifier.background(palette.backgroundBrush)
                else Modifier.background(screenBg)
            )
            .safeDrawingPadding(),
    ) {
        if (questions.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("No questions found for this selection.", color = palette.textPrimary)
                Spacer(Modifier.height(16.dp))
                BlackPillButton(text = "Go Back", onClick = onBack)
            }
            return@Box
        }

        val q = questions[currentIndex.coerceIn(0, questions.lastIndex)]
        val pendingIndex = pendingSelections[q.id]
        val chosenIndex = selectedAnswers[q.id]
        val pendingNum = pendingNumerical[q.id] ?: ""
        val submittedNum = submittedNumerical[q.id]
        val isChecked = if (q.isNumerical) submittedNum != null else chosenIndex != null
        val isCorrectAttempt = if (q.isNumerical) {
            submittedNum != null && isNumericalAnswerMatch(submittedNum, q.numericalAnswer)
        } else {
            chosenIndex != null && q.isCorrectOption(chosenIndex)
        }
        val isSolutionVisible = isCorrectAttempt || (revealedSolutions[q.id] == true)
        val isBookmarked = q.id in bookmarkedIds
        val activeTag = bookmarkTags[q.id]
        var showNoteEditor by remember(q.id) { mutableStateOf(false) }
        var noteDraft by remember(q.id) { mutableStateOf(questionNotes[q.id] ?: "") }

        LaunchedEffect(q.id, isChecked) {
            while (!isChecked) {
                delay(1000L)
                questionSeconds[q.id] = (questionSeconds[q.id] ?: 0) + 1
            }
        }
        val elapsed = questionSeconds[q.id] ?: 0
        val timerText = "%02d:%02d".format(elapsed / 60, elapsed % 60)
        val progressFraction = ((currentIndex + 1).toFloat() / questions.size.coerceAtLeast(1)).coerceIn(0f, 1f)

        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar: Back + Title/Subject + Note / Bookmark / More
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = title,
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                        Text(
                            text = "${q.subject} · ${q.chapter}",
                            color = palette.textSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable { showNoteEditor = !showNoteEditor },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = "Note",
                            tint = if (showNoteEditor || !questionNotes[q.id].isNullOrBlank()) brandPurple else palette.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable { onToggleBookmark(q.id) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) brandPurple else palette.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Box {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .clickable { showOverflowMenu = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "More options",
                                tint = palette.textPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        DropdownMenu(
                            expanded = showOverflowMenu,
                            onDismissRequest = { showOverflowMenu = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("Constants & Formulas") },
                                leadingIcon = { Icon(Icons.Rounded.Functions, contentDescription = null) },
                                onClick = {
                                    showOverflowMenu = false
                                    showConstantsSheet = true
                                },
                            )
                            if (q.subject.equals("Chemistry", ignoreCase = true)) {
                                DropdownMenuItem(
                                    text = { Text("Periodic Table") },
                                    onClick = {
                                        showOverflowMenu = false
                                        showPeriodicTable = true
                                    },
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Share Question") },
                                leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null) },
                                onClick = {
                                    showOverflowMenu = false
                                    val letters = listOf("A", "B", "C", "D")
                                    val optsText = q.options.mapIndexed { idx, opt ->
                                        "(${letters.getOrElse(idx) { "${idx + 1}" }}) $opt"
                                    }.joinToString("\n")
                                    val shareBody = "${q.subject} • ${q.chapter} (${q.year})\n\n${q.question}\n\n$optsText\n\n— Shared from Xam"
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareBody)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share PYQ"))
                                },
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Progress + Timer + Question Strip + Grid Jump
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Question ${currentIndex + 1} of ${questions.size}",
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            val isSlow = elapsed > 90
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = if (isSlow) Color(0xFFC2410C) else palette.textSecondary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = if (isSlow) "$timerText · Slow" else timerText,
                                    color = if (isSlow) Color(0xFFC2410C) else palette.textSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.5.dp)
                                .clip(CircleShape)
                                .background(if (isDark) palette.cardBorder else Color(0xFFE5E0D8)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progressFraction)
                                    .height(3.5.dp)
                                    .clip(CircleShape)
                                    .background(brandPurple),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            LazyRow(
                                state = stripState,
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                itemsIndexed(questions) { idx, itemQ ->
                                    val active = idx == currentIndex
                                    val ans = selectedAnswers[itemQ.id]
                                    val bg = when {
                                        active -> brandPurple
                                        ans != null && itemQ.isCorrectOption(ans) -> CorrectGreenBg
                                        ans != null -> WrongRedBg
                                        else -> chipBg
                                    }
                                    val fg = when {
                                        active -> Color.White
                                        ans != null && itemQ.isCorrectOption(ans) -> CorrectGreen
                                        ans != null -> WrongRed
                                        else -> palette.textPrimary
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(54.dp)
                                            .height(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(bg)
                                            .clickable { currentIndex = idx },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "${idx + 1}",
                                            color = fg,
                                            fontSize = 12.sp,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        )
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showJumpGrid = true },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GridView,
                                    contentDescription = "All questions",
                                    tint = palette.textPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

                        HorizontalDivider(color = dividerSubtle, thickness = 1.dp)
                    }
                }

                if (isBookmarked) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            BookmarkTag.entries.forEach { tag ->
                                val selected = activeTag == tag
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (selected) brandPurple else chipBg)
                                        .clickable { onSelectBookmarkTag(q.id, tag) }
                                        .padding(horizontal = 12.dp, vertical = 5.dp),
                                ) {
                                    Text(
                                        text = tag.label,
                                        color = if (selected) Color.White else palette.textPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                }

                if (showNoteEditor || !questionNotes[q.id].isNullOrBlank()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = cardBg,
                            border = BorderStroke(1.dp, borderSubtle),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Personal Note / Trick",
                                    color = palette.textSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                if (showNoteEditor) {
                                    Spacer(Modifier.height(6.dp))
                                    OutlinedTextField(
                                        value = noteDraft,
                                        onValueChange = { noteDraft = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        placeholder = { Text("Add a 1-line trick or reminder...") },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = cardBg,
                                            unfocusedContainerColor = cardBg,
                                        ),
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    BlackPillButton(
                                        text = "Save Note",
                                        onClick = {
                                            onSaveNote(q.id, noteDraft)
                                            showNoteEditor = false
                                        },
                                    )
                                } else {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = questionNotes[q.id].orEmpty(),
                                        color = palette.textPrimary,
                                        fontSize = 13.sp,
                                    )
                                }
                            }
                        }
                    }
                }

                // Clean Editorial Question Stem
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (q.year <= 0 || q.paperId.startsWith("orig_")) {
                                    "ORIGINAL PRACTICE"
                                } else {
                                    "${q.exam.replace("_", " ").uppercase()} ${q.year}"
                                },
                                color = brandPurple,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                            )
                            Text(
                                text = if (q.isNumerical) "Numerical" else "Single correct",
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                            )
                        }
                        Text(
                            text = "Question ${currentIndex + 1}",
                            color = palette.textPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        ExamMathText(
                            text = q.question,
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            lineHeight = 23.sp,
                        )
                        if (!q.questionImage.isNullOrBlank()) {
                            Spacer(Modifier.height(4.dp))
                            QuestionDiagramImage(imageFileName = q.questionImage)
                        }
                    }
                }

                // Anti-spoiler pill when wrong answer was checked
                if (isChecked && !isCorrectAttempt && !isSolutionVisible) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = cardBg,
                                border = BorderStroke(1.2.dp, brandPurple),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { revealedSolutions[q.id] = true },
                            ) {
                                Text(
                                    text = "Show correct answer",
                                    color = brandPurple,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                                )
                            }
                        }
                    }
                }

                // Numerical Input OR 4 Option Cards (A, B, C, D)
                if (q.isNumerical) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = cardBg,
                            border = BorderStroke(1.dp, borderSubtle),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "NUMERICAL VALUE ANSWER",
                                    color = palette.textSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.6.sp,
                                )
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = if (isChecked) submittedNum.orEmpty() else pendingNum,
                                    onValueChange = { if (!isChecked) pendingNumerical[q.id] = it },
                                    enabled = !isChecked,
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("Type integer or decimal answer...") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = cardBg,
                                        unfocusedContainerColor = cardBg,
                                    ),
                                )
                                if (isChecked) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = if (isCorrectAttempt) {
                                            "Correct! Answer: ${q.numericalAnswer}"
                                        } else {
                                            "Your answer: $submittedNum ✕"
                                        },
                                        color = if (isCorrectAttempt) CorrectGreen else WrongRed,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                } else {
                    item {
                        val letters = listOf("A", "B", "C", "D")
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "SELECT ONE ANSWER",
                                color = palette.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.6.sp,
                            )
                            q.options.forEachIndexed { idx, opt ->
                                val isPending = !isChecked && pendingIndex == idx
                                val isSelected = chosenIndex == idx
                                val isCorrectOption = q.isCorrectOption(idx)
                                val isEliminated = idx in (eliminatedOptions[q.id] ?: emptySet())
                                val isWrongSelected = isChecked && isSelected && !isCorrectOption

                                val bgColor = when {
                                    isSolutionVisible && isCorrectOption -> CorrectGreenBg
                                    isChecked && isSelected && isCorrectOption -> CorrectGreenBg
                                    isWrongSelected -> WrongRedBg
                                    isPending -> brandPurple.copy(alpha = 0.08f)
                                    isEliminated -> cardBg.copy(alpha = 0.5f)
                                    else -> cardBg
                                }
                                val borderColor = when {
                                    isSolutionVisible && isCorrectOption -> CorrectGreen
                                    isChecked && isSelected && isCorrectOption -> CorrectGreen
                                    isWrongSelected -> WrongRed
                                    isPending -> brandPurple
                                    else -> borderSubtle
                                }
                                val badgeBg = when {
                                    isSolutionVisible && isCorrectOption -> CorrectGreen
                                    isChecked && isSelected && isCorrectOption -> CorrectGreen
                                    isWrongSelected -> WrongRed
                                    isPending -> brandPurple
                                    else -> chipBg
                                }
                                val badgeFg = if ((isChecked && (isSelected || (isSolutionVisible && isCorrectOption))) || isPending) {
                                    Color.White
                                } else {
                                    palette.textPrimary
                                }

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .combinedClickable(
                                            enabled = !isChecked,
                                            onClick = {
                                                if (isEliminated) {
                                                    eliminatedOptions[q.id] = (eliminatedOptions[q.id] ?: emptySet()) - idx
                                                }
                                                pendingSelections[q.id] = idx
                                            },
                                            onLongClick = {
                                                val cur = eliminatedOptions[q.id] ?: emptySet()
                                                eliminatedOptions[q.id] = if (idx in cur) cur - idx else cur + idx
                                                if (pendingIndex == idx) pendingSelections.remove(q.id)
                                            },
                                        ),
                                    shape = RoundedCornerShape(14.dp),
                                    color = bgColor,
                                    border = BorderStroke(if (isPending || isWrongSelected) 1.5.dp else 1.dp, borderColor),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(7.dp))
                                                .background(badgeBg),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = letters.getOrElse(idx) { "${idx + 1}" },
                                                color = badgeFg,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        ExamMathText(
                                            text = opt,
                                            color = if (isEliminated && !isChecked) palette.textSecondary.copy(alpha = 0.55f) else palette.textPrimary,
                                            fontSize = 15.sp,
                                            lineHeight = 21.sp,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        // Right radio dot
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        isSolutionVisible && isCorrectOption -> CorrectGreen
                                                        isChecked && isSelected && isCorrectOption -> CorrectGreen
                                                        isWrongSelected -> WrongRed
                                                        isPending -> brandPurple
                                                        else -> if (isDark) palette.cardBorder else Color(0xFFD6D1C7)
                                                    }
                                                ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Utility Row: Report question | Clear response
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { reportedIds = reportedIds + q.id }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = null,
                                tint = if (q.id in reportedIds) brandPurple else palette.textSecondary,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = if (q.id in reportedIds) "Reported" else "Report question",
                                color = if (q.id in reportedIds) brandPurple else palette.textSecondary,
                                fontSize = 12.sp,
                            )
                        }
                        if (!isChecked && (pendingIndex != null || pendingNum.isNotEmpty())) {
                            Text(
                                text = "Clear response",
                                color = brandPurple,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        pendingSelections.remove(q.id)
                                        pendingNumerical.remove(q.id)
                                    }
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                            )
                        }
                    }
                }

                // Solution Card
                if (isSolutionVisible) {
                    item {
                        val formulaLine = remember(q.id) {
                            q.solution.split('.', '\n')
                                .map { it.trim() }
                                .firstOrNull { "=" in it && it.length in 5..80 }
                        }
                        var scheduledLabel by remember(q.id) { mutableStateOf<String?>(null) }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = cardBg,
                            border = BorderStroke(1.dp, borderSubtle),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = when {
                                            isCorrectAttempt -> "Correct! (+4)"
                                            q.isNumerical -> "Answer: ${q.numericalAnswer}"
                                            q.acceptedIndices.size > 1 -> "Accepted: ${q.acceptedIndices.joinToString(" or ") { i -> listOf("A", "B", "C", "D").getOrElse(i) { "${i + 1}" } }}"
                                            else -> "Correct: Option ${listOf("A", "B", "C", "D").getOrElse(q.primaryCorrectIndex()) { "" }}"
                                        },
                                        color = if (isCorrectAttempt) CorrectGreen else brandPurple,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(chipBg)
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                    ) {
                                        Text(
                                            text = if (q.isKeyOnlySolution()) "Answer key" else "Explanation",
                                            color = palette.textSecondary,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                                if (formulaLine != null) {
                                    Spacer(Modifier.height(10.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(brandPurple.copy(alpha = 0.08f))
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                    ) {
                                        ExamMathText(
                                            text = "Key Relation: $formulaLine",
                                            color = brandPurple,
                                            fontSize = 12.sp,
                                            lineHeight = 18.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                ExamMathText(
                                    text = q.solution,
                                    color = palette.textPrimary,
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp,
                                )
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = scheduledLabel ?: "Schedule in Memory Vault:",
                                    color = palette.textSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    listOf(1 to "Again (1d)", 3 to "Good (3d)", 7 to "Mastered (7d)").forEach { (days, label) ->
                                        Surface(
                                            shape = CircleShape,
                                            color = chipBg,
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(CircleShape)
                                                .clickable {
                                                    onScheduleMemoryReview(q.id, days)
                                                    scheduledLabel = "Scheduled for review in ${days}d ✓"
                                                },
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = label,
                                                    color = palette.textPrimary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Pinned Bottom Bar: [ <- ]  [ Check answer / Next ]  [ -> ]
            HorizontalDivider(color = dividerSubtle, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = { if (currentIndex > 0) currentIndex-- },
                    enabled = currentIndex > 0,
                    shape = RoundedCornerShape(10.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, borderSubtle),
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Previous",
                            tint = if (currentIndex > 0) palette.textPrimary else palette.textSecondary.copy(alpha = 0.4f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                val canCheck = !isChecked && if (q.isNumerical) pendingNum.isNotBlank() else pendingIndex != null
                val showTryAgain = isChecked && !isCorrectAttempt && !isSolutionVisible
                val actionLabel = when {
                    canCheck -> "Check answer"
                    showTryAgain -> "Try again"
                    isChecked && currentIndex < questions.lastIndex -> "Next question"
                    else -> "Check answer"
                }
                val actionEnabled = canCheck || showTryAgain || (isChecked && currentIndex < questions.lastIndex)

                Surface(
                    onClick = {
                        when {
                            canCheck -> {
                                if (q.isNumerical) {
                                    val typed = pendingNum.trim()
                                    submittedNumerical[q.id] = typed
                                    onAnswer(q, isNumericalAnswerMatch(typed, q.numericalAnswer), elapsed)
                                } else {
                                    val chosen = pendingIndex!!
                                    selectedAnswers[q.id] = chosen
                                    onAnswer(q, q.isCorrectOption(chosen), elapsed)
                                }
                            }
                            showTryAgain -> {
                                if (q.isNumerical) {
                                    submittedNumerical.remove(q.id)
                                    pendingNumerical.remove(q.id)
                                } else {
                                    selectedAnswers.remove(q.id)
                                    pendingSelections.remove(q.id)
                                }
                            }
                            isChecked && currentIndex < questions.lastIndex -> currentIndex++
                        }
                    },
                    enabled = actionEnabled,
                    shape = RoundedCornerShape(10.dp),
                    color = if (actionEnabled) brandPurple else chipBg,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = actionLabel,
                            color = if (actionEnabled) Color.White else palette.textSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Surface(
                    onClick = { if (currentIndex < questions.lastIndex) currentIndex++ },
                    enabled = currentIndex < questions.lastIndex,
                    shape = RoundedCornerShape(10.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, borderSubtle),
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Next",
                            tint = if (currentIndex < questions.lastIndex) palette.textPrimary else palette.textSecondary.copy(alpha = 0.4f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        if (showJumpGrid) {
            ModalBottomSheet(
                onDismissRequest = { showJumpGrid = false },
                containerColor = if (isDark) palette.cardSurface else Color(0xFFFCFBF9),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Jump to Question (${questions.size})",
                        color = palette.textPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 48.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                    ) {
                        gridItemsIndexed(questions) { idx, itemQ ->
                            val active = idx == currentIndex
                            val ans = selectedAnswers[itemQ.id]
                            val bg = when {
                                active -> brandPurple
                                ans != null && itemQ.isCorrectOption(ans) -> CorrectGreenBg
                                ans != null -> WrongRedBg
                                else -> chipBg
                            }
                            val fg = when {
                                active -> Color.White
                                ans != null && itemQ.isCorrectOption(ans) -> CorrectGreen
                                ans != null -> WrongRed
                                else -> palette.textPrimary
                            }
                            Box(
                                modifier = Modifier
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .clickable {
                                        currentIndex = idx
                                        showJumpGrid = false
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    color = fg,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        if (showPeriodicTable) {
            PeriodicTableSheet(onDismiss = { showPeriodicTable = false })
        }

        if (showConstantsSheet) {
            val constantsList = remember {
                listOf(
                    "Speed of light (c)" to "3.0 × 10^8 m/s",
                    "Planck's constant (h)" to "6.626 × 10^-34 J·s",
                    "Gas constant (R)" to "8.314 J/(mol·K) = 0.0821 L·atm/(mol·K)",
                    "Avogadro's number (N_A)" to "6.022 × 10^23 mol^-1",
                    "Boltzmann constant (k_B)" to "1.38 × 10^-23 J/K",
                    "Electron charge (e)" to "1.6 × 10^-19 C",
                    "1 eV" to "1.6 × 10^-19 J",
                    "Coulomb constant (1/4πε₀)" to "9 × 10^9 N·m^2/C^2",
                    "Permeability (μ₀)" to "4π × 10^-7 T·m/A",
                    "Stefan-Boltzmann (σ)" to "5.67 × 10^-8 W/(m^2·K^4)",
                    "Gravitational (G)" to "6.67 × 10^-11 N·m^2/kg^2",
                )
            }
            ModalBottomSheet(
                onDismissRequest = { showConstantsSheet = false },
                containerColor = Color.White,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Constants Quick-Peek",
                        color = palette.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Tip: Long-press any option A/B/C/D to strike it out!",
                        color = brandPurple,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(4.dp))
                    constantsList.forEach { (name, value) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(text = name, color = palette.textSecondary, fontSize = 12.sp)
                            Text(text = formatExamMath(value), color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }
        }
    }
}
