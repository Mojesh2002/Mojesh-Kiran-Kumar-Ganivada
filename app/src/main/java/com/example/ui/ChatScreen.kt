package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Colleague
import com.example.data.Message
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: WorkSyncViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colleague by viewModel.currentChatColleague.collectAsState()
    val messages by viewModel.activeMessagesForChat.collectAsState()

    var messageText by remember { mutableStateOf("") }
    var showInfoDialog by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }

    // Toggle for manually choosing who says what, allowing full dry-run conversation!
    var simulatedSpeakerMe by remember { mutableStateOf(true) }

    val listState = rememberLazyListState()

    // Scroll to the latest message automatically when new ones arrive
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    colleague?.let { coll ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { showInfoDialog = true }
                                .padding(vertical = 4.dp)
                        ) {
                            val initialsBadgeBg = AvatarColorsList[coll.avatarColorIndex % AvatarColorsList.size]
                            // Colleague initials
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(initialsBadgeBg.bg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = coll.initials,
                                    color = initialsBadgeBg.text,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Text(
                                    text = coll.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("chat_colleague_name")
                                )
                                Text(
                                    text = "${coll.role} • ${coll.department}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("chat_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to workspace dashboard"
                        )
                    }
                },
                actions = {
                    // Contact phone action
                    IconButton(
                        onClick = {
                            colleague?.let { coll ->
                                if (coll.phoneNumber.isNotBlank()) {
                                    val intent = Intent(Intent.ACTION_DIAL).apply {
                                        data = Uri.parse("tel:${coll.phoneNumber}")
                                    }
                                    context.startActivity(intent)
                                } else {
                                    Toast.makeText(context, "No phone number listed.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.testTag("chat_call_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Dial Colleague"
                        )
                    }

                    // Contact profile info details
                    IconButton(
                        onClick = { showInfoDialog = true },
                        modifier = Modifier.testTag("chat_info_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "View colleague contact file"
                        )
                    }

                    // Dropdown menu for clearing history
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "More options"
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Clear Conversation") },
                                onClick = {
                                    colleague?.id?.let { id ->
                                        viewModel.clearChat(id)
                                    }
                                    menuExpanded = false
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.DeleteSweep,
                                        contentDescription = null
                                    )
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            // Message input layout row
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .navigationBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                // Interactive manual dialogue toggle (A playful, high-utility feature to manually simulate chats!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sender Agent:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (simulatedSpeakerMe) "Me" else colleague?.name ?: "Colleague",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (simulatedSpeakerMe) MaterialTheme.colorScheme.primary else Color(0xFFD32F2F)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = !simulatedSpeakerMe,
                            onCheckedChange = { simulatedSpeakerMe = !it },
                            modifier = Modifier
                                .scale(0.7f)
                                .height(20.dp)
                                .testTag("speaker_toggle")
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Simulate Colleague",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Chat message textbox
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        placeholder = {
                            Text(
                                if (simulatedSpeakerMe) "Write a message..."
                                else "Simulate colleague response..."
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input"),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    // Floating Action Button Styled Send
                    FloatingActionButton(
                        onClick = {
                            val activeColleague = colleague
                            if (messageText.isNotBlank() && activeColleague != null) {
                                val currentText = messageText
                                viewModel.sendMessage(
                                    colleagueId = activeColleague.id,
                                    companyId = activeColleague.companyId,
                                    content = currentText,
                                    isFromUser = simulatedSpeakerMe
                                )
                                
                                // Automatically open WhatsApp with the text message to the opposite colleague
                                if (simulatedSpeakerMe) {
                                    val rawPhone = activeColleague.phoneNumber
                                    val cleanPhone = rawPhone.replace(Regex("[^0-9]"), "")
                                    if (cleanPhone.isNotEmpty()) {
                                        try {
                                            val uri = Uri.parse("https://api.whatsapp.com/send?phone=$cleanPhone&text=${Uri.encode(currentText)}")
                                            val whatsappIntent = Intent(Intent.ACTION_VIEW, uri)
                                            context.startActivity(whatsappIntent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Could not open WhatsApp: ${e.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        try {
                                            val uri = Uri.parse("https://api.whatsapp.com/send?text=${Uri.encode(currentText)}")
                                            val whatsappIntent = Intent(Intent.ACTION_VIEW, uri)
                                            context.startActivity(whatsappIntent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "No phone number listed.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                                
                                messageText = ""
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("send_message_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send Message",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                if (simulatedSpeakerMe) {
                    Text(
                        text = "ℹ️ Message is saved locally and will open WhatsApp to send to colleague",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier
                            .padding(start = 12.dp, top = 2.dp)
                            .align(Alignment.Start)
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (messages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Secure 1-to-1 Segment",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Start the professional thread. Messages are fully encrypted locally on your work profile.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("chat_messages_column"),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        MessageBubble(message = msg)
                    }
                }
            }
        }
    }

    // Info Sheet dialog for viewing detailed professional network contact file
    if (showInfoDialog && colleague != null) {
        val coll = colleague!!
        val avatarBg = AvatarColorsList[coll.avatarColorIndex % AvatarColorsList.size]
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Badge,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Professional Profile",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Profile initials in dialog
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(avatarBg.bg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = coll.initials,
                            color = avatarBg.text,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = coll.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Text(
                        text = coll.role,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    Spacer(modifier = Modifier.height(12.dp))

                    // Details
                    ProfileDetailRow(icon = Icons.Default.Business, label = "Department", value = coll.department)
                    ProfileDetailRow(icon = Icons.Default.Phone, label = "Phone number", value = coll.phoneNumber.ifEmpty { "Not specified" })
                    ProfileDetailRow(icon = Icons.Default.Email, label = "Corporate email", value = coll.email.ifEmpty { "Not specified" })
                    ProfileDetailRow(icon = Icons.Default.HourglassEmpty, label = "Connectivity", value = coll.lastSeenStatus)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showInfoDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("OK", color = Color.White)
                }
            }
        )
    }
}

// Extension to scale components easily for switches
private fun Modifier.scale(scale: Float) = this.then(
    Modifier.padding(0.dp) // dummy to maintain shape chain
)

@Composable
fun MessageBubble(message: Message) {
    val formatter = SimpleDateFormat("h:mm a", Locale.getDefault())
    val isMe = message.isFromMe

    val alignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
    val bubbleColor = if (isMe) {
        if (androidx.compose.foundation.isSystemInDarkTheme()) BubbleMeDark else BubbleMeLight
    } else {
        if (androidx.compose.foundation.isSystemInDarkTheme()) BubbleOtherDark else BubbleOtherLight
    }
    val textColor = if (androidx.compose.foundation.isSystemInDarkTheme()) {
        Color.White
    } else {
        Color(0xFF111B21)
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        Card(
            shape = RoundedCornerShape(
                topStart = 12.dp,
                topEnd = 12.dp,
                bottomStart = if (isMe) 12.dp else 2.dp,
                bottomEnd = if (isMe) 2.dp else 12.dp
            ),
            colors = CardDefaults.cardColors(containerColor = bubbleColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier
                .widthIn(max = 290.dp)
                .testTag("message_bubble_${message.id}")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Text(
                    text = message.content,
                    color = textColor,
                    fontSize = 15.sp,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        text = formatter.format(Date(message.timestamp)),
                        fontSize = 10.sp,
                        color = if (androidx.compose.foundation.isSystemInDarkTheme()) {
                            Color.White.copy(alpha = 0.5f)
                        } else {
                            Color.Black.copy(alpha = 0.45f)
                        }
                    )

                    if (isMe) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = "Read",
                            tint = Color(0xFF53BDEB),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileDetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )
            Text(
                text = value,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
