package com.xam.examhelper.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xam.examhelper.data.ExamType
import com.xam.examhelper.ui.components.FrostedCard
import com.xam.examhelper.ui.theme.LocalXamPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onCompleteProfile: (
        exam: ExamType,
        name: String,
        currentClass: String,
        targetYear: Int,
        state: String,
        targetScore: String,
        dailyGoal: Int,
    ) -> Unit,
) {
    val palette = LocalXamPalette.current
    val accentBlue = Color(0xFF2563EB)
    var step by remember { mutableIntStateOf(1) }

    var name by remember { mutableStateOf("") }
    var selectedExam by remember { mutableStateOf(ExamType.NEET) }
    var selectedClass by remember { mutableStateOf("12th") }

    var selectedYear by remember { mutableIntStateOf(2027) }
    var selectedState by remember { mutableStateOf("Maharashtra") }
    var selectedGoal by remember { mutableIntStateOf(30) }

    val scoreOptions = remember(selectedExam) {
        when (selectedExam) {
            ExamType.NEET -> listOf("600+ / 720", "650+ / 720", "690+ / 720")
            ExamType.JEE_MAIN -> listOf("95%ile+", "98%ile+", "99.5%ile+")
            ExamType.JEE_ADVANCED -> listOf("180+ / 360", "230+ / 360", "280+ / 360")
            ExamType.MHT_CET -> listOf("140+ / 200", "165+ / 200", "185+ / 200")
        }
    }
    var selectedTargetScore by remember(selectedExam) { mutableStateOf(scoreOptions[1]) }

    val classOptions = listOf("11th", "12th", "Dropper")
    val yearOptions = listOf(2026, 2027, 2028)
    val stateOptions = listOf("Maharashtra", "Delhi", "Karnataka", "UP", "Rajasthan", "Other")
    val goalOptions = listOf(15, 30, 50, 75)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.backgroundBrush)
            .safeDrawingPadding()
            .imePadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Top bar with JEE PREP style step indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (step == 2) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.headerChipBg)
                            .clickable { step = 1 }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = palette.headerTitleColor,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Back",
                            color = palette.headerTitleColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(palette.headerChipBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = palette.headerTitleColor,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                    )
                    Box(
                        modifier = Modifier
                            .width(if (step == 2) 28.dp else 14.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(if (step == 2) Color.White else Color(0x66FFFFFF)),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "$step / 2",
                        color = palette.headerTitleColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Column {
                Text(
                    text = if (step == 1) "Set Up Your Profile" else "Set Your Target",
                    color = palette.headerTitleColor,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (step == 1) {
                        "Get a relevant PYQ & mock test experience. Zero OTP or login needed."
                    } else {
                        "Tell us your target score, state, and daily pace for ${selectedExam.displayName}."
                    },
                    color = palette.headerSubtitleColor,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            }

            if (step == 1) {
                FrostedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Your Name",
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                placeholder = {
                                    Text(
                                        "e.g. Aarav (optional)",
                                        color = palette.textSecondary.copy(alpha = 0.7f),
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = palette.textPrimary,
                                    unfocusedTextColor = palette.textPrimary,
                                    focusedBorderColor = accentBlue,
                                    unfocusedBorderColor = palette.cardBorder,
                                    focusedContainerColor = palette.cardSurface.copy(alpha = 0.5f),
                                    unfocusedContainerColor = palette.cardSurface.copy(alpha = 0.35f),
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "What are you preparing for?",
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            ExamType.entries.forEach { exam ->
                                val isSelected = exam == selectedExam
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) accentBlue.copy(alpha = 0.14f) else palette.cardSurface.copy(alpha = 0.45f),
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) accentBlue else palette.cardBorder,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectedExam = exam },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = exam.displayName,
                                                color = palette.textPrimary,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                            Text(
                                                text = exam.subtitle,
                                                color = palette.textSecondary,
                                                fontSize = 11.sp,
                                            )
                                        }
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = accentBlue,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Your current class",
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                classOptions.forEach { cls ->
                                    val selected = cls == selectedClass
                                    Surface(
                                        shape = CircleShape,
                                        color = if (selected) palette.ctaContainer else palette.cardSurface.copy(alpha = 0.5f),
                                        border = BorderStroke(1.dp, if (selected) Color.Transparent else palette.cardBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(CircleShape)
                                            .clickable { selectedClass = cls },
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = cls,
                                                color = if (selected) palette.ctaContent else palette.textPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                FrostedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Target exam year",
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                yearOptions.forEach { yr ->
                                    val selected = yr == selectedYear
                                    Surface(
                                        shape = CircleShape,
                                        color = if (selected) palette.ctaContainer else palette.cardSurface.copy(alpha = 0.5f),
                                        border = BorderStroke(1.dp, if (selected) Color.Transparent else palette.cardBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(CircleShape)
                                            .clickable { selectedYear = yr },
                                    ) {
                                        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = yr.toString(),
                                                color = if (selected) palette.ctaContent else palette.textPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Your state",
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                stateOptions.forEach { st ->
                                    val selected = st == selectedState
                                    Surface(
                                        shape = CircleShape,
                                        color = if (selected) accentBlue else palette.cardSurface.copy(alpha = 0.5f),
                                        border = BorderStroke(1.dp, if (selected) Color.Transparent else palette.cardBorder),
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable { selectedState = st },
                                    ) {
                                        Text(
                                            text = st,
                                            color = if (selected) Color.White else palette.textPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        )
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Target score in ${selectedExam.displayName}",
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                scoreOptions.forEach { sc ->
                                    val selected = sc == selectedTargetScore
                                    Surface(
                                        shape = CircleShape,
                                        color = if (selected) palette.ctaContainer else palette.cardSurface.copy(alpha = 0.5f),
                                        border = BorderStroke(1.dp, if (selected) Color.Transparent else palette.cardBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(CircleShape)
                                            .clickable { selectedTargetScore = sc },
                                    ) {
                                        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = sc,
                                                color = if (selected) palette.ctaContent else palette.textPrimary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Daily PYQ goal",
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                goalOptions.forEach { g ->
                                    val selected = g == selectedGoal
                                    Surface(
                                        shape = CircleShape,
                                        color = if (selected) accentBlue else palette.cardSurface.copy(alpha = 0.5f),
                                        border = BorderStroke(1.dp, if (selected) Color.Transparent else palette.cardBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(CircleShape)
                                            .clickable { selectedGoal = g },
                                    ) {
                                        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "$g Qs",
                                                color = if (selected) Color.White else palette.textPrimary,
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
            }

            Surface(
                shape = CircleShape,
                color = palette.ctaContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .clickable {
                        if (step == 1) {
                            step = 2
                        } else {
                            onCompleteProfile(
                                selectedExam,
                                name,
                                selectedClass,
                                selectedYear,
                                selectedState,
                                selectedTargetScore,
                                selectedGoal,
                            )
                        }
                    },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (step == 1) "Continue" else "Start Practicing",
                        color = palette.ctaContent,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = palette.ctaContent,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Text(
                text = "100% Free • Offline PYQs • Year-wise Mock Tests • Detailed Solutions",
                color = palette.textSecondary,
                fontSize = 12.sp,
            )
        }
    }
}
