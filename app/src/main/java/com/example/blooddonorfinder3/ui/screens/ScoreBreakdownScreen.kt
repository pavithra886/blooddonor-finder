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
import com.example.blooddonorfinder3.model.Donor
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun ScoreBreakdownScreen(
    donor: Donor,
    onGotItClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = SurfaceBackground) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                AppScreenHeader(
                    screenNumberPrefix = "14",
                    title = "Score breakdown",
                    onBackClick = onBackClick
                )

                Text(
                    text = "#BL1042 · Suggested donors",
                    fontSize = 13.sp,
                    color = NeutralMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Bottom Sheet style card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceCard,
                    tonalElevation = 2.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CircularScoreView(
                                score = donor.score,
                                maxScore = 100,
                                size = 76.dp
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = "Why ${donor.name.split(" ").first()} matches",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeutralDark
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${donor.bloodGroup} donor · ${donor.distanceKm} km · available",
                                    fontSize = 13.sp,
                                    color = NeutralMedium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Score Item 1: Blood Group
                        ScoreProgressItem(
                            title = "Blood group",
                            scoreText = "50 / 50",
                            subtitle = "${donor.bloodGroup} is compatible with this ${donor.bloodGroup} RBC request.",
                            progress = 1.0f
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Score Item 2: Distance
                        ScoreProgressItem(
                            title = "Distance",
                            scoreText = "38 / 40",
                            subtitle = "${donor.distanceKm} km away · within the highest proximity band.",
                            progress = 38f / 40f
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Score Item 3: Rest Period
                        ScoreProgressItem(
                            title = "Rest period",
                            scoreText = "10 / 10",
                            subtitle = "${donor.daysRested} days since last donation · self-reported.",
                            progress = 1.0f
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Weighted Total Tag
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Weighted total",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeutralDark
                            )

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BloodRedPrimary
                            ) {
                                Text(
                                    text = "50 + 38 + 10 = ${donor.score}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Weights total 100: group 50, distance 40, rest 10. Ranking is illustrative, not an eligibility guarantee. Hospital crossmatch and medical screening are required.",
                            fontSize = 12.sp,
                            color = NeutralMedium,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(vertical = 24.dp)) {
                PrimaryButton(
                    text = "Got it",
                    onClick = onGotItClick
                )
            }
        }
    }
}

@Composable
fun ScoreProgressItem(
    title: String,
    scoreText: String,
    subtitle: String,
    progress: Float
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
            )
            Text(
                text = scoreText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = BloodRedPrimary
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = BloodRedPrimary,
            trackColor = BorderLight,
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = subtitle,
            fontSize = 12.sp,
            color = NeutralMedium
        )
    }
}
