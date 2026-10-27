package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun EligibilityCheckerScreen(
    onReviewClick: () -> Unit,
    onEditAnswersClick: () -> Unit,
    onBackClick: () -> Unit,
    onNavigateBottom: (String) -> Unit
) {
    Scaffold(
        bottomBar = {
            AppBottomNavigationBar(
                currentRoute = "donor_dashboard",
                onNavigate = onNavigateBottom
            )
        },
        containerColor = SurfaceBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            AppScreenHeader(
                screenNumberPrefix = "28",
                title = "Eligibility checker",
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Chip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BloodRedLight
            ) {
                Text(
                    text = "QUICK SELF-CHECK",
                    color = BloodRedPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Let's check the basics.",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "These answers help you prepare. They do not confirm medical eligibility.",
                fontSize = 15.sp,
                color = NeutralMedium,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Checklist Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    EligibilityCheckRow(title = "Age", answer = "28 years")
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    EligibilityCheckRow(title = "Weight", answer = "72 kg")
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    EligibilityCheckRow(title = "Last donation", answer = "15 Jun 2026 · 122 days ago")
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    EligibilityCheckRow(title = "Feeling well today?", answer = "Yes · no fever or illness")
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    EligibilityCheckRow(title = "Recent treatment or medication?", answer = "None reported")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Green Confirmation Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = GreenSuccessLight,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = GreenSuccess,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "No obvious self-reported concerns. A clinician must still review your health history, donation interval, haemoglobin and other criteria.",
                        fontSize = 13.sp,
                        color = GreenSuccess,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "If pregnant, recently unwell, taking medicines or unsure about any answer, contact the blood bank before travelling.",
                fontSize = 12.sp,
                color = NeutralMedium,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = "Review with the blood bank",
                onClick = onReviewClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryOutlinedButton(
                text = "Edit my answers",
                onClick = onEditAnswersClick,
                textColor = BloodRedPrimary
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun EligibilityCheckRow(title: String, answer: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Outlined.CheckCircle,
            contentDescription = null,
            tint = GreenSuccess,
            modifier = Modifier
                .size(20.dp)
                .padding(top = 2.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = title,
                fontSize = 12.sp,
                color = NeutralMedium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = answer,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
            )
        }
    }
}
