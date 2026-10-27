package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.ui.components.AppScreenHeader
import com.example.blooddonorfinder3.ui.components.InfoBanner
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun CompatibilityChartScreen(
    onBackClick: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = SurfaceBackground) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            AppScreenHeader(
                screenNumberPrefix = "15",
                title = "Blood compatibility",
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Who can donate to whom?",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Red-blood-cell donation compatibility",
                fontSize = 15.sp,
                color = NeutralMedium
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Compatibility Table Container
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // Header Row
                    Surface(
                        color = BloodRedPrimary,
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Donor",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 14.sp,
                                modifier = Modifier.width(70.dp)
                            )
                            Text(
                                text = "Can donate red blood cells to",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    val tableData = listOf(
                        "O-" to "All 8 groups",
                        "O+" to "O+, A+, B+, AB+",
                        "A-" to "A-, A+, AB-, AB+",
                        "A+" to "A+, AB+",
                        "B-" to "B-, B+, AB-, AB+",
                        "B+" to "B+, AB+", // Highlighted target
                        "AB-" to "AB-, AB+",
                        "AB+" to "AB+"
                    )

                    tableData.forEachIndexed { index, (donorGroup, recipientGroups) ->
                        val isHighlighted = donorGroup == "B+"
                        Surface(
                            color = if (isHighlighted) BloodRedLight else if (index % 2 == 1) SurfaceVariant else SurfaceCard,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = donorGroup,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (isHighlighted) BloodRedPrimary else NeutralDark,
                                    modifier = Modifier.width(70.dp)
                                )
                                Text(
                                    text = recipientGroups,
                                    fontSize = 14.sp,
                                    color = if (isHighlighted) BloodRedDark else NeutralDark,
                                    fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        if (index < tableData.lastIndex) {
                            HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Highlight Box for Meera's request
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = BloodRedLight,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "For Meera's B+ request",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = BloodRedDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Can receive from B+, B-, O+ and O-.",
                        fontSize = 14.sp,
                        color = BloodRedDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Red-blood-cell guidance only. Hospital crossmatch and clinical eligibility checks are required.",
                fontSize = 12.sp,
                color = NeutralMedium,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            InfoBanner(
                text = "Plasma and platelets follow different rules. Rare antibodies and other factors may affect compatibility."
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
