package com.example.blooddonorfinder3.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.blooddonorfinder3.ui.components.AppScreenHeader
import com.example.blooddonorfinder3.ui.components.PrimaryButton
import com.example.blooddonorfinder3.ui.components.SecondaryOutlinedButton
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun PermissionCard(
    icon: ImageVector,
    title: String,
    description: String,
    isGranted: Boolean,
    actionText: String,
    onActionClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isGranted) GreenSuccessLight else SurfaceVariant,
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
                        imageVector = if (isGranted) Icons.Outlined.CheckCircle else icon,
                        contentDescription = null,
                        tint = if (isGranted) GreenSuccess else BloodRedPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )
                    if (isGranted) {
                        Text(
                            text = "Enabled",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = GreenSuccess
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = NeutralMedium,
                    lineHeight = 18.sp
                )
                if (!isGranted) {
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
}

@Composable
fun PermissionsScreen(
    onContinue: () -> Unit,
    onNotNow: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }

    var hasForegroundLocation by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    var hasBackgroundLocation by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }

    var showBackgroundRationaleDialog by remember { mutableStateOf(false) }

    // Launchers
    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
    }

    val foregroundLocationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { map ->
        hasForegroundLocation = map[Manifest.permission.ACCESS_FINE_LOCATION] == true || map[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    if (showBackgroundRationaleDialog) {
        AlertDialog(
            onDismissRequest = { showBackgroundRationaleDialog = false },
            title = { Text("Background Location for Geofences") },
            text = {
                Text("To alert you when an emergency blood request occurs near your live location even when the app is closed, select 'Allow all the time' in Android App Settings.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showBackgroundRationaleDialog = false
                    try {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    } catch (_: Exception) {}
                }) {
                    Text("Open Settings", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBackgroundRationaleDialog = false }) {
                    Text("Cancel", color = NeutralMedium)
                }
            }
        )
    }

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
                    title = "Foreground Location",
                    description = "Find donors and hospitals near your current area.",
                    isGranted = hasForegroundLocation,
                    actionText = "Allow location access",
                    onActionClick = {
                        foregroundLocationLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                )

                PermissionCard(
                    icon = Icons.Outlined.GpsFixed,
                    title = "Background Location",
                    description = "Enables emergency geofence alerts when closed. Tap to select 'Allow all the time' in App Settings.",
                    isGranted = hasBackgroundLocation,
                    actionText = "Open App Settings",
                    onActionClick = {
                        if (!hasForegroundLocation) {
                            foregroundLocationLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        } else {
                            showBackgroundRationaleDialog = true
                        }
                    }
                )

                PermissionCard(
                    icon = Icons.Outlined.Notifications,
                    title = "Notifications",
                    description = "Receive donor replies and urgent nearby requests instantly.",
                    isGranted = hasNotificationPermission,
                    actionText = "Enable notifications",
                    onActionClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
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
