package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.UiState
import com.example.data.ChatMessage
import com.example.data.ConversationThread
import com.example.ui.components.AvatarMonogram
import com.example.ui.components.CastivoEmptyState
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkGrey
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.PureWhite

@Composable
fun MessagesScreen(
    currentUserId: String,
    conversationsState: UiState<List<ConversationThread>>,
    activeConversationId: String?,
    activeMessagesState: UiState<List<ChatMessage>>,
    onOpenConversation: (ConversationThread) -> Unit,
    onCloseConversation: () -> Unit,
    onSendMessage: (peerId: String, peerTitle: String, text: String) -> Unit,
    onOpenDiscover: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val threads = (conversationsState as? UiState.Success)?.data.orEmpty()
    val activeThread = threads.firstOrNull { it.id == activeConversationId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepBlack),
    ) {
        if (activeThread == null) {
            Text(
                text = "Messages",
                style = MaterialTheme.typography.headlineLarge,
                color = PureWhite,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (threads.isEmpty()) {
                    item {
                        CastivoEmptyState(
                            icon = Icons.Rounded.ChatBubbleOutline,
                            title = "No Conversations Yet",
                            subtitle = "Message casting directors or artists directly from Discover listings.",
                            actionLabel = "Explore Discover",
                            onAction = onOpenDiscover,
                        )
                    }
                } else {
                    items(threads, key = { it.id }) { thread ->
                        LuxuryCard(onClick = { onOpenConversation(thread) }) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                AvatarMonogram(thread.title, size = 44.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(thread.title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                    Text(thread.lastMessage, style = MaterialTheme.typography.bodySmall, color = MutedSilver, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val peerId = activeThread.participantIds.firstOrNull { it != currentUserId } ?: currentUserId
            var draft by remember { mutableStateOf("") }
            val messages = (activeMessagesState as? UiState.Success)?.data.orEmpty()

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onCloseConversation) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to inbox", tint = PureWhite)
                }
                Text(activeThread.title, style = MaterialTheme.typography.titleLarge, color = PureWhite)
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(messages, key = { it.id }) { msg ->
                    val mine = msg.senderId == currentUserId
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start,
                    ) {
                        Surface(
                            color = if (mine) LuxuryGold else DarkGrey,
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                if (!mine) {
                                    Text(msg.senderName, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                }
                                Text(
                                    msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (mine) DeepBlack else PureWhite,
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Write a message...") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LuxuryGold,
                        unfocusedBorderColor = BorderHairline,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        cursorColor = LuxuryGold,
                    ),
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSendMessage(peerId, activeThread.title, draft)
                            draft = ""
                        }
                    }
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send message", tint = LuxuryGold)
                }
            }
        }
    }
}
