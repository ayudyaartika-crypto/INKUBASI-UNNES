package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TrackRecordItem
import com.example.data.model.UserRole
import com.example.data.repository.AppRepository
import com.example.ui.theme.*

@Composable
fun ProfilDosenScreen(
    repository: AppRepository,
    onLogout: () -> Unit
) {
    val dosenProfile by repository.dosenProfile.collectAsState()
    val mahasiswaProfile by repository.mahasiswaProfile.collectAsState()
    val settings by repository.appSettings.collectAsState()
    val context = LocalContext.current

    var selectedTrackRecord by remember { mutableStateOf<TrackRecordItem?>(null) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Dosen Profile Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(UnnesPurpleLight),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dosenProfile.nama.take(1).uppercase(),
                        fontWeight = FontWeight.Black,
                        fontSize = 28.sp,
                        color = UnnesPurpleDark
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = dosenProfile.nama,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "NIDN ${dosenProfile.nidn}",
                        fontSize = 12.sp,
                        color = Slate500
                    )
                    Text(
                        text = "${dosenProfile.jurusan} • ${dosenProfile.angkatanTahun}",
                        fontSize = 12.sp,
                        color = UnnesPurpleDark,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Role Switcher Card back to Mahasiswa
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = UnnesPurpleLight),
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    repository.switchRole(UserRole.MAHASISWA)
                    Toast.makeText(context, "Beralih ke Peran Mahasiswa", Toast.LENGTH_SHORT).show()
                }
                .testTag("profil_switch_to_mahasiswa_card")
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.SwapHoriz,
                    contentDescription = null,
                    tint = UnnesPurpleDark,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Beralih ke Akun Mahasiswa",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = UnnesPurpleDark
                    )
                    Text(
                        text = "Kembali ke dashboard mahasiswa ${mahasiswaProfile.panggilan}",
                        fontSize = 11.sp,
                        color = Slate700
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = UnnesPurpleDark
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bidang Keahlian Pembimbingan
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Bidang Keahlian Pembimbingan",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Slate900
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    dosenProfile.bidangKeahlian.take(3).forEach { area ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = UnnesPurpleLight
                        ) {
                            Text(
                                text = area,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = UnnesPurpleDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Pengaturan Notifikasi Pembimbingan
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showSettingsDialog = true }
                .testTag("dosen_pengaturan_card")
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.Settings, contentDescription = null, tint = UnnesPurpleDark)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Pengaturan Bimbingan & Notifikasi", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                    Text("Atur pengingat tenggat & pesan mahasiswa", fontSize = 11.sp, color = Slate500)
                }
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Slate400, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Rekam Jejak & Portofolio Pembimbingan
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Rekam Jejak & Portofolio Pembimbingan",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Slate900
                )
                Spacer(modifier = Modifier.height(10.dp))

                dosenProfile.portofolio.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (item.title.contains("Emas")) UnnesGoldLight else Slate50,
                        border = BorderStroke(1.dp, if (item.title.contains("Emas")) UnnesGold.copy(alpha = 0.5f) else Slate200),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { selectedTrackRecord = item }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = if (item.title.contains("Emas")) UnnesGold else UnnesPurpleDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = item.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Slate900
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.subtitle,
                                fontSize = 11.sp,
                                color = Slate600
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("dosen_logout_btn"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Slate900)
        ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Keluar", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    if (selectedTrackRecord != null) {
        AlertDialog(
            onDismissRequest = { selectedTrackRecord = null },
            title = { Text(selectedTrackRecord!!.title, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Text(
                    text = "${selectedTrackRecord!!.subtitle}\n\nPrestasi ini tercatat pada rekam jejak pembimbingan resmi SIPP UNNES dan Belmawa.",
                    fontSize = 13.sp,
                    color = Slate700
                )
            },
            confirmButton = {
                TextButton(onClick = { selectedTrackRecord = null }) {
                    Text("Tutup", fontWeight = FontWeight.Bold, color = UnnesPurpleDark)
                }
            }
        )
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("Pengaturan Notifikasi Dosen", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Notifikasi Chat Bimbingan", modifier = Modifier.weight(1f), fontSize = 13.sp, color = Slate900)
                        Switch(
                            checked = settings.guidanceChatNotifEnabled,
                            onCheckedChange = {
                                repository.updateSettings(settings.copy(guidanceChatNotifEnabled = it))
                            }
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Pengingat Lini Masa Belmawa", modifier = Modifier.weight(1f), fontSize = 13.sp, color = Slate900)
                        Switch(
                            checked = settings.deadlineReminderEnabled,
                            onCheckedChange = {
                                repository.updateSettings(settings.copy(deadlineReminderEnabled = it))
                            }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showSettingsDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                ) {
                    Text("Simpan")
                }
            }
        )
    }
}
