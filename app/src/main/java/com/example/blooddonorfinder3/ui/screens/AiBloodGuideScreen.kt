package com.example.blooddonorfinder3.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.model.AiChatMessage
import com.example.blooddonorfinder3.model.AiConversationSession
import com.example.blooddonorfinder3.model.AiSender
import com.example.blooddonorfinder3.ui.theme.*
import com.example.blooddonorfinder3.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiBloodGuideScreen(
    viewModel: AppViewModel,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = remember(context) {
        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    }
    val messages by viewModel.aiMessages.collectAsState()
    val isTyping by viewModel.isAiTyping.collectAsState()
    val isHistoryLoading by viewModel.isAiHistoryLoading.collectAsState()
    val aiError by viewModel.aiError.collectAsState()
    val sessions by viewModel.aiSessions.collectAsState()
    val currentConvId by viewModel.aiConversationId.collectAsState()

    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    var showHistorySheet by remember { mutableStateOf(false) }
    var sessionToDelete by remember { mutableStateOf<AiConversationSession?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }

    // 10 Recommended Blood System & Donation Questions (WHO & NBTC Aligned)
    val suggestedQuestions = listOf(
        "What are the 8 blood groups?",
        "What is the difference between positive and negative blood groups?",
        "Who can donate O+ blood?",
        "What is the Rh factor?",
        "How does blood donation work?",
        "What are the benefits of blood donation?",
        "Who is eligible to donate blood?",
        "What should I eat before donating blood?",
        "How often can I donate blood?",
        "What happens after donating blood?"
    )

    // Load saved conversations on entry
    LaunchedEffect(Unit) {
        viewModel.loadAiConversations()
    }

    // Auto-scroll to latest message on update
    LaunchedEffect(messages.size, isTyping, aiError) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            Surface(
                color = SurfaceCard,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = NeutralDark
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = BloodRedPrimary,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.WaterDrop,
                                    contentDescription = "AI",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = "AI Blood Guide",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeutralDark
                            )
                            Text(
                                text = "WHO & NBTC Verified",
                                fontSize = 11.sp,
                                color = NeutralMedium
                            )
                        }
                    }

                    // Top Action Icons: Clear, History & New Chat
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Clear Conversation Button
                        if (messages.size > 1 || currentConvId != null) {
                            IconButton(
                                onClick = { showClearConfirm = true },
                                enabled = !isTyping
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteSweep,
                                    contentDescription = "Clear Conversation",
                                    tint = NeutralMedium,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }

                        // History Button
                        IconButton(onClick = {
                            viewModel.loadAiConversations()
                            showHistorySheet = true
                        }) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = "Chat History",
                                tint = NeutralDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // New Chat Button
                        IconButton(
                            onClick = {
                                viewModel.startNewAiChat()
                                Toast.makeText(context, "Started new chat", Toast.LENGTH_SHORT).show()
                            },
                            enabled = !isTyping
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AddComment,
                                contentDescription = "New Chat",
                                tint = BloodRedPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        },
        containerColor = SurfaceBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Medical Safety Notice Banner
            Surface(
                color = Color(0xFFFFF1F2),
                border = BorderStroke(1.dp, Color(0xFFFECDD3)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.MedicalServices,
                        contentDescription = null,
                        tint = BloodRedPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Educational Guide Only: AI cannot diagnose diseases, determine personal donor eligibility, or replace doctors. In acute trauma, dial 112 / 108.",
                        fontSize = 11.sp,
                        color = BloodRedDark,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Quick Suggested Questions Carousel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Example Questions (Optional):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralMedium
                    )
                    Text(
                        text = "Type any question below",
                        fontSize = 11.sp,
                        color = BloodRedPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestedQuestions.forEach { question ->
                        Surface(
                            onClick = {
                                viewModel.sendAiQuestion(question)
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceCard,
                            border = BorderStroke(1.dp, BloodRedLight),
                            shadowElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "💡",
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = question,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = NeutralDark
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = BorderLight, thickness = 0.5.dp)

            // Chat Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    val canRegenerate = !currentConvId.isNullOrBlank() &&
                        !isTyping &&
                        msg == messages.findLast { it.sender == AiSender.ASSISTANT }
                    AiChatBubbleItem(
                        message = msg,
                        isLastAssistantMessage = canRegenerate,
                        onFollowupClick = { followup ->
                            if (!isTyping) viewModel.sendAiQuestion(followup)
                        },
                        onCopyClick = { textToCopy ->
                            clipboard.setPrimaryClip(ClipData.newPlainText("AI Blood Guide", textToCopy))
                            Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                        },
                        onRegenerateClick = {
                            if (!isTyping) viewModel.regenerateLastAiResponse()
                        }
                    )
                }

                if (isTyping) {
                    item {
                        AiTypingIndicator()
                    }
                }

                if (!aiError.isNullOrBlank() && !isTyping) {
                    item {
                        AiErrorRetryCard(
                            errorMessage = aiError!!,
                            onRetryClick = { viewModel.retryLastAiAction() },
                            onDismissClick = { viewModel.clearAiError() }
                        )
                    }
                }
            }

            // Bottom Input Bar
            Surface(
                color = SurfaceCard,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = "Ask any question about blood system or donation...",
                                fontSize = 13.sp,
                                color = NeutralLight
                            )
                        },
                        trailingIcon = {
                            if (inputText.isNotEmpty()) {
                                IconButton(onClick = { inputText = "" }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Clear",
                                        tint = NeutralMedium,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            imeAction = androidx.compose.ui.text.input.ImeAction.Send
                        ),
                        keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                            onSend = {
                                val toSend = inputText.trim()
                                if (toSend.isNotEmpty() && !isTyping) {
                                    inputText = ""
                                    viewModel.sendAiQuestion(toSend)
                                }
                            }
                        ),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BloodRedPrimary,
                            unfocusedBorderColor = BorderLight,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color(0xFFFAFAFA)
                        ),
                        singleLine = false,
                        maxLines = 3,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )

                    FloatingActionButton(
                        onClick = {
                            val toSend = inputText.trim()
                            if (toSend.isNotEmpty() && !isTyping) {
                                inputText = ""
                                viewModel.sendAiQuestion(toSend)
                            }
                        },
                        shape = CircleShape,
                        containerColor = if (inputText.isNotBlank() && !isTyping) BloodRedPrimary else Color(0xFFCBD5E1),
                        contentColor = Color.White,
                        modifier = Modifier.size(46.dp),
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    // Chat History Bottom Sheet
    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            containerColor = SurfaceCard,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Chat History",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )

                    TextButton(onClick = {
                        viewModel.startNewAiChat()
                        showHistorySheet = false
                    }) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = BloodRedPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "New Chat",
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isHistoryLoading && sessions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = BloodRedPrimary,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 2.5.dp
                        )
                    }
                } else if (sessions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No previous conversations yet.\nAsk a question to start your first chat!",
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            color = NeutralMedium
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(sessions, key = { it.id }) { session ->
                            val isCurrent = session.id == currentConvId
                            Surface(
                                onClick = {
                                    viewModel.loadAiSession(session)
                                    showHistorySheet = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isCurrent) BloodRedLight else Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, if (isCurrent) BloodRedPrimary else BorderLight),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = session.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = NeutralDark,
                                            maxLines = 1
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = session.lastMessage,
                                            fontSize = 12.sp,
                                            color = NeutralMedium,
                                            maxLines = 1
                                        )
                                    }

                                    IconButton(onClick = { sessionToDelete = session }) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "Delete",
                                            tint = NeutralMedium,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Delete Conversation Confirmation Dialog
    sessionToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { sessionToDelete = null },
            title = {
                Text(
                    text = "Delete Conversation?",
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to permanently delete \"${target.title}\"? This action cannot be undone.",
                    color = NeutralMedium,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAiSession(target.id)
                        sessionToDelete = null
                    }
                ) {
                    Text("Delete", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { sessionToDelete = null }) {
                    Text("Cancel", color = NeutralMedium)
                }
            },
            containerColor = SurfaceCard
        )
    }

    // Clear Conversation Confirmation Dialog
    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = {
                Text(
                    text = "Clear Messages?",
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )
            },
            text = {
                Text(
                    text = "Clear all messages in the current conversation? The conversation session will be preserved.",
                    color = NeutralMedium,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearCurrentAiConversation()
                        showClearConfirm = false
                    }
                ) {
                    Text("Clear", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", color = NeutralMedium)
                }
            },
            containerColor = SurfaceCard
        )
    }
}

@Composable
private fun AiErrorRetryCard(
    errorMessage: String,
    onRetryClick: () -> Unit,
    onDismissClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFFEF2F2),
        border = BorderStroke(1.dp, Color(0xFFFECACA)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 40.dp, top = 4.dp, bottom = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.ErrorOutline,
                    contentDescription = "Error",
                    tint = BloodRedPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = errorMessage,
                    fontSize = 12.sp,
                    color = BloodRedDark,
                    lineHeight = 16.sp,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismissClick) {
                    Text("Dismiss", fontSize = 12.sp, color = NeutralMedium)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Button(
                    onClick = onRetryClick,
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Retry", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiChatBubbleItem(
    message: AiChatMessage,
    isLastAssistantMessage: Boolean,
    onFollowupClick: (String) -> Unit,
    onCopyClick: (String) -> Unit,
    onRegenerateClick: () -> Unit
) {
    val context = LocalContext.current
    val isUser = message.sender == AiSender.USER
    val timeFormat = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    val formattedTime = remember(message.timestamp) { timeFormat.format(Date(message.timestamp)) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Surface(
                shape = CircleShape,
                color = BloodRedPrimary,
                modifier = Modifier
                    .size(32.dp)
                    .padding(top = 2.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.WaterDrop,
                        contentDescription = "AI",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isUser) 16.dp else 4.dp,
                    bottomEnd = if (isUser) 4.dp else 16.dp
                ),
                color = if (isUser) BloodRedPrimary else SurfaceCard,
                border = if (isUser) null else BorderStroke(1.dp, if (message.isEmergencyAlert) Color(0xFFFECDD3) else BorderLight),
                shadowElevation = if (isUser) 1.dp else 2.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Emergency Alert Header if acute emergency
                    if (message.isEmergencyAlert) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFFF1F2),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🚨 ACUTE MEDICAL ALERT",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BloodRedPrimary
                                )
                            }
                        }
                    }

                    // Message Body
                    Text(
                        text = message.text,
                        fontSize = 14.sp,
                        color = if (isUser) Color.White else NeutralDark,
                        lineHeight = 20.sp
                    )

                    // Source tags if present
                    if (message.sources.isNotEmpty() && !isUser) {
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Verified by:",
                                fontSize = 10.sp,
                                color = NeutralMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                            message.sources.take(2).forEach { src ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFFEFF6FF)
                                ) {
                                    Text(
                                        text = src,
                                        fontSize = 10.sp,
                                        color = Color(0xFF2563EB),
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Emergency Hotline Direct Call Button
                    if (message.isEmergencyAlert) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val callUri = Uri.parse("tel:112")
                                context.startActivity(Intent(Intent.ACTION_DIAL, callUri))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Call,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Call 112 / 108 Emergency Now",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    // Disclaimer if provided
                    if (!message.disclaimer.isNullOrBlank() && !isUser) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 0.5.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = message.disclaimer,
                            fontSize = 10.sp,
                            color = NeutralMedium,
                            lineHeight = 13.sp
                        )
                    }

                    // Action buttons: Copy & Regenerate
                    if (!isUser) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Copy Action
                            Surface(
                                onClick = { onCopyClick(message.text) },
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF1F5F9),
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ContentCopy,
                                        contentDescription = "Copy",
                                        tint = NeutralDark,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Copy",
                                        fontSize = 11.sp,
                                        color = NeutralDark,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            // Regenerate Action (for last AI response)
                            if (isLastAssistantMessage) {
                                Surface(
                                    onClick = onRegenerateClick,
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFF1F5F9)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Refresh,
                                            contentDescription = "Regenerate",
                                            tint = NeutralDark,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Regenerate",
                                            fontSize = 11.sp,
                                            color = NeutralDark,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = formattedTime,
                fontSize = 10.sp,
                color = NeutralLight,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            // Follow-up Suggestions Pills
            if (message.suggestedFollowups.isNotEmpty() && !isUser) {
                Spacer(modifier = Modifier.height(6.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    message.suggestedFollowups.forEach { followup ->
                        Surface(
                            onClick = { onFollowupClick(followup) },
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "👉 $followup",
                                    fontSize = 11.sp,
                                    color = BloodRedPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiTypingIndicator() {
    val infiniteTransition = rememberInfiniteTransition(label = "dots")
    val alpha1 by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha1"
    )
    val alpha2 by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, delayMillis = 200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha2"
    )
    val alpha3 by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, delayMillis = 400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha3"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 40.dp, top = 4.dp, bottom = 4.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFF1F5F9),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AI Guide is thinking",
                    fontSize = 12.sp,
                    color = NeutralMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(BloodRedPrimary.copy(alpha = alpha1))
                )
                Spacer(modifier = Modifier.width(3.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(BloodRedPrimary.copy(alpha = alpha2))
                )
                Spacer(modifier = Modifier.width(3.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(BloodRedPrimary.copy(alpha = alpha3))
                )
            }
        }
    }
}
