package com.example.blooddonorfinder3.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.R
import com.example.blooddonorfinder3.model.Donor
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun AppLogoImage(
    size: Dp,
    cornerRadius: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.app_logo),
        contentDescription = "Blood Donor Finder Logo",
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
    )
}

@Composable
fun AppScreenHeader(
    screenNumberPrefix: String = "",
    title: String,
    showLogo: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null,
    horizontalPadding: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = horizontalPadding, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = NeutralDark
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            } else if (showLogo) {
                AppLogoImage(size = 28.dp, cornerRadius = 7.dp)
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                if (title.isNotEmpty()) {
                    Text(
                        text = title,
                        fontSize = if (trailingContent != null) 18.sp else 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (trailingContent != null) {
                trailingContent()
            }
        }
    }
}

@Composable
fun AppBottomNavigationBar(
    currentRoute: String,
    userRole: String = "Recipient",
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        val isDonor = userRole.equals("Donor", ignoreCase = true)
        val items = if (isDonor) {
            listOf(
                Triple("home", "Home", Icons.Outlined.Home),
                Triple("donor_dashboard", "Dashboard", Icons.Outlined.Dashboard),
                Triple("active_requests", "Requests", Icons.AutoMirrored.Outlined.Assignment),
                Triple("donor_alert_settings", "Alerts", Icons.Outlined.CellTower),
                Triple("settings", "Profile", Icons.Outlined.Person)
            )
        } else {
            listOf(
                Triple("home", "Home", Icons.Outlined.Home),
                Triple("recipient_dashboard", "Dashboard", Icons.Outlined.Dashboard),
                Triple("quick_search", "Find Donors", Icons.Outlined.Search),
                Triple("active_requests", "Requests", Icons.AutoMirrored.Outlined.Assignment),
                Triple("settings", "Profile", Icons.Outlined.Person)
            )
        }

        items.forEach { (route, label, icon) ->
            val isSelected = currentRoute == route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(route) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) BloodRedPrimary else NeutralMedium
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) BloodRedPrimary else NeutralMedium,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = BloodRedLight
                )
            )
        }
    }
}

@Composable
fun BloodGroupGrid(
    selectedGroup: String,
    onGroupSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val groups = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            groups.take(4).forEach { group ->
                BloodGroupButton(
                    group = group,
                    isSelected = selectedGroup == group,
                    onClick = { onGroupSelected(group) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            groups.drop(4).forEach { group ->
                BloodGroupButton(
                    group = group,
                    isSelected = selectedGroup == group,
                    onClick = { onGroupSelected(group) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun BloodGroupButton(
    group: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) BloodRedPrimary else SurfaceVariant,
        modifier = modifier.height(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = group,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = if (isSelected) Color.White else NeutralDark
            )
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = BloodRedPrimary,
            contentColor = Color.White
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SecondaryOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    textColor: Color = BloodRedPrimary
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = textColor
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}

@Composable
fun InfoBanner(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = SurfaceVariant,
    textColor: Color = NeutralMedium
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier
                    .size(20.dp)
                    .padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = text,
                fontSize = 13.sp,
                color = textColor,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun CircularScoreView(
    score: Int,
    maxScore: Int = 100,
    size: Dp = 90.dp,
    strokeWidth: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val arcSize = Size(size.toPx() - strokePx, size.toPx() - strokePx)
            val topLeft = Offset(strokePx / 2, strokePx / 2)

            // Background track
            drawArc(
                color = Color(0xFFE5E5EA),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx)
            )

            // Progress arc
            val sweep = (score.toFloat() / maxScore) * 360f
            drawArc(
                color = BloodRedPrimary,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = score.toString(),
                fontSize = (size.value * 0.32).sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
            )
            Text(
                text = "of $maxScore",
                fontSize = (size.value * 0.14).sp,
                color = NeutralMedium
            )
        }
    }
}

@Composable
fun DonorCard(
    donor: Donor,
    onViewProfile: () -> Unit,
    onViewMap: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val distText = if (donor.hasDistance) {
        "${com.example.blooddonorfinder3.location.LocationHelper.formatDistance(donor.distanceKm)} away · ${donor.location}"
    } else {
        "Location not verified · ${donor.location}"
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        tonalElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onViewProfile() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Avatar circle
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(BloodRedLight)
                ) {
                    Text(
                        text = donor.initials,
                        fontWeight = FontWeight.Bold,
                        color = BloodRedPrimary,
                        fontSize = 18.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (donor.age > 0) "${donor.name}, ${donor.age} yrs" else donor.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = NeutralDark
                    )
                    Text(
                        text = distText,
                        fontSize = 13.sp,
                        color = NeutralMedium
                    )
                }

                // Blood group badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BloodRedPrimary,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = donor.bloodGroup,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${donor.matchType} · ${if (donor.isAvailable) "Available" else "Unavailable"}",
                    fontSize = 13.sp,
                    color = if (donor.isExactMatch) GreenSuccess else Color(0xFF2563EB),
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Match Score: ${donor.score}/100",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = BloodRedPrimary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Last donation · ${donor.lastDonation}",
                    fontSize = 12.sp,
                    color = NeutralMedium
                )
                Text(
                    text = "View profile →",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = BloodRedPrimary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val contactAllowed = donor.canContact && donor.phone.isNotBlank()
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (contactAllowed) {
                    OutlinedButton(
                        onClick = {
                            com.example.blooddonorfinder3.utils.DonorContactUtils.openDialer(context, donor.phone)
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Call", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BloodRedPrimary, maxLines = 1, softWrap = false)
                    }

                    OutlinedButton(
                        onClick = {
                            com.example.blooddonorfinder3.utils.DonorContactUtils.openWhatsApp(context, donor.phone)
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("WhatsApp", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GreenSuccess, maxLines = 1, softWrap = false)
                    }
                } else {
                    Text(
                        text = "Contact hidden by donor",
                        fontSize = 12.sp,
                        color = NeutralMedium
                    )
                }

                if (onViewMap != null) {
                    Button(
                        onClick = onViewMap,
                        colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Map", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

@Composable
fun MapPlaceholder(
    modifier: Modifier = Modifier,
    locationName: String = "Current Location",
    showRadiusCircle: Boolean = true
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFE8ECEF),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height

                // Draw map streets
                val streetColor = Color.White
                drawRect(color = Color(0xFFDCE2E6))

                // Green area patches (parks)
                drawRoundRect(
                    color = Color(0xFFD5E8D4),
                    topLeft = Offset(width * 0.6f, height * 0.1f),
                    size = Size(width * 0.35f, height * 0.35f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f)
                )

                // Grid roads
                val stroke = 18f
                drawLine(streetColor, Offset(0f, height * 0.3f), Offset(width, height * 0.25f), strokeWidth = stroke)
                drawLine(streetColor, Offset(0f, height * 0.65f), Offset(width, height * 0.55f), strokeWidth = stroke)
                drawLine(streetColor, Offset(width * 0.3f, 0f), Offset(width * 0.2f, height), strokeWidth = stroke)
                drawLine(streetColor, Offset(width * 0.75f, 0f), Offset(width * 0.7f, height), strokeWidth = stroke)

                // Geofence radius circle if requested
                if (showRadiusCircle) {
                    val center = Offset(width * 0.5f, height * 0.5f)
                    val radius = height * 0.38f
                    drawCircle(
                        color = BloodRedPrimary.copy(alpha = 0.15f),
                        center = center,
                        radius = radius
                    )
                    drawCircle(
                        color = BloodRedPrimary,
                        center = center,
                        radius = radius,
                        style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f))
                    )
                }
            }

            // Map Pins Overlay
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                // Central Location Marker
                Surface(
                    shape = CircleShape,
                    color = BloodRedPrimary,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.MyLocation,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Map Attribution tag
            Surface(
                shape = RoundedCornerShape(topStart = 8.dp),
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = "© OpenStreetMap contributors",
                    fontSize = 10.sp,
                    color = NeutralMedium,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}
