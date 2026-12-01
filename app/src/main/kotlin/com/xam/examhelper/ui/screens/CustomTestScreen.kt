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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xam.examhelper.data.ChapterSummary
import com.xam.examhelper.data.UserProgress
import com.xam.examhelper.ui.components.BlackPillButton
import com.xam.examhelper.ui.components.FrostedCard
import com.xam.examhelper.ui.components.SubjectChipRow
import com.xam.examhelper.ui.theme.LocalXamPalette

@Composable
fun CustomTestScreen(
    progress: UserProgress,
    getChapters: (String) -> List<ChapterSummary>,
    onStartCustomTest: (
        subject: String,
        chapters: Set<String>,
        count: Int,
        unattemptedOnly: Boolean,
        timed: Boolean,
    ) -> Unit,
    onBack: () -> Unit,
) {
    val palette = LocalXamPalette.current
    val subjects = progress.selectedExam.subjects
    var selectedSubject by remember { mutableStateOf(subjects.first()) }
    var selectedChapters by remember(selectedSubject) { mutableStateOf<Set<String>>(emptySet()) }
    var selectedCount by remember { mutableIntStateOf(30) }
    var unattemptedOnly by remember { mutableStateOf(true) }
    var timedMode by remember { mutableStateOf(true) }

    val chapters = remember(selectedSubject) {
        getChapters(selectedSubject).filter { it.totalQuestions > 0 }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.backgroundBrush)
            .safeDrawingPadding(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(palette.headerChipBg)
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = palette.headerTitleColor,
                        )
                    }
                    Text(
                        text = if (selectedChapters.isEmpty()) "All chapters" else "${selectedChapters.size} selected",
                        color = palette.headerSubtitleColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            item {
                Column {
                    Text(
                        text = "Custom Practice Test",
                        color = palette.headerTitleColor,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Pick chapters, question count & mode",
                        color = palette.headerSubtitleColor,
                        fontSize = 14.sp,
                    )
                    Spacer(Modifier.height(12.dp))
                    SubjectChipRow(
                        subjects = subjects,
                        selectedSubject = selectedSubject,
                        onSelect = { selectedSubject = it },
                    )
                }
            }

            // Question count + switches
            item {
                FrostedCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Questions",
                            color = palette.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15, 30, 45).forEach { cnt ->
                                val active = selectedCount == cnt
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .background(if (active) palette.ctaContainer else palette.cardSecondarySurface)
                                        .clickable { selectedCount = cnt }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "$cnt Qs",
                                        color = if (active) palette.ctaContent else palette.textPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Unattempted questions only",
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                            )
                            Switch(
                                checked = unattemptedOnly,
                                onCheckedChange = { unattemptedOnly = it },
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Timed test mode (+4 / -1)",
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                            )
                            Switch(
                                checked = timedMode,
                                onCheckedChange = { timedMode = it },
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Select Chapters (optional — blank = all)",
                    color = palette.headerTitleColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            items(chapters, key = { "${it.subject}_${it.number}_${it.chapter}" }) { ch ->
                val checked = ch.chapter in selectedChapters
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            selectedChapters = if (checked) {
                                selectedChapters - ch.chapter
                            } else {
                                selectedChapters + ch.chapter
                            }
                        },
                    shape = RoundedCornerShape(18.dp),
                    color = if (checked) palette.ctaContainer.copy(alpha = 0.14f) else palette.cardSurface,
                    border = BorderStroke(
                        width = if (checked) 1.5.dp else 1.dp,
                        color = if (checked) palette.ctaContainer else palette.cardBorder,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${ch.number}. ${ch.chapter}",
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "${ch.totalQuestions} Qs available",
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                            )
                        }
                        if (checked) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(palette.ctaContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = palette.ctaContent,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            BlackPillButton(
                text = "Start $selectedCount-Question Test",
                leadingIcon = Icons.Rounded.PlayArrow,
                onClick = {
                    onStartCustomTest(
                        selectedSubject,
                        selectedChapters,
                        selectedCount,
                        unattemptedOnly,
                        timedMode,
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
