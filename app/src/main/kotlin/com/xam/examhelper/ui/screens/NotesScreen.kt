package com.xam.examhelper.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xam.examhelper.data.RevisionNote
import com.xam.examhelper.data.UserProgress
import com.xam.examhelper.ui.components.BlackPillButton
import com.xam.examhelper.ui.components.FrostedCard
import com.xam.examhelper.ui.components.SubjectChipRow
import com.xam.examhelper.ui.theme.CorrectGreen
import com.xam.examhelper.ui.theme.CorrectGreenBg
import com.xam.examhelper.ui.theme.LocalXamPalette
import com.xam.examhelper.ui.theme.WrongRed
import com.xam.examhelper.ui.theme.WrongRedBg

private data class StudyFlashcard(
    val id: String,
    val badge: String,
    val frontPrompt: String,
    val backAnswer: String,
    val isFormula: Boolean,
)

private fun buildFlashcardsForNote(note: RevisionNote): List<StudyFlashcard> {
    val cards = mutableListOf<StudyFlashcard>()
    note.formulas.forEachIndexed { idx, f ->
        val cleanLhs = if ("=" in f) {
            f.substringBefore("=").trim().replace("_", " ")
        } else if (":" in f) {
            f.substringBefore(":").trim().replace("_", " ")
        } else ""

        val prompt = if (cleanLhs.length in 2..36) {
            "Recall formula for:\n$cleanLhs"
        } else {
            "Recall Formula #${idx + 1}\n(${note.chapter})"
        }
        cards.add(
            StudyFlashcard(
                id = "${note.id}_f_$idx",
                badge = "FORMULA • ${idx + 1}/${note.formulas.size}",
                frontPrompt = prompt,
                backAnswer = f,
                isFormula = true,
            )
        )
    }
    note.keyPoints.forEachIndexed { idx, pt ->
        val clue = when {
            ":" in pt && pt.indexOf(":") in 4..45 ->
                "Concept check:\n${pt.substringBefore(":").trim()}"
            "," in pt && pt.indexOf(",") in 10..50 ->
                "Complete the rule:\n${pt.substringBefore(",").trim()}..."
            else ->
                "High-Yield Concept #${idx + 1}\n(${note.chapter})"
        }
        cards.add(
            StudyFlashcard(
                id = "${note.id}_k_$idx",
                badge = "KEY CONCEPT • ${idx + 1}/${note.keyPoints.size}",
                frontPrompt = clue,
                backAnswer = pt,
                isFormula = false,
            )
        )
    }
    return cards
}

@Composable
fun NotesScreen(
    progress: UserProgress,
    notes: List<RevisionNote>,
    onOpenNote: (String) -> Unit,
) {
    val palette = LocalXamPalette.current
    val subjects = progress.selectedExam.subjects
    var selectedSubject by remember(progress.selectedExam) { mutableStateOf(subjects.first()) }
    val filteredNotes = remember(selectedSubject, notes) {
        notes.filter { it.subject.equals(selectedSubject, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 156.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "Notes",
                    color = palette.headerTitleColor,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Revision cards, flashcards & guides",
                    color = palette.headerSubtitleColor,
                    fontSize = 15.sp,
                )
                Spacer(Modifier.height(14.dp))
                SubjectChipRow(
                    subjects = subjects,
                    selectedSubject = selectedSubject,
                    onSelect = { selectedSubject = it },
                )
            }
        }

        items(filteredNotes, key = { it.id }) { note ->
            val isRead = note.id in progress.readNoteIds
            val cardCount = note.formulas.size + note.keyPoints.size
            FrostedCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                onClick = { onOpenNote(note.id) },
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = note.chapter,
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Icon(
                            imageVector = if (isRead) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.RadioButtonUnchecked
                            },
                            contentDescription = if (isRead) "Read" else "Unread",
                            tint = if (isRead) CorrectGreen else palette.textSecondary.copy(alpha = 0.5f),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = note.title,
                        color = palette.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = note.summary,
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Functions,
                                contentDescription = null,
                                tint = palette.textPrimary,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${note.formulas.size} formulas",
                                color = palette.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Style,
                                contentDescription = null,
                                tint = palette.textPrimary,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "$cardCount flashcards",
                                color = palette.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Description,
                                contentDescription = null,
                                tint = palette.textSecondary,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${note.readTimeMinutes}m",
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoteDetailScreen(
    note: RevisionNote,
    isRead: Boolean,
    onToggleRead: () -> Unit,
    onBack: () -> Unit,
) {
    val palette = LocalXamPalette.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Revision, 1 = Flashcards, 2 = Full Guide

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.backgroundBrush)
            .safeDrawingPadding(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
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
                        text = "${note.subject} • ${note.readTimeMinutes}m",
                        color = palette.headerSubtitleColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            item {
                Column {
                    Text(
                        text = note.chapter,
                        color = palette.headerSubtitleColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = note.title,
                        color = palette.headerTitleColor,
                        fontSize = 24.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            // 3-Mode Switcher: Revision Cards | Flashcards | Full Guide
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(palette.cardSecondarySurface)
                        .padding(4.dp),
                ) {
                    listOf("Notes", "Flashcards", "Full Guide").forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (active) palette.ctaContainer else Color.Transparent)
                                .clickable { selectedTab = idx }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                color = if (active) palette.ctaContent else palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    item {
                        FrostedCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = "Key Formulas",
                                    color = palette.textPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(Modifier.height(10.dp))
                                note.formulas.forEach { formula ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(palette.cardSecondarySurface)
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                    ) {
                                        Text(
                                            text = formula,
                                            color = palette.textPrimary,
                                            fontSize = 13.sp,
                                            fontFamily = FontFamily.Monospace,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        FrostedCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = "High-Yield Points",
                                    color = palette.textPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(Modifier.height(10.dp))
                                note.keyPoints.forEach { point ->
                                    Row(
                                        modifier = Modifier.padding(vertical = 5.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Text(
                                            text = "•",
                                            color = palette.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(end = 8.dp),
                                        )
                                        Text(
                                            text = point,
                                            color = palette.textPrimary,
                                            fontSize = 14.sp,
                                            lineHeight = 20.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        FlashcardDeckView(note = note)
                    }
                }

                else -> {
                    item {
                        FrostedCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "Full Chapter Notes",
                                    color = palette.textSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = note.fullGuide,
                                    color = palette.textPrimary,
                                    fontSize = 15.sp,
                                    lineHeight = 23.sp,
                                )
                            }
                        }
                    }
                }
            }

            item {
                BlackPillButton(
                    text = if (isRead) "Marked as Read ✓" else "Mark Note as Read",
                    onClick = onToggleRead,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun FlashcardDeckView(note: RevisionNote) {
    val palette = LocalXamPalette.current
    val initialCards = remember(note.id) { buildFlashcardsForNote(note) }
    val deck = remember(note.id) { mutableStateListOf<StudyFlashcard>().apply { addAll(initialCards) } }
    var masteredCount by remember(note.id) { mutableIntStateOf(0) }
    var isFlipped by remember(note.id) { mutableStateOf(false) }

    val total = initialCards.size.coerceAtLeast(1)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Mastery progress bar
        FrostedCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "$masteredCount / $total mastered",
                        color = palette.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "${deck.size} left in deck",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { masteredCount.toFloat() / total },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = CorrectGreen,
                    trackColor = Color(0x1A101419),
                    strokeCap = StrokeCap.Round,
                )
            }
        }

        if (deck.isEmpty()) {
            FrostedCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 28.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Deck Complete!",
                        color = palette.textPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "You mastered all $total flashcards for ${note.chapter}.",
                        color = palette.textSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(18.dp))
                    BlackPillButton(
                        text = "Shuffle & Practice Again",
                        leadingIcon = Icons.Rounded.Refresh,
                        onClick = {
                            deck.clear()
                            deck.addAll(initialCards.shuffled())
                            masteredCount = 0
                            isFlipped = false
                        },
                    )
                }
            }
        } else {
            val card = deck.first()

            // Flippable Flashcard
            FrostedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                cornerRadius = 28.dp,
                containerColor = if (isFlipped) Color(0xFFF7FAFF) else palette.cardSurface,
                onClick = { isFlipped = !isFlipped },
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(22.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.cardSecondarySurface)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = card.badge,
                                color = palette.textPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = if (isFlipped) "ANSWER" else "QUESTION",
                            color = palette.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    AnimatedContent(
                        targetState = isFlipped,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
                        modifier = Modifier.align(Alignment.Center),
                        label = "flashcard_flip",
                    ) { flipped ->
                        if (!flipped) {
                            Text(
                                text = card.frontPrompt,
                                color = palette.textPrimary,
                                fontSize = 20.sp,
                                lineHeight = 28.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                            )
                        } else {
                            Text(
                                text = card.backAnswer,
                                color = palette.textPrimary,
                                fontSize = if (card.isFormula) 17.sp else 15.sp,
                                lineHeight = 24.sp,
                                fontFamily = if (card.isFormula) FontFamily.Monospace else FontFamily.Default,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = palette.textSecondary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isFlipped) "Tap to flip back" else "Tap card to reveal answer",
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                        )
                    }
                }
            }

            // Self-rating buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .clickable {
                            val current = deck.removeAt(0)
                            deck.add(current)
                            isFlipped = false
                        },
                    shape = CircleShape,
                    color = WrongRedBg,
                    border = BorderStroke(1.dp, WrongRed.copy(alpha = 0.4f)),
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = WrongRed,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Revise Again",
                            color = WrongRed,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .clickable {
                            deck.removeAt(0)
                            masteredCount++
                            isFlipped = false
                        },
                    shape = CircleShape,
                    color = CorrectGreenBg,
                    border = BorderStroke(1.dp, CorrectGreen.copy(alpha = 0.4f)),
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = CorrectGreen,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Know It",
                            color = CorrectGreen,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}
