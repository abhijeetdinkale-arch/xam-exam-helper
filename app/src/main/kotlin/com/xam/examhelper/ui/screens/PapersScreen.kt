package com.xam.examhelper.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.text.input.KeyboardType
import com.xam.examhelper.ui.components.QuestionDiagramImage
import com.xam.examhelper.ui.components.isNumericalAnswerMatch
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
import com.xam.examhelper.data.ExamPaper
import com.xam.examhelper.data.ExamType
import com.xam.examhelper.data.MockAttempt
import com.xam.examhelper.data.PaperCategory
import com.xam.examhelper.data.Question
import com.xam.examhelper.ui.components.BlackPillButton
import com.xam.examhelper.ui.components.ExamMathText
import com.xam.examhelper.ui.components.FrostedCard
import com.xam.examhelper.ui.components.formatExamMath
import com.xam.examhelper.ui.theme.CorrectGreen
import com.xam.examhelper.ui.theme.CorrectGreenBg
import com.xam.examhelper.ui.theme.LocalXamPalette
import com.xam.examhelper.ui.theme.ReviewPurple
import com.xam.examhelper.ui.theme.ReviewPurpleBg
import com.xam.examhelper.ui.theme.WrongRed
import com.xam.examhelper.ui.theme.WrongRedBg
import kotlinx.coroutines.delay

private data class OfficialPaperItem(
    val exam: String,
    val title: String,
    val kind: String,
    val url: String,
)

private val officialPaperCatalog: List<OfficialPaperItem> = listOf(
    OfficialPaperItem("JEE Main", "JEE Main · 2 April 2026 · Shift 1", "NTA Paper PDF", "https://cdnbbsr.s3waas.gov.in/s3f8e59f4b2fe7c5705bf878bbd494ccdf/uploads/2026/04/202604092096865379.pdf"),
    OfficialPaperItem("JEE Main", "JEE Main · 2 April 2026 · Shift 2", "NTA Paper PDF", "https://cdnbbsr.s3waas.gov.in/s3f8e59f4b2fe7c5705bf878bbd494ccdf/uploads/2026/04/20260409481957146.pdf"),
    OfficialPaperItem("JEE Main", "JEE Main · 4 April 2026 · Shift 1", "NTA Paper PDF", "https://cdnbbsr.s3waas.gov.in/s3f8e59f4b2fe7c5705bf878bbd494ccdf/uploads/2026/04/202604091916616339.pdf"),
    OfficialPaperItem("JEE Main", "JEE Main · 4 April 2026 · Shift 2", "NTA Paper PDF", "https://cdnbbsr.s3waas.gov.in/s3f8e59f4b2fe7c5705bf878bbd494ccdf/uploads/2026/04/20260409432593766.pdf"),
    OfficialPaperItem("JEE Main", "JEE Main · 5 April 2026 · Shift 1", "NTA Paper PDF", "https://cdnbbsr.s3waas.gov.in/s3f8e59f4b2fe7c5705bf878bbd494ccdf/uploads/2026/04/20260409828731207.pdf"),
    OfficialPaperItem("JEE Main", "JEE Main · 5 April 2026 · Shift 2", "NTA Paper PDF", "https://cdnbbsr.s3waas.gov.in/s3f8e59f4b2fe7c5705bf878bbd494ccdf/uploads/2026/04/20260409829414602.pdf"),
    OfficialPaperItem("JEE Main", "JEE Main · 6 April 2026 · Shift 1", "NTA Paper PDF", "https://cdnbbsr.s3waas.gov.in/s3f8e59f4b2fe7c5705bf878bbd494ccdf/uploads/2026/04/202604092007095665.pdf"),
    OfficialPaperItem("JEE Main", "JEE Main · 6 April 2026 · Shift 2", "NTA Paper PDF", "https://cdnbbsr.s3waas.gov.in/s3f8e59f4b2fe7c5705bf878bbd494ccdf/uploads/2026/04/20260409725707538.pdf"),
    OfficialPaperItem("JEE Main", "JEE Main · 8 April 2026 · Shift 2", "NTA Paper PDF", "https://cdnbbsr.s3waas.gov.in/s3f8e59f4b2fe7c5705bf878bbd494ccdf/uploads/2026/04/20260409932754345.pdf"),
    OfficialPaperItem("JEE Main", "JEE Main 2025 Full Question Papers Archive", "NTA Archive", "https://jeemain.nta.nic.in/question-papers-2025/"),
    OfficialPaperItem("JEE Main", "JEE Main Official Documents & Notices", "NTA Docs", "https://jeemain.nta.nic.in/document/"),
    OfficialPaperItem("NEET-UG", "NEET 2020 · English · E1", "NTA Booklet PDF", "https://cdnbbsr.s3waas.gov.in/s37bc1ec1d9c3426357e69acd5bf320061/uploads/2022/02/2022021555.pdf"),
    OfficialPaperItem("NEET-UG", "NEET 2020 · English and Hindi · H4", "NTA Booklet PDF", "https://cdnbbsr.s3waas.gov.in/s37bc1ec1d9c3426357e69acd5bf320061/uploads/2022/02/2022021569.pdf"),
    OfficialPaperItem("NEET-UG", "NEET 2020 Official Final Answer Key", "NTA Key PDF", "https://nta.ac.in/Download/Notice/Notice_20201016104324.pdf"),
    OfficialPaperItem("NEET-UG", "NEET 2025 Official Final Answer Key", "NTA Key", "https://neet.nta.nic.in/document/final-answer-keys-for-neetug-2025/"),
    OfficialPaperItem("JEE Adv", "JEE Advanced Official Question Papers Archive", "IIT Archive", "https://jeeadv.ac.in/archive.html"),
)

private fun openOfficialUrl(context: Context, url: String, onError: (String) -> Unit) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        onError("No browser or PDF viewer app installed to open this official link.")
    } catch (_: Exception) {
        onError("Unable to open official link right now.")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PapersScreen(
    papers: List<ExamPaper>,
    mockHistory: List<MockAttempt> = emptyList(),
    onStartCustomTest: () -> Unit = {},
    onOpenPastAttempt: (MockAttempt) -> Unit = {},
    onStartPaper: (String) -> Unit,
) {
    val palette = LocalXamPalette.current
    val isDark = palette.isDarkAtmospheric
    val screenBg = if (isDark) Color.Transparent else Color(0xFFF7F5F0)
    val cardBg = if (isDark) palette.cardSurface else Color(0xFFFCFBF9)
    val borderSubtle = if (isDark) palette.cardBorder else Color(0x1F1C1917)
    val brandPurple = if (isDark) Color(0xFFA78BFA) else Color(0xFF6D28D9)
    val context = LocalContext.current
    var showOfficialSheet by remember { mutableStateOf(false) }
    var officialExamFilter by remember { mutableStateOf("All") }
    var browserError by remember { mutableStateOf<String?>(null) }

    val categoryFilters = listOf("All", "Full Exam", "Imported Set", "Original")
    var selectedCategory by remember { mutableStateOf("All") }
    val yearFilters = listOf("All", "2026", "2025", "2024", "2020–23", "<2020")
    var selectedYearFilter by remember { mutableStateOf("All") }

    val filteredPapers = remember(papers, selectedCategory, selectedYearFilter) {
        papers.filter { p ->
            val catOk = when (selectedCategory) {
                "Full Exam" -> p.category == PaperCategory.FULL_EXAM
                "Imported Set" -> p.category == PaperCategory.IMPORTED_PRACTICE_SET
                "Original" -> p.category == PaperCategory.ORIGINAL_PRACTICE
                else -> true
            }
            val yrOk = when (selectedYearFilter) {
                "2026" -> p.year == 2026
                "2025" -> p.year == 2025
                "2024" -> p.year == 2024
                "2020–23" -> p.year in 2020..2023
                "<2020" -> p.year < 2020
                else -> true
            }
            catOk && yrOk
        }
    }

    val paperRows = remember(filteredPapers) { filteredPapers.chunked(2) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "Tests",
                    color = palette.textPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Custom tests & ${papers.size} Previous Papers • Real Question Counts",
                    color = palette.textSecondary,
                    fontSize = 13.sp,
                )
            }
        }

        // Create Your Own Test (Editorial Purple Card)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF1E1248),
                onClick = onStartCustomTest,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ORIGINAL PRACTICE",
                            color = Color(0xFFC4B5FD),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "Create Your Own Test",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "Pick subject, chapters, question count & timed CBT mode",
                            color = Color(0xFFD1D5DB),
                            fontSize = 12.sp,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0x26FFFFFF)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Create Custom Test",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // Official Exam Archives + Compact "Official papers" button
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = cardBg,
                border = BorderStroke(1.dp, borderSubtle),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "OFFICIAL PAPERS & KEYS",
                                color = palette.textSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                            )
                            Text(
                                text = "NTA PDFs (JEE 2026/25, NEET 2025/20, JEE Adv)",
                                color = palette.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        Surface(
                            onClick = {
                                browserError = null
                                showOfficialSheet = true
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = brandPurple,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Description,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "Official papers",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            "JEE Main Docs" to "https://jeemain.nta.nic.in/document/",
                            "NEET 2025 Key" to "https://neet.nta.nic.in/document/final-answer-keys-for-neetug-2025/",
                            "JEE Adv Archive" to "https://jeeadv.ac.in/archive.html",
                        ).forEach { (label, url) ->
                            Surface(
                                onClick = { openOfficialUrl(context, url) { browserError = it } },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = brandPurple.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, brandPurple.copy(alpha = 0.22f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = label,
                                        color = brandPurple,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = "Open $label",
                                        tint = brandPurple,
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                            }
                        }
                    }
                    if (browserError != null) {
                        Text(
                            text = browserError!!,
                            color = WrongRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }

        // Recent Mock History Strip
        if (mockHistory.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Recent Test History",
                        color = palette.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(mockHistory.take(8), key = { it.id }) { attempt ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = cardBg,
                                border = BorderStroke(1.dp, borderSubtle),
                                onClick = { onOpenPastAttempt(attempt) },
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                    Text(
                                        text = attempt.paperTitle,
                                        color = palette.textPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "${attempt.score}/${attempt.maxScore} • ${attempt.accuracyPercent}% acc",
                                        color = brandPurple,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Category + Year Filter Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    categoryFilters.forEach { cat ->
                        val selected = cat == selectedCategory
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (selected) brandPurple else cardBg)
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 13.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = cat,
                                color = if (selected) Color.White else palette.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    yearFilters.forEach { yr ->
                        val selected = yr == selectedYearFilter
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (selected) palette.ctaContainer else cardBg)
                                .clickable { selectedYearFilter = yr }
                                .padding(horizontal = 13.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = yr,
                                color = if (selected) palette.ctaContent else palette.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }

        items(paperRows) { rowPapers ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                rowPapers.forEach { paper ->
                    val catColor = when (paper.category) {
                        PaperCategory.FULL_EXAM -> CorrectGreen
                        PaperCategory.IMPORTED_PRACTICE_SET -> Color(0xFFB45309)
                        PaperCategory.ORIGINAL_PRACTICE -> brandPurple
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        color = cardBg,
                        border = BorderStroke(1.dp, borderSubtle),
                        onClick = { onStartPaper(paper.id) },
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(catColor.copy(alpha = 0.12f))
                                        .padding(horizontal = 7.dp, vertical = 3.dp),
                                ) {
                                    Text(
                                        text = paper.category.label,
                                        color = catColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(brandPurple),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Start ${paper.title}",
                                        tint = Color.White,
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = paper.title,
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${paper.questionCount} Qs • ${paper.durationMinutes}m",
                                color = palette.textSecondary,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
                if (rowPapers.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }

    if (showOfficialSheet) {
        val officialFilters = listOf("All", "JEE Main", "NEET-UG", "JEE Adv")
        val filteredOfficial = remember(officialExamFilter) {
            if (officialExamFilter == "All") officialPaperCatalog
            else officialPaperCatalog.filter { it.exam == officialExamFilter }
        }

        ModalBottomSheet(
            onDismissRequest = { showOfficialSheet = false },
            containerColor = cardBg,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Official NTA & IIT Papers",
                    color = palette.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    officialFilters.forEach { ef ->
                        val active = officialExamFilter == ef
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) brandPurple else palette.cardSecondarySurface)
                                .clickable { officialExamFilter = ef }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = ef,
                                color = if (active) Color.White else palette.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
                if (browserError != null) {
                    Text(
                        text = browserError!!,
                        color = WrongRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(filteredOfficial, key = { it.url }) { item ->
                        Surface(
                            onClick = { openOfficialUrl(context, item.url) { browserError = it } },
                            shape = RoundedCornerShape(12.dp),
                            color = palette.cardSecondarySurface,
                            border = BorderStroke(1.dp, borderSubtle),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        color = palette.textPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = "${item.exam} · ${item.kind}",
                                        color = palette.textSecondary,
                                        fontSize = 11.sp,
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = "Open ${item.title}",
                                    tint = brandPurple,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExamPaperTestScreen(
    paper: ExamPaper,
    questions: List<Question>,
    selectedExam: ExamType = ExamType.NEET,
    initialAttempt: MockAttempt? = null,
    onRecordAttempt: (MockAttempt) -> Unit = {},
    onRetryWrongAndSkipped: (String, List<Question>) -> Unit = { _, _ -> },
    onExit: () -> Unit,
) {
    val palette = LocalXamPalette.current
    val accentBlue = Color(0xFF2563EB)
    var currentIndex by remember { mutableIntStateOf(0) }
    val answers = remember(initialAttempt?.id) {
        mutableStateMapOf<String, Int>().apply {
            initialAttempt?.answers?.let { putAll(it) }
        }
    }
    val numericalAnswers = remember(initialAttempt?.id) {
        mutableStateMapOf<String, String>().apply {
            initialAttempt?.numericalAnswers?.let { putAll(it) }
        }
    }
    val markedForReview = remember { mutableStateMapOf<String, Boolean>() }
    var showPalette by remember { mutableStateOf(false) }
    var isSubmitted by remember(initialAttempt?.id) { mutableStateOf(initialAttempt != null) }
    var attemptRecorded by remember(initialAttempt?.id) { mutableStateOf(initialAttempt != null) }
    var secondsLeft by remember(paper.id) { mutableIntStateOf(paper.durationMinutes * 60) }
    val stripState = rememberLazyListState()

    LaunchedEffect(currentIndex) {
        if (questions.isNotEmpty()) {
            stripState.animateScrollToItem(currentIndex.coerceIn(0, questions.lastIndex))
        }
    }

    LaunchedEffect(isSubmitted) {
        if (isSubmitted && !attemptRecorded && questions.isNotEmpty()) {
            attemptRecorded = true
            var c = 0
            var w = 0
            questions.forEach { q ->
                if (q.isNumerical) {
                    val na = numericalAnswers[q.id]
                    if (!na.isNullOrBlank()) {
                        if (isNumericalAnswerMatch(na, q.numericalAnswer)) c++ else w++
                    }
                } else {
                    val a = answers[q.id]
                    if (a != null) {
                        if (q.isCorrectOption(a)) c++ else w++
                    }
                }
            }
            val sk = questions.size - c - w
            val sc = (c * selectedExam.correctMarks) - (w * selectedExam.wrongPenalty)
            val acc = if (c + w > 0) (c * 100) / (c + w) else 0
            val spent = ((paper.durationMinutes * 60) - secondsLeft).coerceAtLeast(0)
            onRecordAttempt(
                MockAttempt(
                    id = "${paper.id}_${System.currentTimeMillis()}",
                    paperId = paper.id,
                    paperTitle = paper.title,
                    timestampMs = System.currentTimeMillis(),
                    score = sc,
                    maxScore = questions.size * selectedExam.correctMarks,
                    correct = c,
                    wrong = w,
                    skipped = sk,
                    accuracyPercent = acc,
                    timeSpentSeconds = spent,
                    answers = answers.toMap(),
                    numericalAnswers = numericalAnswers.toMap(),
                )
            )
        }
        while (!isSubmitted && secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
        if (secondsLeft == 0) {
            isSubmitted = true
        }
    }

    val hrs = secondsLeft / 3600
    val mins = (secondsLeft % 3600) / 60
    val secs = secondsLeft % 60
    val timerText = "%02d:%02d:%02d".format(hrs, mins, secs)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.backgroundBrush)
            .safeDrawingPadding(),
    ) {
        if (questions.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Loading paper...", color = palette.headerTitleColor)
                Spacer(Modifier.height(12.dp))
                BlackPillButton(text = "Back", onClick = onExit)
            }
            return@Box
        }

        if (isSubmitted) {
            var correct = 0
            var wrong = 0
            val subjects = remember(questions) { listOf("Overall") + questions.map { it.subject }.distinct() }
            var selectedReportSubject by remember { mutableStateOf("Overall") }
            val filteredReportQuestions = remember(questions, selectedReportSubject) {
                if (selectedReportSubject == "Overall") questions
                else questions.filter { it.subject.equals(selectedReportSubject, ignoreCase = true) }
            }
            var subCorrect = 0
            var subWrong = 0
            filteredReportQuestions.forEach { q ->
                if (q.isNumerical) {
                    val numAns = numericalAnswers[q.id]
                    if (!numAns.isNullOrBlank()) {
                        if (isNumericalAnswerMatch(numAns, q.numericalAnswer)) subCorrect++ else subWrong++
                    }
                } else {
                    val ans = answers[q.id]
                    if (ans != null) {
                        if (q.isCorrectOption(ans)) subCorrect++ else subWrong++
                    }
                }
            }
            val subUnattempted = filteredReportQuestions.size - subCorrect - subWrong
            val subScore = (subCorrect * selectedExam.correctMarks) - (subWrong * selectedExam.wrongPenalty)
            val subMaxScore = filteredReportQuestions.size * selectedExam.correctMarks
            val subAccuracy = if (subCorrect + subWrong > 0) (subCorrect * 100) / (subCorrect + subWrong) else 0

    LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Report Card",
                            color = palette.headerTitleColor,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BlackPillButton(
                                text = "Reattempt",
                                onClick = {
                                    answers.clear()
                                    markedForReview.clear()
                                    currentIndex = 0
                                    secondsLeft = paper.durationMinutes * 60
                                    attemptRecorded = false
                                    isSubmitted = false
                                },
                            )
                            BlackPillButton(text = "Done", onClick = onExit)
                        }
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
                            val selected = subj == selectedReportSubject
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (selected) palette.ctaContainer else palette.cardSurface)
                                    .clickable { selectedReportSubject = subj }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = subj,
                                    color = if (selected) palette.ctaContent else palette.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }

                item {
                    FrostedCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 28.dp) {
                        Column(modifier = Modifier.padding(22.dp)) {
                            Text(
                                text = "${paper.title} • $selectedReportSubject",
                                color = palette.textSecondary,
                                fontSize = 13.sp,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "$subScore / $subMaxScore",
                                color = palette.textPrimary,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Accuracy: $subAccuracy% • Attempted: ${subCorrect + subWrong}/${filteredReportQuestions.size}",
                                color = palette.textSecondary,
                                fontSize = 14.sp,
                            )
                            Spacer(Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Correct: $subCorrect", color = CorrectGreen, fontWeight = FontWeight.SemiBold)
                                Text("Wrong: $subWrong", color = WrongRed, fontWeight = FontWeight.SemiBold)
                                Text("Skipped: $subUnattempted", color = palette.textSecondary)
                            }
                            val retryPool = remember(filteredReportQuestions, answers.toMap(), numericalAnswers.toMap()) {
                                filteredReportQuestions.filter { q ->
                                    if (q.isNumerical) {
                                        val na = numericalAnswers[q.id]
                                        na.isNullOrBlank() || !isNumericalAnswerMatch(na, q.numericalAnswer)
                                    } else {
                                        val a = answers[q.id]
                                        a == null || !q.isCorrectOption(a)
                                    }
                                }
                            }
                            if (retryPool.isNotEmpty()) {
                                Spacer(Modifier.height(14.dp))
                                BlackPillButton(
                                    text = "Retry Wrong & Skipped (${retryPool.size})",
                                    onClick = {
                                        onRetryWrongAndSkipped("${paper.title} • Missed", retryPool)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            BlackPillButton(
                                text = "Reattempt Full Paper",
                                onClick = {
                                    answers.clear()
                                    numericalAnswers.clear()
                                    markedForReview.clear()
                                    currentIndex = 0
                                    secondsLeft = paper.durationMinutes * 60
                                    attemptRecorded = false
                                    isSubmitted = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                items(filteredReportQuestions, key = { it.id }) { q ->
                    val chosen = answers[q.id]
                    val typedNum = numericalAnswers[q.id]
                    val isSkipped = if (q.isNumerical) typedNum.isNullOrBlank() else chosen == null
                    val isRight = if (q.isNumerical) {
                        !typedNum.isNullOrBlank() && isNumericalAnswerMatch(typedNum, q.numericalAnswer)
                    } else {
                        chosen != null && q.isCorrectOption(chosen)
                    }
                    val statusText = when {
                        isSkipped -> "Skipped"
                        isRight -> "Correct (+${selectedExam.correctMarks})"
                        selectedExam.wrongPenalty == 0 -> "Wrong (0)"
                        else -> "Wrong (-${selectedExam.wrongPenalty})"
                    }
                    val statusColor = when {
                        isSkipped -> palette.textSecondary
                        isRight -> CorrectGreen
                        else -> WrongRed
                    }
                    var expanded by remember(q.id) { mutableStateOf(false) }
                    FrostedCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp,
                        onClick = { expanded = !expanded },
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Q${q.questionNumber} • ${q.subject}",
                                    color = palette.textSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    text = statusText,
                                    color = statusColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            ExamMathText(
                                text = q.question,
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                maxLines = if (expanded) Int.MAX_VALUE else 3,
                            )
                            Spacer(Modifier.height(6.dp))
                            val ansText = if (q.isNumerical) {
                                "Answer: ${q.numericalAnswer.orEmpty()}"
                            } else {
                                val pIdx = q.primaryCorrectIndex()
                                val optText = q.options.getOrElse(pIdx) { "" }
                                if (q.acceptedIndices.size > 1) {
                                    "Accepted: ${q.acceptedIndices.joinToString(" or ") { i -> "(${i + 1})" }} $optText"
                                } else {
                                    "Answer: (${pIdx + 1}) $optText"
                                }
                            }
                            ExamMathText(
                                text = ansText,
                                color = CorrectGreen,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            if (expanded && q.solution.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = if (q.isKeyOnlySolution()) "ANSWER KEY" else "EXPLANATION",
                                    color = palette.textSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                )
                                Spacer(Modifier.height(3.dp))
                                ExamMathText(
                                    text = q.solution,
                                    color = palette.textSecondary,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                )
                            } else {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Tap to view solution",
                                    color = accentBlue,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }
            return@Box
        }

        val q = questions[currentIndex.coerceIn(0, questions.lastIndex)]
        val chosen = answers[q.id]
        val isMarked = markedForReview[q.id] == true
        val testSubjects = remember(questions) { questions.map { it.subject }.distinct() }

    LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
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
                            .clickable(onClick = onExit),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Exit",
                            tint = palette.headerTitleColor,
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.headerChipBg)
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = palette.headerTitleColor,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = timerText,
                            color = palette.headerTitleColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(palette.headerChipBg)
                                .clickable { showPalette = !showPalette },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GridView,
                                contentDescription = "Palette",
                                tint = palette.headerTitleColor,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.ctaContainer)
                                .clickable { isSubmitted = true }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = "Submit",
                                color = palette.ctaContent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            // NTA Subject Section Tabs
            if (testSubjects.size > 1) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        testSubjects.forEach { subj ->
                            val isCurrent = q.subject.equals(subj, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isCurrent) palette.ctaContainer else palette.headerChipBg)
                                    .clickable {
                                        val firstIdx = questions.indexOfFirst { it.subject.equals(subj, ignoreCase = true) }
                                        if (firstIdx >= 0) currentIndex = firstIdx
                                    }
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                            ) {
                                Text(
                                    text = subj,
                                    color = if (isCurrent) palette.ctaContent else palette.headerTitleColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            // Horizontal Question Status Strip (MARKS / NTA style)
            item {
                LazyRow(
                    state = stripState,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(questions) { idx, itemQ ->
                        val active = idx == currentIndex
                        val answered = itemQ.id in answers
                        val marked = markedForReview[itemQ.id] == true
                        val bg = when {
                            active -> palette.ctaContainer
                            marked -> ReviewPurpleBg
                            answered -> CorrectGreenBg
                            else -> palette.cardSecondarySurface
                        }
                        val fg = when {
                            active -> palette.ctaContent
                            marked -> ReviewPurple
                            answered -> CorrectGreen
                            else -> palette.textPrimary
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg)
                                .clickable { currentIndex = idx },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${idx + 1}",
                                color = fg,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            if (showPalette) {
                item {
                    FrostedCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Question Palette (${answers.size}/${questions.size} answered)",
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                questions.forEachIndexed { idx, itemQ ->
                                    val answered = answers.containsKey(itemQ.id)
                                    val marked = markedForReview[itemQ.id] == true
                                    val bg = when {
                                        marked -> ReviewPurpleBg
                                        answered -> CorrectGreenBg
                                        else -> palette.cardSecondarySurface
                                    }
                                    val fg = when {
                                        marked -> ReviewPurple
                                        answered -> CorrectGreen
                                        else -> palette.textPrimary
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(bg)
                                            .clickable {
                                                currentIndex = idx
                                                showPalette = false
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "${idx + 1}",
                                            color = fg,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                FrostedCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Q${currentIndex + 1} of ${questions.size} • ${q.subject}",
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isMarked) ReviewPurpleBg else palette.cardSecondarySurface)
                                    .clickable { markedForReview[q.id] = !isMarked }
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Flag,
                                    contentDescription = "Mark for review",
                                    tint = if (isMarked) ReviewPurple else palette.textSecondary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isMarked) "Marked" else "Review",
                                    color = if (isMarked) ReviewPurple else palette.textSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        ExamMathText(
                            text = q.question,
                            color = palette.textPrimary,
                            fontSize = 16.sp,
                            lineHeight = 23.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        if (!q.questionImage.isNullOrBlank()) {
                            Spacer(Modifier.height(12.dp))
                            QuestionDiagramImage(imageFileName = q.questionImage)
                        }
                    }
                }
            }

            if (q.isNumerical) {
                item {
                    FrostedCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Numerical Value Answer",
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = numericalAnswers[q.id] ?: "",
                                onValueChange = { numericalAnswers[q.id] = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Enter integer or decimal...") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = palette.cardSurface,
                                    unfocusedContainerColor = palette.cardSurface,
                                ),
                            )
                        }
                    }
                }
            } else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    q.options.forEachIndexed { idx, opt ->
                        val selected = chosen == idx
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    if (selected) answers.remove(q.id) else answers[q.id] = idx
                                },
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) Color(0xFFE6EEF8) else palette.cardSurface,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) palette.ctaContainer else palette.cardBorder,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) palette.ctaContainer else palette.cardSecondarySurface),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        color = if (selected) Color.White else palette.textPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                ExamMathText(
                                    text = opt,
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

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = palette.cardSurface,
                            border = BorderStroke(1.dp, palette.cardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable { answers.remove(q.id) },
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 11.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Clear Response",
                                    color = palette.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = palette.cardSurface,
                            border = BorderStroke(1.dp, accentBlue.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable {
                                    markedForReview[q.id] = true
                                    if (currentIndex < questions.lastIndex) currentIndex++
                                },
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 11.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Mark Review & Next",
                                    color = accentBlue,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        if (currentIndex > 0) {
                            BlackPillButton(text = "Previous", onClick = { currentIndex-- })
                        } else {
                            Spacer(Modifier.width(1.dp))
                        }
                        if (currentIndex < questions.lastIndex) {
                            BlackPillButton(text = "Save & Next", onClick = { currentIndex++ })
                        }
                    }
                }
            }
        }
    }
}
