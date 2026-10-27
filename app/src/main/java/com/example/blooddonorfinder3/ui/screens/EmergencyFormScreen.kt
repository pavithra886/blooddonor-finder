package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun EmergencyFormScreen(
    onFindCompatibleClick: () -> Unit,
    onBackClick: () -> Unit,
    onNavigateBottom: (String) -> Unit
) {
    var selectedGroup by remember { mutableStateOf("B+") }
    var units by remember { mutableStateOf("2 units") }
    var neededBy by remember { mutableStateOf("Today, 2 PM") }
    var hospital by remember { mutableStateOf("Manipal Hospital, HAL Road") }
    var contact by remember { mutableStateOf("+91 98765 43210") }
    var urgencyIndex by remember { mutableIntStateOf(1) } // 0: Routine, 1: Urgent, 2: Critical

    Scaffold(
        bottomBar = {
            AppBottomNavigationBar(
                currentRoute = "active_requests",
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
                screenNumberPrefix = "12",
                title = "Emergency request",
                onBackClick = onBackClick
            )

            Text(
                text = "Request for Meera Nair · #BL1042",
                fontSize = 14.sp,
                color = NeutralMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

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

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = units,
                    onValueChange = { units = it },
                    label = { Text("Units required") },
                    trailingIcon = { Text("⌄", fontSize = 16.sp, color = NeutralMedium) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = neededBy,
                    onValueChange = { neededBy = it },
                    label = { Text("Needed by") },
                    trailingIcon = { Icon(Icons.Outlined.Schedule, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = hospital,
                onValueChange = { hospital = it },
                label = { Text("Hospital") },
                trailingIcon = { Icon(Icons.Outlined.LocalHospital, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = contact,
                onValueChange = { contact = it },
                label = { Text("Contact number") },
                trailingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Urgency",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Segmented Urgency Control
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    val levels = listOf("Routine", "Urgent", "Critical")
                    levels.forEachIndexed { index, label ->
                        val isSelected = urgencyIndex == index
                        Surface(
                            onClick = { urgencyIndex = index },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) Color.White else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) BloodRedPrimary else NeutralMedium
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            InfoBanner(
                text = "Confirm the blood group and units with your hospital. This app does not replace emergency care; call 112 if needed."
            )

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryButton(
                text = "Find compatible donors",
                icon = Icons.Outlined.AutoAwesome,
                onClick = onFindCompatibleClick
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
