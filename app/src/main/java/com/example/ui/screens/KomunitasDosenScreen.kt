package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatChannel
import com.example.data.model.GuidanceRequest
import com.example.data.model.RequestStatus
import com.example.data.model.UserRole
import com.example.data.repository.AppRepository
import com.example.ui.components.unnesTextFieldColors
import com.example.ui.theme.*

@Composable
fun KomunitasDosenScreen(
    repository: AppRepository,
    onNavigateToDetailRequest: (GuidanceRequest) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Permintaan Masuk, 1: Ruang Chat
    var activeChatChannel by remember { mutableStateOf<ChatChannel?>(null) }

    val requests by repository.guidanceRequests.collectAsState()
    val chatChannels by repository.chatChannels.collectAsState()
    val chatMessages by repository.chatMessages.collectAsState()

    val pendingRequests = remember(requests) {
        requests.filter { it.status == RequestStatus.PENDING }
    }

    if (activeChatChannel != null) {
        val currentChannel = chatChannels.find { it.id == activeChatChannel!!.id } ?: activeChatChannel!!
        BackHandler { activeChatChannel = null }

        var messageInput by remember { mutableStateOf("") }
        val channelMessages = remember(chatMessages, currentChannel.id) {
            chatMessages.filter { it.channelId == currentChannel.id }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Slate50)
        ) {
            Surface(color = Color.White, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { activeChatChannel = null }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = currentChannel.teamName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Slate900
                        )
                        Text(
                            text = "${currentChannel.scheme} • ${currentChannel.membersCount} Anggota Mahasiswa",
                            fontSize = 11.sp,
                            color = Slate500
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(channelMessages) { msg ->
                    val isDosenMe = msg.senderRole == UserRole.DOSEN
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isDosenMe) Alignment.End else Alignment.Start
                    ) {
                        Text(
                            text = msg.senderName,
                            fontSize = 10.sp,
                            color = Slate500,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isDosenMe) 16.dp else 4.dp,
                                bottomEnd = if (isDosenMe) 4.dp else 16.dp
                            ),
                            color = if (isDosenMe) UnnesPurpleDark else Color.White,
                            shadowElevation = 1.dp
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(
                                    text = msg.message,
                                    fontSize = 13.sp,
                                    color = if (isDosenMe) Color.White else Slate900,
                                    lineHeight = 18.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = msg.timestamp,
                                    fontSize = 9.sp,
                                    color = if (isDosenMe) Color.White.copy(alpha = 0.7f) else Slate400,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                color = Color.White,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        repository.sendChatMessage(
                            channelId = currentChannel.id,
                            text = "Catatan arahan dilampirkan: Pedoman_Format_UNNES.pdf",
                            attachmentName = "Pedoman_Format_UNNES.pdf"
                        )
                    }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Lampiran", tint = UnnesPurpleDark)
                    }

                    OutlinedTextField(
                        value = messageInput,
                        onValueChange = { messageInput = it },
                        placeholder = { Text("Tulis arahan bimbingan...", fontSize = 13.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dosen_chat_input"),
                        shape = RoundedCornerShape(20.dp),
                        colors = unnesTextFieldColors(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (messageInput.isNotBlank()) {
                                repository.sendChatMessage(currentChannel.id, messageInput)
                                messageInput = ""
                            }
                        },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(UnnesPurpleDark)
                            .testTag("dosen_chat_send_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Kirim",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
        return
    }

    // MAIN VIEW
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            shape = RoundedCornerShape(12.dp),
            color = Slate100
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedTab = 0 }
                        .testTag("tab_dosen_permintaan_masuk"),
                    color = if (selectedTab == 0) UnnesPurpleDark else Color.Transparent
                ) {
                    Text(
                        text = "Permintaan Masuk (${pendingRequests.size})",
                        modifier = Modifier.padding(vertical = 10.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (selectedTab == 0) Color.White else Slate600,
                        textAlign = TextAlign.Center
                    )
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedTab = 1 }
                        .testTag("tab_dosen_ruang_chat"),
                    color = if (selectedTab == 1) UnnesPurpleDark else Color.Transparent
                ) {
                    Text(
                        text = "Ruang Chat (${chatChannels.size})",
                        modifier = Modifier.padding(vertical = 10.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (selectedTab == 1) Color.White else Slate600,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    Text(
                        text = "Ketuk permintaan untuk membaca ide dan mini proposal",
                        fontSize = 12.sp,
                        color = Slate500,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                if (pendingRequests.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Semua permintaan bimbingan telah ditinjau.",
                                fontSize = 13.sp,
                                color = Slate500,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(pendingRequests) { req ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToDetailRequest(req) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(UnnesPurpleLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = req.teamName.take(2).uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = UnnesPurpleDark
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = req.teamName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                                    Text(text = "${req.scheme} • ${req.members.size} Anggota • ${req.timestamp}", fontSize = 11.sp, color = Slate500)
                                }
                                Surface(shape = RoundedCornerShape(6.dp), color = UnnesPurpleLight) {
                                    Text(
                                        text = "Baru",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = UnnesPurpleDark,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                if (chatChannels.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(imageVector = Icons.Outlined.Chat, contentDescription = null, tint = Slate400, modifier = Modifier.size(44.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Belum ada ruang chat", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Slate900)
                                Text(
                                    text = "Ruang chat tim muncul setelah Anda menyetujui permintaan bimbingan.",
                                    fontSize = 12.sp,
                                    color = Slate500,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(chatChannels) { channel ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    repository.markChannelRead(channel.id)
                                    activeChatChannel = channel
                                }
                                .testTag("dosen_chat_channel_${channel.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(UnnesPurpleLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = channel.teamName.take(2).uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = UnnesPurpleDark
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = channel.teamName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(shape = RoundedCornerShape(6.dp), color = Slate100) {
                                            Text(
                                                text = channel.scheme,
                                                fontSize = 10.sp,
                                                color = UnnesPurpleDark,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(text = channel.lastMessage, fontSize = 11.sp, color = Slate500, maxLines = 1)
                                }
                                if (channel.unreadCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(UnnesPurpleDark),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = "${channel.unreadCount}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
