package com.xam.examhelper.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import java.time.LocalDate
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Timelapse
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xam.examhelper.data.Question
import com.xam.examhelper.data.UserProgress
import com.xam.examhelper.ui.components.FrostedCard
import com.xam.examhelper.ui.theme.LocalXamPalette

@Composable
fun RevisionScreen(
    progress: UserProgress,
    allQuestions: List<Question>,
    onOpenOopsZone: (subject: String) -> Unit,
    onOpenBlurZone: (subject: String) -> Unit,
    onOpenMemoryVault: (subject: String) -> Unit,
) {
    val palette = LocalXamPalette.current
    val subjects = listOf("All") + progress.selectedExam.subjects
    var selectedSubject by remember { mutableStateOf("All") }

    val subjectFiltered = remember(allQuestions, selectedSubject) {
        if (selectedSubject == "All") allQuestions
        else allQuestions.filter { it.subject.equals(selectedSubject, ignoreCase = true) }
    }

    val mistakeIds = progress.solvedQuestionIds - progress.correctQuestionIds
    val oopsCount = subjectFiltered.count { it.id in mistakeIds }
    val blurCount = subjectFiltered.count { it.id in progress.blurQuestionIds }
    val memoryCount = subjectFiltered.count { it.id in progress.bookmarkedQuestionIds }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "Revision",
                    color = palette.headerTitleColor,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Fix the oops, clear the blur, master the memory.",
                    color = palette.headerSubtitleColor,
                    fontSize = 14.sp,
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                subjects.forEach { subj ->
                    val selected = subj == selectedSubject
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) palette.ctaContainer else palette.headerChipBg)
                            .clickable { selectedSubject = subj }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = subj,
                            color = if (selected) palette.ctaContent else palette.headerTitleColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        item {
            RevisionBucketCard(
                title = "OOPS! ZONE",
                count = oopsCount,
                subtitle = "Fix your mistakes — wrong PYQ attempts",
                accentColor = Color(0xFFDC2626),
                icon = Icons.Rounded.ErrorOutline,
                onClick = { onOpenOopsZone(selectedSubject) },
            )
        }

        item {
            RevisionBucketCard(
                title = "BLUR ZONE",
                count = blurCount,
                subtitle = "For low confidence or slow (>90s) answers",
                accentColor = Color(0xFFD97706),
                icon = Icons.Rounded.Timelapse,
                onClick = { onOpenBlurZone(selectedSubject) },
            )
        }

        item {
            RevisionBucketCard(
                title = "MEMORY VAULT",
                count = memoryCount,
                subtitle = "Timed revision of your saved & high-yield Qs",
                accentColor = Color(0xFF2563EB),
                icon = Icons.Rounded.Psychology,
                onClick = { onOpenMemoryVault(selectedSubject) },
            )
        }

        item {
            StreakHeatmapCard(dailyActivityCounts = progress.dailyActivityCounts)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StreakHeatmapCard(dailyActivityCounts: Map<String, Int>) {
    val palette = LocalXamPalette.current
    val today = LocalDate.now()
    val last30Days = remember(dailyActivityCounts) {
        (29 downTo 0).map { offset ->
            val d = today.minusDays(offset.toLong())
            d.toString() to (dailyActivityCounts[d.toString()] ?: 0)
        }
    }
    val activeDays = last30Days.count { it.second > 0 }
    var currentStreak = 0
    for (i in last30Days.lastIndex downTo 0) {
        if (last30Days[i].second > 0) currentStreak++ else if (i < last30Days.lastIndex) break
    }

    FrostedCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        containerColor = palette.cardSecondarySurface,
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "30-Day Study Streak",
                    color = palette.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "$currentStreak day streak • $activeDays/30 active",
                    color = Color(0xFF2563EB),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(12.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                last30Days.forEach { (_, count) ->
                    val cellColor = when {
                        count >= 20 -> Color(0xFF1D4ED8)
                        count >= 5 -> Color(0xFF3B82F6)
                        count > 0 -> Color(0xFF93C5FD)
                        else -> Color(0x1F101419)
                    }
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(cellColor),
                    )
                }
            }
        }
    }
}

@Composable
private fun RevisionBucketCard(
    title: String,
    count: Int,
    subtitle: String,
    accentColor: Color,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    val palette = LocalXamPalette.current
    FrostedCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        color = accentColor,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = "$count Qs",
                            color = accentColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    color = palette.textSecondary,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(palette.cardSecondarySurface),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = palette.textPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
    }
}

@Composable
fun NotebookScreen(
    progress: UserProgress,
    bookmarkedQuestions: List<Question>,
    notedQuestions: List<Question>,
    onOpenBookmarks: () -> Unit,
    onOpenChapterBookmarks: (subject: String, chapter: String) -> Unit,
    onOpenMyNotes: () -> Unit,
) {
    val palette = LocalXamPalette.current
    var showSmartChapters by remember { mutableStateOf(false) }

    val chapterGroups = remember(bookmarkedQuestions) {
        bookmarkedQuestions
            .groupBy { it.subject to it.chapter }
            .entries
            .sortedByDescending { it.value.size }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "Notebook",
                    color = palette.headerTitleColor,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Your bookmarked PYQs, chapter-wise folders & notes.",
                    color = palette.headerSubtitleColor,
                    fontSize = 14.sp,
                )
            }
        }

        item {
            NotebookHubCard(
                title = "My Bookmarks",
                subtitle = "Collection of all your bookmarked PYQs (${bookmarkedQuestions.size} Qs)",
                icon = Icons.Rounded.Bookmark,
                accentColor = Color(0xFF4F46E5),
                onClick = onOpenBookmarks,
            )
        }

        item {
            NotebookHubCard(
                title = "Smart Notebooks",
                subtitle = "All your bookmarked Qs arranged chapter-wise (${chapterGroups.size} chapters)",
                icon = Icons.Rounded.FolderSpecial,
                accentColor = Color(0xFFDC2626),
                onClick = { showSmartChapters = !showSmartChapters },
            )
        }

        if (showSmartChapters) {
            if (chapterGroups.isEmpty()) {
                item {
                    FrostedCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                        Text(
                            text = "Bookmark any PYQ while practicing to organize it here chapter-wise.",
                            color = palette.textSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else {
                items(chapterGroups) { (key, qs) ->
                    val (subj, chap) = key
                    FrostedCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp,
                        containerColor = palette.cardSecondarySurface,
                        onClick = { onOpenChapterBookmarks(subj, chap) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = chap,
                                    color = palette.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = subj,
                                    color = palette.textSecondary,
                                    fontSize = 12.sp,
                                )
                            }
                            Text(
                                text = "${qs.size} Qs →",
                                color = Color(0xFF2563EB),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }

        item {
            NotebookHubCard(
                title = "My Notes",
                subtitle = "View all Qs in which you have added personal notes (${notedQuestions.size} Qs)",
                icon = Icons.Rounded.EditNote,
                accentColor = Color(0xFF059669),
                onClick = onOpenMyNotes,
            )
        }
    }
}

@Composable
private fun NotebookHubCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val palette = LocalXamPalette.current
    FrostedCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$title  ›",
                    color = palette.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    color = palette.textSecondary,
                    fontSize = 13.sp,
                )
            }
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}
