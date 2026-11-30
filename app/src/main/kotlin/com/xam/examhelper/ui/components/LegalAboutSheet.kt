package com.xam.examhelper.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xam.examhelper.ui.theme.LocalXamPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalAboutSheet(onDismiss: () -> Unit) {
    val palette = LocalXamPalette.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "About Etsy • v1.0",
                color = palette.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Free, offline-first PYQ & Mock Test companion for NEET-UG, JEE Main, JEE Advanced, and MHT-CET.",
                color = palette.textSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp,
            )

            Text(
                text = "Privacy Policy",
                color = palette.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "• 100% Local Storage: Your name, target exam, solved questions, bookmarks, personal notes, and mock test history are stored strictly on your device.\n" +
                    "• Zero Tracking & Zero Ads: Etsy does not collect analytics, device identifiers, location, or personal information, and does not share any data with third parties.\n" +
                    "• User-Controlled Backups: Exporting or restoring a backup (.json) only writes to or reads from the file you explicitly select.",
                color = palette.textSecondary,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )

            Text(
                text = "Terms & Disclaimer",
                color = palette.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "• Educational Purpose Only: Previous Year Questions (PYQs) and solutions are provided strictly for exam preparation and self-practice.\n" +
                    "• No Official Affiliation: Etsy is an independent study tool and is not affiliated with, endorsed by, or connected to the National Testing Agency (NTA), IITs, or State Common Entrance Test Cell (Maharashtra).\n" +
                    "• Accuracy: While every effort is made to keep questions, answer keys, and solutions accurate, users should verify critical syllabus updates from official exam portals.",
                color = palette.textSecondary,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )

            Spacer(Modifier.height(6.dp))
            BlackPillButton(
                text = "Close",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}
