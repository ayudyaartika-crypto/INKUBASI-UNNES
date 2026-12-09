package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppNotification
import com.example.data.model.UserRole
import com.example.data.repository.AppRepository
import com.example.ui.theme.*

@Composable
fun NotifikasiDosenScreen(
    repository: AppRepository,
    onBack: () -> Unit
) {
    NotifikasiScreen(
        role = UserRole.DOSEN,
        repository = repository,
        onBack = onBack,
        onNotificationClick = { onBack() }
    )
}

@Composable
fun NotifikasiScreen(
    role: UserRole,
    repository: AppRepository,
    onBack: () -> Unit,
    onNotificationClick: (AppNotification) -> Unit = {}
) {
    val allNotifications by repository.notifications.collectAsState()
    val roleNotifications = allNotifications.filter { it.targetRole == role }
    val unreadCount = roleNotifications.count { !it.isRead }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Surface(color = Color.White, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("notifikasi_back_btn")) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Notifikasi ${if (role == UserRole.MAHASISWA) "Mahasiswa" else "Dosen"}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Slate900
                    )
                    Text(
                        text = if (unreadCount > 0) "$unreadCount notifikasi belum dibaca" else "Semua notifikasi telah dibaca",
                        fontSize = 11.sp,
                        color = Slate500
                    )
                }
                if (unreadCount > 0) {
                    TextButton(
                        onClick = { repository.markAllNotificationsRead(role) },
                        modifier = Modifier.testTag("mark_all_notif_read_btn")
                    ) {
                        Text(
                            text = "Tandai Dibaca",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = UnnesPurpleDark
                        )
                    }
                }
            }
        }

        if (roleNotifications.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.NotificationsNone,
                        contentDescription = null,
                        tint = Slate400,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Belum ada notifikasi baru", color = Slate500, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
            ) {
                items(roleNotifications, key = { it.id }) { notif ->
                    val categoryColor = when (notif.category) {
                        "Tenggat" -> UnnesGold
                        "Bimbingan" -> SuccessGreen
                        "Review" -> UnnesPurpleDark
                        else -> UnnesBlue
                    }
                    val categoryBg = when (notif.category) {
                        "Tenggat" -> UnnesGoldLight
                        "Bimbingan" -> SuccessGreenLight
                        "Review" -> UnnesPurpleLight
                        else -> Color(0xFFEFF6FF)
                    }
                    val icon = when (notif.category) {
                        "Tenggat" -> Icons.Default.Schedule
                        "Bimbingan" -> Icons.Default.Chat
                        "Review" -> Icons.Default.RateReview
                        else -> Icons.Default.Notifications
                    }

                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (notif.isRead) Color.White else UnnesPurpleLight.copy(alpha = 0.25f)
                        ),
                        border = if (notif.isRead) null else BorderStroke(1.dp, UnnesPurpleDark.copy(alpha = 0.25f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                repository.markAllNotificationsRead(role)
                                onNotificationClick(notif)
                            }
                            .testTag("notif_item_${notif.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(categoryBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = categoryColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = categoryBg) {
                                        Text(
                                            text = notif.category,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = categoryColor,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = notif.timestamp,
                                            fontSize = 10.sp,
                                            color = Slate400
                                        )
                                        if (!notif.isRead) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(DangerRed)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = notif.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Slate900
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = notif.message,
                                    fontSize = 12.sp,
                                    color = Slate600,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
