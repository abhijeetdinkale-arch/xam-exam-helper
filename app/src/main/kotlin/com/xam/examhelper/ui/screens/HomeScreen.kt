package com.xam.examhelper.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import com.xam.examhelper.data.ExamPaper
import com.xam.examhelper.data.ExamType
import com.xam.examhelper.data.RevisionNote
import com.xam.examhelper.data.UserProgress
import com.xam.examhelper.ui.components.BlackPillButton
import com.xam.examhelper.ui.components.FrostedCard
import com.xam.examhelper.ui.components.PixelSubjectIcon
import com.xam.examhelper.ui.components.LegalAboutSheet
import com.xam.examhelper.ui.theme.LocalXamPalette
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    progress: UserProgress,
    totalQuestions: Int,
    notes: List<RevisionNote>,
    subjectQuestionCounts: Map<String, Int>,
    latestPaper: ExamPaper?,
    onToggleTheme: () -> Unit,
    onSwitchExam: (ExamType) -> Unit,
    onOpenSubject: (subject: String) -> Unit,
    onStartFocusPyqs: (subject: String, chapter: String) -> Unit,
    onOpenNextNote: (noteId: String) -> Unit,
    onOpenLatestPaper: (paperId: String) -> Unit,
    onOpenMistakes: () -> Unit = {},
    onOpenBlurZone: () -> Unit = {},
    onOpenBookmarks: () -> Unit = {},
    onOpenSearch: () -> Unit = {},
    onUpdateProfile: (name: String, exam: ExamType, cls: String, year: Int, dailyGoal: Int) -> Unit = { _, _, _, _, _ -> },
    onExportBackup: () -> String = { "{}" },
    onImportBackup: (String) -> Boolean = { false },
) {
    val palette = LocalXamPalette.current
    val brandPurple = if (palette.isDarkAtmospheric) Color(0xFFA78BFA) else Color(0xFF6D28D9)
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var showProfileSheet by remember { mutableStateOf(false) }
    var showLegalSheet by remember { mutableStateOf(false) }
    val today = LocalDate.now()
    val dateLabel = today.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
    val examTargetDate = LocalDate.of(progress.targetYear, 5, 4)
    val daysLeft = ChronoUnit.DAYS.between(today, examTargetDate).coerceAtLeast(0L)
    val greetingName = progress.userName.ifBlank { "Aspirant" }

    val accuracyPercent = if (progress.solvedQuestionIds.isNotEmpty()) {
        (progress.correctQuestionIds.size * 100) / progress.solvedQuestionIds.size
    } else 0
    val mistakesCount = (progress.solvedQuestionIds - progress.correctQuestionIds).size
    val bookmarksCount = progress.bookmarkedQuestionIds.size

    val goalTarget = progress.dailyGoalTarget.coerceAtLeast(1)
    val goalFraction = (progress.todaySolvedCount.toFloat() / goalTarget).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header: Compact Etsy branding + personalized greeting + Theme/Profile controls
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(brandPurple.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "Etsy.",
                                color = brandPurple,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        Text(
                            text = dateLabel,
                            color = palette.headerSubtitleColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    Text(
                        text = "Hey, $greetingName",
                        color = palette.headerTitleColor,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(palette.headerChipBg)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenSearch()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search questions & notes",
                            tint = palette.headerTitleColor,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(palette.headerChipBg)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleTheme()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (palette.isDarkAtmospheric) {
                                Icons.Rounded.LightMode
                            } else {
                                Icons.Rounded.DarkMode
                            },
                            contentDescription = "Toggle theme",
                            tint = palette.headerTitleColor,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(palette.headerChipBg)
                            .clickable { showProfileSheet = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Profile",
                            tint = palette.headerTitleColor,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }

        // Redesigned Daily Target Card
        item {
            val goalPercent = (goalFraction * 100).toInt()
            val streakCount = progress.practicedDayIndices.size
            val streakLabel = if (streakCount <= 0) "Start your study streak" else "$streakCount-day study streak"
            val motivation = when {
                progress.todaySolvedCount >= goalTarget -> "Daily target complete. Keep going!"
                progress.todaySolvedCount > 0 -> "Small steps. Big ranks."
                else -> "Start with one question today."
            }

            FrostedCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "YOUR DAILY TARGET",
                                color = palette.textSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "${progress.todaySolvedCount} / $goalTarget",
                                    color = palette.textPrimary,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "questions",
                                    color = palette.textSecondary,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(bottom = 3.dp),
                                )
                            }
                            Text(
                                text = motivation,
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                            )
                        }

                        Box(
                            modifier = Modifier.size(60.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.size(60.dp)) {
                                val strokeWidth = 4.5.dp.toPx()
                                drawArc(
                                    color = palette.cardBorder,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                )
                                drawArc(
                                    color = brandPurple,
                                    startAngle = -90f,
                                    sweepAngle = 360f * goalFraction,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                )
                            }
                            Text(
                                text = "$goalPercent%",
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    HorizontalDivider(color = palette.cardBorder, thickness = 1.dp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color(0xFFEA580C),
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = streakLabel,
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        Text(
                            text = "$accuracyPercent% accuracy",
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }

        // Practice by subject: vertical cards with subject-specific pastel icon badges & thin borders
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Practice by subject",
                        color = palette.headerTitleColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = progress.selectedExam.displayName,
                        color = palette.headerSubtitleColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }

                val subjects = progress.selectedExam.subjects
                subjects.forEach { subj ->
                    val qCount = subjectQuestionCounts[subj] ?: 0
                    val formattedCount = String.format(Locale.US, "%,d", qCount)
                    val (accentColor, badgeBg) = when (subj.lowercase()) {
                        "physics" -> Color(0xFF7C3AED) to Color(0xFFEDE9FE)
                        "chemistry" -> Color(0xFF15803D) to Color(0xFFE6F4EA)
                        "mathematics" -> Color(0xFFC2410C) to Color(0xFFFDECE2)
                        "botany" -> Color(0xFF047857) to Color(0xFFD1FAE5)
                        "zoology" -> Color(0xFFBE123C) to Color(0xFFFFE4E6)
                        else -> brandPurple to Color(0xFFEDE9FE)
                    }
                    val cardBg = if (palette.isDarkAtmospheric) palette.cardSurface else Color(0xFFFCFBF9)
                    val cardBorder = if (palette.isDarkAtmospheric) palette.cardBorder else Color(0x221C1917)
                    val iconTint = if (palette.isDarkAtmospheric) accentColor.copy(alpha = 0.9f) else accentColor
                    val iconContainer = if (palette.isDarkAtmospheric) accentColor.copy(alpha = 0.16f) else badgeBg

                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenSubject(subj)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = cardBg,
                        border = BorderStroke(1.dp, cardBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(iconContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                PixelSubjectIcon(
                                    subject = subj,
                                    tint = iconTint,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = subj,
                                    color = palette.textPrimary,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "$formattedCount previous year questions",
                                    color = palette.textSecondary,
                                    fontSize = 12.sp,
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.NorthEast,
                                contentDescription = "Open $subj",
                                tint = iconTint,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        // Compact Bookmarks + Mistake Bank Utility Shortcuts
        item {
            val utilityBg = if (palette.isDarkAtmospheric) palette.cardSurface else Color(0xFFFCFBF9)
            val utilityBorder = if (palette.isDarkAtmospheric) palette.cardBorder else Color(0x1F1C1917)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    onClick = onOpenBookmarks,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = utilityBg,
                    border = BorderStroke(1.dp, utilityBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                tint = brandPurple,
                                modifier = Modifier.size(17.dp),
                            )
                            Column {
                                Text(
                                    text = "Bookmarks",
                                    color = palette.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "$bookmarksCount saved",
                                    color = palette.textSecondary,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.NorthEast,
                            contentDescription = "Open Bookmarks",
                            tint = palette.textSecondary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
                Surface(
                    onClick = onOpenMistakes,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = utilityBg,
                    border = BorderStroke(1.dp, utilityBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = brandPurple,
                                modifier = Modifier.size(17.dp),
                            )
                            Column {
                                Text(
                                    text = "Mistake bank",
                                    color = palette.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "$mistakesCount to retry",
                                    color = palette.textSecondary,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.NorthEast,
                            contentDescription = "Open Mistake Bank",
                            tint = palette.textSecondary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }

        // Editorial Latest Exam Card
        if (latestPaper != null) {
            item {
                val isPartial = latestPaper.questionCount in 1..40
                val metaText = buildString {
                    append("${latestPaper.questionCount} Qs • ${latestPaper.durationMinutes} min")
                    if (isPartial) append(" • Partial set")
                }
                FrostedCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    onClick = { onOpenLatestPaper(latestPaper.id) },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "LATEST EXAM • ${latestPaper.year}",
                                color = brandPurple,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                            )
                            Text(
                                text = metaText,
                                color = palette.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = latestPaper.title,
                                color = palette.textPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(12.dp))
                            BlackPillButton(
                                text = "Start",
                                leadingIcon = Icons.Rounded.PlayArrow,
                                onClick = { onOpenLatestPaper(latestPaper.id) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showProfileSheet) {
        var draftName by remember(progress.userName) { mutableStateOf(progress.userName) }
        var draftExam by remember(progress.selectedExam) { mutableStateOf(progress.selectedExam) }
        var draftClass by remember(progress.currentClass) { mutableStateOf(progress.currentClass) }
        var draftYear by remember(progress.targetYear) { mutableIntStateOf(progress.targetYear) }
        var draftGoal by remember(progress.dailyGoalTarget) { mutableIntStateOf(progress.dailyGoalTarget) }
        var backupStatus by remember { mutableStateOf<String?>(null) }

        val exportLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("application/json"),
        ) { uri ->
            if (uri != null) {
                try {
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                        it.write(onExportBackup())
                    }
                    backupStatus = "Backup saved ✓"
                } catch (_: Exception) {
                    backupStatus = "Could not save backup"
                }
            }
        }

        val importLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
        ) { uri ->
            if (uri != null) {
                try {
                    val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    backupStatus = if (raw != null && onImportBackup(raw)) {
                        "Progress restored ✓"
                    } else {
                        "Invalid backup file"
                    }
                } catch (_: Exception) {
                    backupStatus = "Could not read backup"
                }
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showProfileSheet = false },
            containerColor = Color.White,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Profile & Daily Goal",
                    color = palette.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    label = { Text("Your Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Target Exam", color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExamType.entries.chunked(2).forEach { rowExams ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowExams.forEach { exam ->
                                val sel = exam == draftExam
                                Surface(
                                    shape = CircleShape,
                                    color = if (sel) palette.ctaContainer else palette.cardSecondarySurface,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .clickable { draftExam = exam },
                                ) {
                                    Box(modifier = Modifier.padding(vertical = 9.dp), contentAlignment = Alignment.Center) {
                                        Text(
                                            text = exam.displayName,
                                            color = if (sel) palette.ctaContent else palette.textPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Text("Class & Target Year", color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("11th", "12th", "Dropper").forEach { cls ->
                        val sel = cls == draftClass
                        Surface(
                            shape = CircleShape,
                            color = if (sel) palette.ctaContainer else palette.cardSecondarySurface,
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable { draftClass = cls },
                        ) {
                            Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                Text(cls, color = if (sel) palette.ctaContent else palette.textPrimary, fontSize = 12.sp)
                            }
                        }
                    }
                    listOf(2026, 2027, 2028).forEach { yr ->
                        val sel = yr == draftYear
                        Surface(
                            shape = CircleShape,
                            color = if (sel) brandPurple else palette.cardSecondarySurface,
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable { draftYear = yr },
                        ) {
                            Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                Text("$yr", color = if (sel) Color.White else palette.textPrimary, fontSize = 12.sp)
                            }
                        }
                    }
                }
                Text("Daily PYQ Goal", color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(15, 30, 50, 75).forEach { goal ->
                        val sel = goal == draftGoal
                        Surface(
                            shape = CircleShape,
                            color = if (sel) palette.ctaContainer else palette.cardSecondarySurface,
                            border = BorderStroke(1.dp, Color.Transparent),
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable { draftGoal = goal },
                        ) {
                            Box(modifier = Modifier.padding(vertical = 9.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$goal Qs",
                                    color = if (sel) palette.ctaContent else palette.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
                BlackPillButton(
                    text = "Save Changes",
                    onClick = {
                        onUpdateProfile(draftName, draftExam, draftClass, draftYear, draftGoal)
                        showProfileSheet = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = palette.cardSecondarySurface,
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .clickable { exportLauncher.launch("xam_backup.json") },
                    ) {
                        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Text("Export Backup", color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = palette.cardSecondarySurface,
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .clickable { importLauncher.launch(arrayOf("application/json", "text/*")) },
                    ) {
                        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Text("Restore Backup", color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                if (backupStatus != null) {
                    Text(
                        text = backupStatus!!,
                        color = brandPurple,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .clickable {
                            showProfileSheet = false
                            showLegalSheet = true
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "About, Privacy Policy & Terms",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    if (showLegalSheet) {
        LegalAboutSheet(onDismiss = { showLegalSheet = false })
    }
}
