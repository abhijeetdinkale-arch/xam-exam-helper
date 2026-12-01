package com.xam.examhelper.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xam.examhelper.data.ChapterSummary
import com.xam.examhelper.data.ChapterWeightage
import com.xam.examhelper.data.ExamType
import com.xam.examhelper.data.PracticeFilter
import com.xam.examhelper.data.Question
import com.xam.examhelper.data.WeightageTier
import com.xam.examhelper.ui.components.PixelChapterIcon
import com.xam.examhelper.ui.theme.CorrectGreen
import com.xam.examhelper.ui.theme.LocalXamPalette
import com.xam.examhelper.ui.theme.WrongRed

@Composable
fun ChapterHubScreen(
    summary: ChapterSummary,
    questions: List<Question>,
    selectedExam: ExamType = ExamType.NEET,
    solvedQuestionIds: Set<String> = emptySet(),
    resumeIndex: Int,
    hasMatchingNote: Boolean,
    onStartPractice: (difficultyFilter: String?, practiceFilter: PracticeFilter) -> Unit,
    onStartTopicQuestions: (title: String, List<Question>) -> Unit = { _, _ -> },
    onOpenQuestionAt: (List<Question>, Int) -> Unit = { _, _ -> },
    onOpenNotes: () -> Unit,
    onBack: () -> Unit,
) {
    val palette = LocalXamPalette.current
    val isDark = palette.isDarkAtmospheric
    val screenBg = if (isDark) Color.Transparent else Color(0xFFF7F5F0)
    val cardBg = if (isDark) palette.cardSurface else Color(0xFFFCFBF9)
    val borderSubtle = if (isDark) palette.cardBorder else Color(0x1F1C1917)
    val dividerSubtle = if (isDark) palette.cardBorder else Color(0x171C1917)
    val brandPurple = if (isDark) Color(0xFFA78BFA) else Color(0xFF6D28D9)
    val heroPurple = Color(0xFF1E1248)

    val easyCount = questions.count { it.difficulty == "Easy" }
    val modCount = questions.count { it.difficulty == "Moderate" }
    val hardCount = questions.count { it.difficulty == "Hard" }
    val weightInfo = if (!summary.isRemoved) {
        ChapterWeightage.forChapter(selectedExam, summary.subject, summary.chapter)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (isDark) Modifier.background(palette.backgroundBrush)
                else Modifier.background(screenBg)
            )
            .safeDrawingPadding(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Top Bar: Back | SUBJECT / CLASS 11 + Bookmark
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "${summary.subject.uppercase()} / CLASS ${summary.classLevel}",
                            color = palette.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.8.sp,
                        )
                        Icon(
                            imageVector = Icons.Rounded.BookmarkBorder,
                            contentDescription = "Chapter Notes",
                            tint = palette.textPrimary,
                            modifier = Modifier
                                .size(19.dp)
                                .clickable(onClick = onOpenNotes),
                        )
                    }
                }
            }

            // Chapter Hero Title + Pixel Icon
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "CHAPTER %02d".format(summary.number),
                            color = brandPurple,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                        )
                        Text(
                            text = summary.chapter,
                            color = palette.textPrimary,
                            fontSize = 26.sp,
                            lineHeight = 31.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${questions.size} PYQs · 2000–2026",
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                        )
                    }
                    PixelChapterIcon(
                        subject = summary.subject,
                        chapter = summary.chapter,
                        tint = brandPurple,
                        modifier = Modifier.size(62.dp),
                    )
                }
            }

            // Deep Purple Continue Practice Hero Card
            item {
                val hasResume = resumeIndex > 0
                Surface(
                    onClick = { onStartPractice(null, PracticeFilter.ALL) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = heroPurple,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = if (hasResume) "PICK UP WHERE YOU LEFT OFF" else "READY TO PRACTICE",
                                    color = Color(0xFFC4B5FD),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.9.sp,
                                )
                                Text(
                                    text = if (hasResume) "Continue practice" else "Start practice",
                                    color = Color.White,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (hasResume) {
                                        "Resume question ${resumeIndex + 1}"
                                    } else {
                                        "All ${questions.size} previous year questions"
                                    },
                                    color = Color(0xFFD1D5DB),
                                    fontSize = 12.sp,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Start",
                                    tint = Color(0xFF1C1917),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        HorizontalDivider(color = Color(0x26FFFFFF), thickness = 1.dp)
                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Browse all ${questions.size} questions",
                                color = Color(0xFFE5E7EB),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Icon(
                                imageVector = Icons.Rounded.NorthEast,
                                contentDescription = null,
                                tint = Color(0xFFE5E7EB),
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
            }

            // Practice by difficulty
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Practice by difficulty",
                        color = palette.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DifficultyEditorialCard(
                            label = "Easy",
                            count = easyCount,
                            level = 1,
                            activeColor = CorrectGreen,
                            cardBg = cardBg,
                            borderColor = borderSubtle,
                            modifier = Modifier.weight(1f),
                            onClick = { onStartPractice("Easy", PracticeFilter.ALL) },
                        )
                        DifficultyEditorialCard(
                            label = "Moderate",
                            count = modCount,
                            level = 2,
                            activeColor = Color(0xFFD97706),
                            cardBg = cardBg,
                            borderColor = borderSubtle,
                            modifier = Modifier.weight(1f),
                            onClick = { onStartPractice("Moderate", PracticeFilter.ALL) },
                        )
                        DifficultyEditorialCard(
                            label = "Hard",
                            count = hardCount,
                            level = 3,
                            activeColor = WrongRed,
                            cardBg = cardBg,
                            borderColor = borderSubtle,
                            modifier = Modifier.weight(1f),
                            onClick = { onStartPractice("Hard", PracticeFilter.ALL) },
                        )
                    }
                }
            }

            // Your progress (flat editorial section)
            item {
                val totalCount = summary.totalQuestions.coerceAtLeast(1)
                val completionFraction = (summary.solvedCount.toFloat() / totalCount).coerceIn(0f, 1f)
                val completionPct = (completionFraction * 100).toInt()
                val accuracyText = if (summary.solvedCount > 0) {
                    "${(summary.correctCount * 100) / summary.solvedCount}%"
                } else "—"

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HorizontalDivider(color = dividerSubtle, thickness = 1.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Your progress",
                            color = palette.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "$completionPct% complete",
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(if (isDark) palette.cardBorder else Color(0xFFE5E0D8)),
                    ) {
                        if (completionFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(completionFraction)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(brandPurple),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${summary.solvedCount}/${summary.totalQuestions}",
                                color = palette.textPrimary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Solved",
                                color = palette.textSecondary,
                                fontSize = 11.sp,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${summary.correctCount}",
                                color = palette.textPrimary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Correct",
                                color = palette.textSecondary,
                                fontSize = 11.sp,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = accuracyText,
                                color = palette.textPrimary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Accuracy",
                                color = palette.textSecondary,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
            }

            // Exam insights
            if (weightInfo != null) {
                item {
                    val priorityLabel = when (weightInfo.tier) {
                        WeightageTier.HIGH -> "High priority"
                        WeightageTier.MEDIUM -> "Medium priority"
                        WeightageTier.LOW -> "Low priority"
                    }
                    val priorityColor = when (weightInfo.tier) {
                        WeightageTier.HIGH -> brandPurple
                        WeightageTier.MEDIUM -> Color(0xFFB45309)
                        WeightageTier.LOW -> palette.textSecondary
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        HorizontalDivider(color = dividerSubtle, thickness = 1.dp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Exam insights",
                                color = palette.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = priorityLabel,
                                color = priorityColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = cardBg,
                            border = BorderStroke(1.dp, borderSubtle),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "Expected questions",
                                            color = palette.textSecondary,
                                            fontSize = 11.sp,
                                        )
                                        Text(
                                            text = weightInfo.expectedQuestions,
                                            color = palette.textPrimary,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "Estimated weightage",
                                            color = palette.textSecondary,
                                            fontSize = 11.sp,
                                        )
                                        Text(
                                            text = weightInfo.weightagePercent,
                                            color = palette.textPrimary,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }

                                HorizontalDivider(color = dividerSubtle, thickness = 1.dp)

                                Text(
                                    text = "Based on 2025–2026 ${selectedExam.displayName} paper trends",
                                    color = palette.textSecondary,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pinned Bottom CTA: Start practicing ->
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(if (isDark) Color(0xE60B1426) else Color(0xF2F7F5F0))
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Surface(
                onClick = { onStartPractice(null, PracticeFilter.ALL) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = palette.ctaContainer,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Start practicing →",
                        color = palette.ctaContent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun DifficultyEditorialCard(
    label: String,
    count: Int,
    level: Int,
    activeColor: Color,
    cardBg: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = LocalXamPalette.current
    val inactiveBar = Color(0xFFE2DDD5)

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = cardBg,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // 3-bar difficulty signal meter
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.height(14.dp),
            ) {
                listOf(6.dp, 10.dp, 14.dp).forEachIndexed { idx, barHeight ->
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(barHeight)
                            .clip(RoundedCornerShape(1.5.dp))
                            .background(if (idx < level) activeColor else inactiveBar),
                    )
                }
            }
            Text(
                text = label,
                color = palette.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = "$count",
                color = palette.textPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Questions",
                color = palette.textSecondary,
                fontSize = 11.sp,
            )
        }
    }
}
