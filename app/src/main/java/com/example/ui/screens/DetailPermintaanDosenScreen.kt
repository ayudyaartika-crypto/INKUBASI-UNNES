package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.data.model.GuidanceRequest
import com.example.data.model.ProposalExample
import com.example.data.repository.AppRepository
import com.example.ui.components.unnesTextFieldColors
import com.example.ui.theme.*
import com.example.util.PdfDownloadHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPermintaanDosenScreen(
    request: GuidanceRequest,
    repository: AppRepository,
    onBack: () -> Unit
) {
    var showTolakSheet by remember { mutableStateOf(false) }
    var showSuccessScreen by remember { mutableStateOf(false) }
    var alasanTolak by remember { mutableStateOf("") }
    val context = LocalContext.current
    val dosenProfile by repository.dosenProfile.collectAsState()

    if (showSuccessScreen) {
        // Confirmation Screen (Frame 28 & 45)
        val sisa = (dosenProfile.kuotaMaksimal - dosenProfile.kuotaTerpakai).coerceAtLeast(0)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(SuccessGreenLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = SuccessGreen,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Bimbingan Disetujui",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${request.teamName} masuk ke daftar tim aktif Anda.",
                fontSize = 14.sp,
                color = Slate600,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = UnnesPurpleLight,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Kuota bimbingan berkurang 1.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = UnnesPurpleDark
                    )
                    Text(
                        text = "Tersisa $sisa dari ${dosenProfile.kuotaMaksimal} tim.",
                        fontSize = 12.sp,
                        color = Slate700
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("kembali_ke_permintaan_btn"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
            ) {
                Text("Kembali ke Permintaan", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // App Bar (Frame 26 & 43)
        Surface(color = Color.White, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("detail_request_back_btn")) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Detail Permintaan",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = Slate900
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Team Name & Scheme Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = request.teamName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = UnnesPurpleLight
                ) {
                    Text(
                        text = request.scheme,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = UnnesPurpleDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Judul Proposal
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Judul Proposal",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Slate500
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = request.proposalTitle,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate900,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Deskripsi Ide",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Slate500
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = request.ideaDescription,
                        fontSize = 13.sp,
                        color = Slate700,
                        lineHeight = 18.sp
                    )
                }
            }

            // Anggota Tim
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Anggota Tim (${request.members.size})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        request.members.forEach { m ->
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(UnnesPurpleLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = m.take(2).uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UnnesPurpleDark
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Ketua: ${request.leaderName}",
                        fontSize = 12.sp,
                        color = Slate600
                    )
                }
            }

            // Lampiran Mini Proposal PDF (Frame 26 & 43)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        tint = DangerRed,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = request.pdfFileName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Slate900
                        )
                        Text(
                            text = "${request.pdfFileSize} • Draf Mini Proposal",
                            fontSize = 11.sp,
                            color = Slate500
                        )
                    }
                    TextButton(onClick = {
                        val doc = ProposalExample(
                            id = request.id,
                            title = request.proposalTitle,
                            fileName = request.pdfFileName,
                            fileSize = request.pdfFileSize,
                            category = "Mini Proposal Mahasiswa",
                            schemeBadge = request.scheme,
                            achievementBadge = "Pengajuan Bimbingan ${request.teamName}",
                            year = "2026",
                            authors = request.members.joinToString(", "),
                            summary = request.ideaDescription,
                            sections = listOf(
                                "IDENTITAS TIM PENGUSUL" to "Tim: ${request.teamName}\nKetua: ${request.leaderName}\nAnggota: ${request.members.joinToString(", ")}",
                                "RINGKASAN GAGASAN" to request.ideaDescription
                            )
                        )
                        val res = PdfDownloadHelper.generateAndSaveProposalPdf(context, doc)
                        if (res.success && res.fileUri != null) {
                            PdfDownloadHelper.openPdfWithSystemViewer(context, res.fileUri)
                            Toast.makeText(context, "Membuka ${request.pdfFileName}", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Text("Buka", fontWeight = FontWeight.Bold, color = UnnesPurpleDark)
                    }
                }
            }
        }

        // Action Buttons: Tolak vs Setujui (Frame 26 & 43)
        Surface(
            color = Color.White,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedButton(
                    onClick = { showTolakSheet = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("tolak_bimbingan_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed)
                ) {
                    Text("Tolak", fontWeight = FontWeight.Bold, color = DangerRed)
                }

                Button(
                    onClick = {
                        repository.acceptGuidanceRequest(request.id)
                        showSuccessScreen = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("setujui_bimbingan_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                ) {
                    Text("Setujui", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // Bottom Sheet / Modal Tolak Permintaan (Frame 27 & 44)
        if (showTolakSheet) {
            AlertDialog(
                onDismissRequest = { showTolakSheet = false },
                title = { Text("Tolak Permintaan", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
                text = {
                    Column {
                        Text(
                            text = "Alasan Anda dikirim ke tim agar mereka bisa memperbaiki atau mencari dosen lain.",
                            fontSize = 12.sp,
                            color = Slate600
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = alasanTolak,
                            onValueChange = { alasanTolak = it },
                            placeholder = { Text("Tuliskan alasan penolakan...", fontSize = 12.sp) },
                            colors = unnesTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .testTag("alasan_penolakan_input"),
                            shape = RoundedCornerShape(10.dp),
                            maxLines = 5
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            repository.rejectGuidanceRequest(request.id, alasanTolak)
                            Toast.makeText(context, "Permintaan bimbingan ditolak", Toast.LENGTH_SHORT).show()
                            showTolakSheet = false
                            onBack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                        modifier = Modifier.testTag("kirim_alasan_tolak_btn")
                    ) {
                        Text("Kirim Alasan", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showTolakSheet = false }) {
                        Text("Batal", color = Slate600)
                    }
                }
            )
        }
    }
}
