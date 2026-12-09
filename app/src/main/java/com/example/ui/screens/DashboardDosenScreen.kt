package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActiveMentoredTeam
import com.example.data.model.GuidanceRequest
import com.example.data.model.QuotaStatus
import com.example.data.model.RequestStatus
import com.example.data.repository.AppRepository
import com.example.ui.theme.*

@Composable
fun DashboardDosenScreen(
    repository: AppRepository,
    onNavigateToDetailRequest: (GuidanceRequest) -> Unit,
    onNavigateToDetailTeam: (ActiveMentoredTeam) -> Unit,
    onNavigateToNotifikasi: () -> Unit,
    onNavigateToProfil: () -> Unit = {},
    onNavigateToProyek: () -> Unit = {},
    onNavigateToProposalExamples: () -> Unit = {}
) {
    val dosenProfile by repository.dosenProfile.collectAsState()
    val requests by repository.guidanceRequests.collectAsState()
    val activeTeams by repository.activeTeams.collectAsState()
    val notifications by repository.notifications.collectAsState()

    val pendingRequests = remember(requests) {
        requests.filter { it.status == RequestStatus.PENDING }
    }
    val unreadCount = remember(notifications) {
        notifications.count { it.targetRole == com.example.data.model.UserRole.DOSEN && !it.isRead }
    }

    val sisaQuota = (dosenProfile.kuotaMaksimal - dosenProfile.kuotaTerpakai).coerceAtLeast(0)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        // 1. Dosen Sapaan Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Halo, ${dosenProfile.nama}!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Slate900
                    )
                    Text(
                        text = if (unreadCount > 0) "$unreadCount notifikasi baru • Terima kasih telah membimbing." else "Terima kasih telah membimbing mahasiswa UNNES.",
                        fontSize = 12.sp,
                        color = Slate500
                    )
                }

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(UnnesPurpleLight)
                        .clickable { onNavigateToProfil() }
                        .testTag("dashboard_dosen_avatar"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dosenProfile.nama.take(1).uppercase(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = UnnesPurpleDark
                    )
                }
            }
        }

        // 2. Deadline Banner Seleksi Internal PKM (Frame 22 & 39)
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = UnnesPurpleLight,
                border = androidx.compose.foundation.BorderStroke(1.dp, UnnesPurpleDark.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = UnnesPurpleDark,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Seleksi Internal Proposal PKM",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = UnnesPurpleDark
                        )
                        Text(
                            text = "Tutup 14 hari lagi, lini masa Belmawa UNNES",
                            fontSize = 12.sp,
                            color = Slate700
                        )
                    }
                }
            }
        }

        // 2b. Referensi Panduan PKM 2026 & Contoh Proposal Lolos untuk Dosen
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToProposalExamples() }
                    .testTag("dosen_card_panduan_proposal")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(UnnesGoldLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = Slate900
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Panduan PKM, LIDM 2026 & Proposal Lolos",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Slate900
                        )
                        Text(
                            text = "Pedoman PKM 2026, LIDM VII & 5 Divisi, Operator PT & proposal lolos (PDF Asli)",
                            fontSize = 11.sp,
                            color = Slate500,
                            lineHeight = 15.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Slate400,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // 3. Status Kuota Bimbingan Card (Frame 22 & 39)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Status Bimbingan",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Buka Kuota vs Penuh Toggle
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Slate100,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(4.dp)) {
                            val isOpen = dosenProfile.statusKuota == QuotaStatus.OPEN
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        if (!isOpen) repository.toggleQuotaStatus()
                                    }
                                    .testTag("toggle_kuota_buka"),
                                color = if (isOpen) UnnesPurpleDark else Color.Transparent
                            ) {
                                Text(
                                    text = "Buka Kuota",
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isOpen) Color.White else Slate600,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        if (isOpen) repository.toggleQuotaStatus()
                                    }
                                    .testTag("toggle_kuota_penuh"),
                                color = if (!isOpen) UnnesPurpleDark else Color.Transparent
                            ) {
                                Text(
                                    text = "Penuh",
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (!isOpen) Color.White else Slate600,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Kuota tersisa $sisaQuota dari ${dosenProfile.kuotaMaksimal} tim",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (sisaQuota > 0) SuccessGreen else DangerRed
                        )
                        Text(
                            text = "${dosenProfile.kuotaTerpakai} tim aktif",
                            fontSize = 12.sp,
                            color = Slate500
                        )
                    }
                }
            }
        }

        // 4. Section Permintaan Bimbingan Masuk (Frame 22 & 39)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Permintaan Bimbingan",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    if (pendingRequests.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = UnnesPurpleLight
                        ) {
                            Text(
                                text = "${pendingRequests.size} baru",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = UnnesPurpleDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        if (pendingRequests.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Belum ada permintaan bimbingan baru.",
                        fontSize = 12.sp,
                        color = Slate500,
                        modifier = Modifier.padding(16.dp)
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
                        .testTag("request_item_${req.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(UnnesPurpleLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = req.teamName.take(2).uppercase(),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = UnnesPurpleDark
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = req.teamName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Slate900
                            )
                            Text(
                                text = "${req.scheme} • ${req.members.size} Anggota • ${req.timestamp}",
                                fontSize = 11.sp,
                                color = Slate500
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Slate400,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // 5. Section Tim Aktif (Frame 22 & 39)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tim Aktif",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Slate900
                )
                Text(
                    text = "Lihat Semua",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = UnnesPurpleDark,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onNavigateToProyek() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        items(activeTeams) { team ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToDetailTeam(team) }
                    .testTag("active_team_${team.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = team.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Slate900
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (team.statusBadge == "Siap ACC") SuccessGreenLight else UnnesPurpleLight
                        ) {
                            Text(
                                text = team.statusBadge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (team.statusBadge == "Siap ACC") SuccessGreen else UnnesPurpleDark,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${team.scheme}, tahap ${team.currentStage} dari 5 (${team.stageName})",
                        fontSize = 11.sp,
                        color = Slate500
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { team.progressPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (team.statusBadge == "Siap ACC") SuccessGreen else UnnesPurpleDark,
                        trackColor = Slate200
                    )
                }
            }
        }
    }
}
