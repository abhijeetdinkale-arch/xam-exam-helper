package com.xam.examhelper.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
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
import com.xam.examhelper.ui.theme.LocalXamPalette

data class PeriodicElement(
    val number: Int,
    val symbol: String,
    val name: String,
    val mass: String,
    val config: String,
    val en: String,
    val categoryColor: Color,
)

private val keyElements = listOf(
    PeriodicElement(1, "H", "Hydrogen", "1.008", "1s¹", "2.20", Color(0xFF2563EB)),
    PeriodicElement(2, "He", "Helium", "4.003", "1s²", "—", Color(0xFF7C3AED)),
    PeriodicElement(3, "Li", "Lithium", "6.94", "[He] 2s¹", "0.98", Color(0xFFDC2626)),
    PeriodicElement(4, "Be", "Beryllium", "9.012", "[He] 2s²", "1.57", Color(0xFFD97706)),
    PeriodicElement(5, "B", "Boron", "10.81", "[He] 2s² 2p¹", "2.04", Color(0xFF059669)),
    PeriodicElement(6, "C", "Carbon", "12.011", "[He] 2s² 2p²", "2.55", Color(0xFF2563EB)),
    PeriodicElement(7, "N", "Nitrogen", "14.007", "[He] 2s² 2p³", "3.04", Color(0xFF2563EB)),
    PeriodicElement(8, "O", "Oxygen", "15.999", "[He] 2s² 2p⁴", "3.44", Color(0xFF2563EB)),
    PeriodicElement(9, "F", "Fluorine", "18.998", "[He] 2s² 2p⁵", "3.98", Color(0xFF0891B2)),
    PeriodicElement(10, "Ne", "Neon", "20.180", "[He] 2s² 2p⁶", "—", Color(0xFF7C3AED)),
    PeriodicElement(11, "Na", "Sodium", "22.990", "[Ne] 3s¹", "0.93", Color(0xFFDC2626)),
    PeriodicElement(12, "Mg", "Magnesium", "24.305", "[Ne] 3s²", "1.31", Color(0xFFD97706)),
    PeriodicElement(13, "Al", "Aluminium", "26.982", "[Ne] 3s² 3p¹", "1.61", Color(0xFF475569)),
    PeriodicElement(14, "Si", "Silicon", "28.085", "[Ne] 3s² 3p²", "1.90", Color(0xFF059669)),
    PeriodicElement(15, "P", "Phosphorus", "30.974", "[Ne] 3s² 3p³", "2.19", Color(0xFF2563EB)),
    PeriodicElement(16, "S", "Sulfur", "32.06", "[Ne] 3s² 3p⁴", "2.58", Color(0xFF2563EB)),
    PeriodicElement(17, "Cl", "Chlorine", "35.45", "[Ne] 3s² 3p⁵", "3.16", Color(0xFF0891B2)),
    PeriodicElement(18, "Ar", "Argon", "39.948", "[Ne] 3s² 3p⁶", "—", Color(0xFF7C3AED)),
    PeriodicElement(19, "K", "Potassium", "39.098", "[Ar] 4s¹", "0.82", Color(0xFFDC2626)),
    PeriodicElement(20, "Ca", "Calcium", "40.078", "[Ar] 4s²", "1.00", Color(0xFFD97706)),
    PeriodicElement(24, "Cr", "Chromium", "51.996", "[Ar] 3d⁵ 4s¹", "1.66", Color(0xFF4F46E5)),
    PeriodicElement(25, "Mn", "Manganese", "54.938", "[Ar] 3d⁵ 4s²", "1.55", Color(0xFF4F46E5)),
    PeriodicElement(26, "Fe", "Iron", "55.845", "[Ar] 3d⁶ 4s²", "1.83", Color(0xFF4F46E5)),
    PeriodicElement(29, "Cu", "Copper", "63.546", "[Ar] 3d¹⁰ 4s¹", "1.90", Color(0xFF4F46E5)),
    PeriodicElement(30, "Zn", "Zinc", "65.38", "[Ar] 3d¹⁰ 4s²", "1.65", Color(0xFF4F46E5)),
    PeriodicElement(35, "Br", "Bromine", "79.904", "[Ar] 3d¹⁰ 4s² 4p⁵", "2.96", Color(0xFF0891B2)),
    PeriodicElement(47, "Ag", "Silver", "107.87", "[Kr] 4d¹⁰ 5s¹", "1.93", Color(0xFF4F46E5)),
    PeriodicElement(53, "I", "Iodine", "126.90", "[Kr] 4d¹⁰ 5s² 5p⁵", "2.66", Color(0xFF0891B2)),
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PeriodicTableSheet(onDismiss: () -> Unit) {
    val palette = LocalXamPalette.current
    var selected by remember { mutableStateOf(keyElements[5]) } // Carbon default

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Periodic Table Quick-Peek",
                color = palette.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
            )

            // Selected Element Detail Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(selected.categoryColor.copy(alpha = 0.1f))
                    .padding(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "${selected.number} • ${selected.name} (${selected.symbol})",
                            color = selected.categoryColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Config: ${selected.config}",
                            color = palette.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Mass: ${selected.mass} u",
                            color = palette.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "EN: ${selected.en}",
                            color = palette.textSecondary,
                            fontSize = 11.sp,
                        )
                    }
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                keyElements.forEach { el ->
                    val isSel = el.number == selected.number
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSel) el.categoryColor else el.categoryColor.copy(alpha = 0.1f)
                            )
                            .clickable { selected = el }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${el.number}",
                                color = if (isSel) Color.White else el.categoryColor,
                                fontSize = 9.sp,
                            )
                            Text(
                                text = el.symbol,
                                color = if (isSel) Color.White else palette.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}
