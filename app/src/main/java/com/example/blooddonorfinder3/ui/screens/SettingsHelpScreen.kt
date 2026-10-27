package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun SettingsHelpScreen(
    userName: String,
    userPhone: String,
    userBloodGroup: String,
    onLogoutClick: () -> Unit,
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
                screenNumberPrefix = "32",
                title = "Settings & help",
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            // User Profile Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(BloodRedLight)
                    ) {
                        Text(
                            text = if (userName.length >= 2) userName.split(" ").map { it.first() }.joinToString("") else "MN",
                            fontWeight = FontWeight.Bold,
                            color = BloodRedPrimary,
                            fontSize = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = userPhone,
                            fontSize = 13.sp,
                            color = NeutralMedium
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BloodRedPrimary
                    ) {
                        Text(
                            text = userBloodGroup,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Settings List Options
            SettingsMenuItem(
                icon = Icons.Outlined.Person,
                title = "Edit profile",
                subtitle = "Personal & blood group details",
                onClick = {}
            )

            SettingsMenuItem(
                icon = Icons.Outlined.Notifications,
                title = "Notifications & alerts",
                subtitle = "Radius, quiet hours and permissions",
                onClick = {}
            )

            SettingsMenuItem(
                icon = Icons.Outlined.Security,
                title = "Privacy & permissions",
                subtitle = "Location and data controls",
                onClick = {}
            )

            SettingsMenuItem(
                icon = Icons.AutoMirrored.Outlined.HelpOutline,
                title = "Help & support",
                subtitle = "FAQs and contact support",
                onClick = {}
            )

            SettingsMenuItem(
                icon = Icons.Outlined.Warning,
                title = "Safety & clinical guidance",
                subtitle = "Before you donate or request",
                onClick = {}
            )

            SettingsMenuItem(
                icon = Icons.Outlined.Description,
                title = "Terms & privacy policy",
                subtitle = "How your information is used",
                onClick = {}
            )

            Spacer(modifier = Modifier.height(24.dp))

            SecondaryOutlinedButton(
                text = "Log out",
                icon = Icons.AutoMirrored.Outlined.Logout,
                onClick = onLogoutClick,
                textColor = BloodRedPrimary
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Local Blood Donor Finder · Version 1.0.0\nFor emergencies, call 112.",
                fontSize = 12.sp,
                color = NeutralMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun SettingsMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = BloodRedPrimary,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = NeutralMedium
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForwardIos,
                contentDescription = null,
                tint = NeutralLight,
                modifier = Modifier.size(16.dp)
            )
        }

        HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
    }
}
