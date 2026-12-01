package com.xam.examhelper.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xam.examhelper.data.Question
import com.xam.examhelper.data.RevisionNote
import com.xam.examhelper.ui.components.FrostedCard
import com.xam.examhelper.ui.theme.LocalXamPalette

@Composable
fun SearchOverlay(
    searchAll: (String) -> Pair<List<RevisionNote>, List<Question>>,
    onOpenNote: (String) -> Unit,
    onOpenChapterPyqs: (subject: String, chapter: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalXamPalette.current
    var query by remember { mutableStateOf("") }
    val (matchedNotes, matchedQuestions) = remember(query) { searchAll(query) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.backgroundBrush)
            .safeDrawingPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Search chapters, formulas, PYQs...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = palette.cardSurface,
                        unfocusedContainerColor = palette.cardSurface,
                        focusedBorderColor = palette.cardBorder,
                        unfocusedBorderColor = palette.cardBorder,
                    ),
                )
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(palette.headerChipBg)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close search",
                        tint = palette.headerTitleColor,
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (query.isBlank()) {
                    item {
                        Text(
                            text = "Try searching \"photoelectric\", \"optics\", \"mendel\", or \"enthalpy\"",
                            color = palette.headerSubtitleColor,
                            fontSize = 14.sp,
                        )
                    }
                }

                if (matchedNotes.isNotEmpty()) {
                    item {
                        Text(
                            text = "Notes",
                            color = palette.headerTitleColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    items(matchedNotes, key = { it.id }) { note ->
                        FrostedCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 20.dp,
                            onClick = { onOpenNote(note.id) },
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "${note.subject} • ${note.chapter}",
                                    color = palette.textSecondary,
                                    fontSize = 12.sp,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = note.title,
                                    color = palette.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }

                if (matchedQuestions.isNotEmpty()) {
                    item {
                        Text(
                            text = "PYQs (${matchedQuestions.size})",
                            color = palette.headerTitleColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    items(matchedQuestions, key = { it.id }) { q ->
                        FrostedCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 20.dp,
                            onClick = { onOpenChapterPyqs(q.subject, q.chapter) },
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "NEET ${q.year} • ${q.subject} • ${q.chapter}",
                                    color = palette.textSecondary,
                                    fontSize = 12.sp,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = q.question,
                                    color = palette.textPrimary,
                                    fontSize = 14.sp,
                                    maxLines = 2,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
