package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun QuickSearchScreen(
    initialGroup: String,
    initialRadius: Float,
    initialIncludeCompatible: Boolean,
    onFindDonorsClick: (String, Float, Boolean) -> Unit,
    onBackClick: () -> Unit,
    onNavigateBottom: (String) -> Unit
) {
    var selectedGroup by remember { mutableStateOf(initialGroup) }
    var radiusValue by remember { mutableFloatStateOf(initialRadius) }
    var includeCompatible by remember { mutableStateOf(initialIncludeCompatible) }

    Scaffold(
        bottomBar = {
            AppBottomNavigationBar(
                currentRoute = "quick_search",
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
                screenNumberPrefix = "10",
                title = "Quick search",
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Find your local donor.",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Choose a blood group and search area.",
                fontSize = 15.sp,
                color = NeutralMedium
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Recipient blood group",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            BloodGroupGrid(
                selectedGroup = selectedGroup,
                onGroupSelected = { selectedGroup = it }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Search area",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = "Indiranagar, Bengaluru",
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                trailingIcon = { Text("⌄", fontSize = 18.sp, color = NeutralMedium) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Search radius",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )
                Text(
                    text = "${radiusValue.toInt()} km",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = BloodRedPrimary
                )
            }

            Slider(
                value = radiusValue,
                onValueChange = { radiusValue = it },
                valueRange = 1f..10f,
                colors = SliderDefaults.colors(
                    thumbColor = BloodRedPrimary,
                    activeTrackColor = BloodRedPrimary,
                    inactiveTrackColor = BorderLight
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "1 km", fontSize = 12.sp, color = NeutralMedium)
                Text(text = "10 km", fontSize = 12.sp, color = NeutralMedium)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Switch: Include compatible groups
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Include compatible groups",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "B+, B-, O+ and O- for B+ recipients",
                        fontSize = 12.sp,
                        color = NeutralMedium
                    )
                }

                Switch(
                    checked = includeCompatible,
                    onCheckedChange = { includeCompatible = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = androidx.compose.ui.graphics.Color.White,
                        checkedTrackColor = BloodRedPrimary
                    )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            InfoBanner(
                text = "Compatibility is for red blood cells. A hospital must confirm crossmatch and donor eligibility."
            )

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryButton(
                text = "Find donors",
                icon = Icons.Outlined.Search,
                onClick = { onFindDonorsClick(selectedGroup, radiusValue, includeCompatible) }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
