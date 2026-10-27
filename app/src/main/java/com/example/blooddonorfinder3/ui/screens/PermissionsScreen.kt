package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.ui.components.AppScreenHeader
import com.example.blooddonorfinder3.ui.components.PrimaryButton
import com.example.blooddonorfinder3.ui.components.SecondaryOutlinedButton
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun PermissionCard(
    icon: ImageVector,
    title: String,
    description: String,
    actionText: String,
    onActionClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceCard,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = BloodRedPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = NeutralMedium,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                TextButton(
                    onClick = onActionClick,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text(
                        text = actionText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = BloodRedPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun PermissionsScreen(
    onContinue: () -> Unit,
    onNotNow: () -> Unit,
    onBackClick: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = SurfaceBackground) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                AppScreenHeader(
                    screenNumberPrefix = "08",
                    title = "Stay connected",
                    onBackClick = onBackClick
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Nearby help starts here.",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Choose what you share. You're always in control.",
                    fontSize = 15.sp,
                    color = NeutralMedium
                )

                Spacer(modifier = Modifier.height(20.dp))

                PermissionCard(
                    icon = Icons.Outlined.LocationOn,
                    title = "Location",
                    description = "Find donors and hospitals near your current area.",
                    actionText = "Allow while using the app",
                    onActionClick = {}
                )

                PermissionCard(
                    icon = Icons.Outlined.GpsFixed,
                    title = "Background location",
                    description = "Optional for donor geofence alerts when the app is closed. Enable after location access.",
                    actionText = "Set up in Android settings",
                    onActionClick = {}
                )

                PermissionCard(
                    icon = Icons.Outlined.Notifications,
                    title = "Notifications",
                    description = "Receive donor replies and urgent nearby requests.",
                    actionText = "Enable notifications",
                    onActionClick = {}
                )

                Spacer(modifier = Modifier.height(24.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                PrimaryButton(
                    text = "Continue with permissions",
                    onClick = onContinue
                )

                Spacer(modifier = Modifier.height(12.dp))

                SecondaryOutlinedButton(
                    text = "Not now",
                    onClick = onNotNow,
                    textColor = BloodRedPrimary
                )
            }
        }
    }
}
