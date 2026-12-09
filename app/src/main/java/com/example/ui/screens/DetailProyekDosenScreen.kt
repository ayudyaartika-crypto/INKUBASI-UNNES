package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.data.model.ActiveMentoredTeam
import com.example.data.model.ProposalExample
import com.example.data.model.ReviewNote
import com.example.data.model.ReviewStatus
import com.example.data.repository.AppRepository
import com.example.ui.components.unnesTextFieldColors
import com.example.ui.theme.*
import com.example.util.PdfDownloadHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailProyekDosenScreen(
    team: ActiveMentoredTeam,
    repository: AppRepository,
    onBack: () -> Unit
) {
    var activeTab by remember { mutableStateOf("milestone") } // "milestone", "catatan", "ai_checker", "acc_done"
    var showAccModal by remember { mutableStateOf(false) }
    var accChecked by remember { mutableStateOf(false) }

    // Catatan koreksi state
    var selectedBab by remember { mutableStateOf("Bab 1: Pendahuluan") }
    var catatanText by remember { mutableStateOf("") }
    var reviewStatus by remember { mutableStateOf(ReviewStatus.NEEDS_REVISION) }

    val reviewNotes by repository.reviewNotes.collectAsState()
    val complianceItems by repository.complianceItems.collectAsState()
    val context = LocalContext.current

    val teamReviewNotes = remember(reviewNotes) {
        reviewNotes.filter { it.teamId == team.id || it.teamId == "team-1" }
    }

    if (activeTab == "acc_done") {
        // Layar Rekomendasi Terkirim ke SIPP UNNES (Frame 37 & 54)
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
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(SuccessGreenLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = null,
                    tint = SuccessGreen,
                    modifier = Modifier.size(52.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Rekomendasi Terkirim",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = Slate900
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${team.name} dapat mengunggah berkas ke portal resmi SIPP UNNES.",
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
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = UnnesPurpleDark)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Proyek otomatis masuk arsip portofolio pembimbingan Anda setelah tim menandai telah terdaftar.",
                        fontSize = 12.sp,
                        color = UnnesPurpleDark,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("acc_done_kembali_btn"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
            ) {
                Text("Kembali ke Daftar Tim", fontWeight = FontWeight.Bold, fontSize = 15.sp)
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
        // App Bar
        Surface(color = Color.White, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("detail_proyek_dosen_back_btn")) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = team.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Slate900
                    )
                    Text(
                        text = "${team.scheme} • ${team.membersCount} anggota",
                        fontSize = 11.sp,
                        color = Slate500
                    )
                }
            }
        }

        // Segmented Tab: Milestone & Draf vs Catatan Koreksi vs Hasil AI Checker
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            shape = RoundedCornerShape(12.dp),
            color = Slate100
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                // Tab 1: Draf & Milestone
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { activeTab = "milestone" }
                        .testTag("tab_dosen_milestone"),
                    color = if (activeTab == "milestone") UnnesPurpleDark else Color.Transparent
                ) {
                    Text(
                        text = "Draf",
                        modifier = Modifier.padding(vertical = 8.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (activeTab == "milestone") Color.White else Slate600,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }

                // Tab 2: Catatan Koreksi
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { activeTab = "catatan" }
                        .testTag("tab_dosen_catatan"),
                    color = if (activeTab == "catatan") UnnesPurpleDark else Color.Transparent
                ) {
                    Text(
                        text = "Beri Catatan",
                        modifier = Modifier.padding(vertical = 8.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (activeTab == "catatan") Color.White else Slate600,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }

                // Tab 3: Hasil AI Checker
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { activeTab = "ai_checker" }
                        .testTag("tab_dosen_ai_checker"),
                    color = if (activeTab == "ai_checker") UnnesPurpleDark else Color.Transparent
                ) {
                    Text(
                        text = "AI Checker",
                        modifier = Modifier.padding(vertical = 8.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (activeTab == "ai_checker") Color.White else Slate600,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        when (activeTab) {
            "milestone" -> {
                // VIEW 1: Milestone & Draf (Frame 33 & 50)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Milestone Tracker",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Slate900
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                val steps = listOf(
                                    Pair("Ide dan pilih skema", true),
                                    Pair("Draf mini proposal internal", true),
                                    Pair("Review dosen pembimbing", false),
                                    Pair("Proposal lengkap Bab 1 sampai 4", false),
                                    Pair("Scan AI dan cek format", false)
                                )

                                steps.forEachIndexed { idx, (title, isDone) ->
                                    val isCurrent = idx + 1 == 3
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        isDone -> SuccessGreen
                                                        isCurrent -> UnnesPurpleDark
                                                        else -> Slate200
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isDone) {
                                                Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                            } else {
                                                Text("${idx + 1}", fontSize = 11.sp, color = if (isCurrent) Color.White else Slate500, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = title,
                                            fontSize = 12.sp,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isDone) Slate800 else if (isCurrent) UnnesPurpleDark else Slate400,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (isCurrent) {
                                            Surface(shape = RoundedCornerShape(6.dp), color = UnnesPurpleLight) {
                                                Text("Sekarang", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = UnnesPurpleDark, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Draf Terbaru
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Draf Terbaru Mahasiswa",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Slate900
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Slate50,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null, tint = DangerRed, modifier = Modifier.size(32.dp))
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(team.latestDraftName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Slate900)
                                            Text("${team.latestDraftSize} • Diunggah ${team.latestDraftTime}", fontSize = 11.sp, color = Slate500)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val doc = ProposalExample(
                                                id = team.id,
                                                title = "Draf Proposal ${team.name}",
                                                fileName = team.latestDraftName,
                                                fileSize = team.latestDraftSize,
                                                category = "Draf Mahasiswa",
                                                schemeBadge = team.scheme,
                                                achievementBadge = team.statusBadge,
                                                year = "2026",
                                                authors = "${team.name} (${team.membersCount} anggota)",
                                                summary = "Draf proposal tahap ${team.currentStage} (${team.stageName}) yang diunggah ${team.latestDraftTime}.",
                                                sections = listOf(
                                                    "PROGRES TIM" to "Tahap: ${team.currentStage}/5 (${team.stageName})\nProgres: ${team.progressPercent}%\nStatus: ${team.statusBadge}"
                                                )
                                            )
                                            val res = PdfDownloadHelper.generateAndSaveProposalPdf(context, doc)
                                            if (res.success && res.fileUri != null) {
                                                PdfDownloadHelper.openPdfWithSystemViewer(context, res.fileUri)
                                                Toast.makeText(context, "Membuka ${team.latestDraftName}", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp)
                                            .testTag("dosen_buka_draf_btn"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Buka draf", fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = { activeTab = "catatan" },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp)
                                            .testTag("dosen_ke_beri_catatan_btn"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                                    ) {
                                        Text("Beri catatan", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "catatan" -> {
                // VIEW 2: Form Catatan Koreksi Dosen (Frame 34 & 51)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Catatan Anda",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Slate900
                                    )
                                    Surface(shape = RoundedCornerShape(6.dp), color = SuccessGreenLight) {
                                        Text(
                                            text = "${teamReviewNotes.size} terkirim",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SuccessGreen,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                teamReviewNotes.forEach { note ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Slate50,
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(note.chapter, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = UnnesPurpleDark)
                                                Text(note.status.label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (note.status == ReviewStatus.APPROVED) SuccessGreen else DangerRed)
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(note.note, fontSize = 11.sp, color = Slate700)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Tambah Catatan Baru",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Slate900
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                // Chapter selector
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("Bab 1", "Bab 2", "Bab 3", "Bab 4").forEach { bab ->
                                        FilterChip(
                                            selected = selectedBab.startsWith(bab),
                                            onClick = { selectedBab = "$bab: Naskah" },
                                            label = { Text(bab, fontSize = 11.sp) }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = catatanText,
                                    onValueChange = { catatanText = it },
                                    placeholder = { Text("Tulis catatan koreksi untuk mahasiswa...", fontSize = 12.sp) },
                                    colors = unnesTextFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                        .testTag("catatan_koreksi_input"),
                                    shape = RoundedCornerShape(10.dp),
                                    maxLines = 4
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Radio Button: Perlu Revisi vs Sudah Sesuai
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable { reviewStatus = ReviewStatus.NEEDS_REVISION }
                                    ) {
                                        RadioButton(
                                            selected = reviewStatus == ReviewStatus.NEEDS_REVISION,
                                            onClick = { reviewStatus = ReviewStatus.NEEDS_REVISION }
                                        )
                                        Text("Perlu revisi", fontSize = 12.sp, color = Slate800)
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable { reviewStatus = ReviewStatus.APPROVED }
                                    ) {
                                        RadioButton(
                                            selected = reviewStatus == ReviewStatus.APPROVED,
                                            onClick = { reviewStatus = ReviewStatus.APPROVED }
                                        )
                                        Text("Sudah sesuai", fontSize = 12.sp, color = Slate800)
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Button(
                                    onClick = {
                                        if (catatanText.isNotBlank()) {
                                            repository.addReviewNote(team.id, selectedBab, catatanText, reviewStatus)
                                            catatanText = ""
                                            Toast.makeText(context, "Catatan koreksi terkirim ke tim!", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                        .testTag("kirim_catatan_dosen_btn"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                                ) {
                                    Text("Kirim Catatan", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }

            "ai_checker" -> {
                // VIEW 3: Hasil AI Compliance Checker & Rekomendasi ACC (Frame 35 & 52)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Hasil AI Compliance Checker",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Slate900
                                )
                                Text(
                                    text = "Dipindai 1 jam lalu dari berkas ${team.latestDraftName}",
                                    fontSize = 11.sp,
                                    color = Slate500
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SuccessGreenLight,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "Lolos Pemeriksaan Format",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = SuccessGreen
                                            )
                                            Text(
                                                text = "Semua syarat pedoman Belmawa terpenuhi.",
                                                fontSize = 11.sp,
                                                color = Slate700
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                complianceItems.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(SuccessGreen),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.parameter, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Slate900)
                                            Text(item.requirement, fontSize = 10.sp, color = Slate500)
                                        }
                                        Text(
                                            text = item.foundValue,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SuccessGreen
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                Button(
                                    onClick = { showAccModal = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("lanjut_ke_acc_btn"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                                ) {
                                    Text("Lanjut ke ACC Proposal", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Modal / BottomSheet Konfirmasi ACC Proposal (Frame 36 & 53)
        if (showAccModal) {
            AlertDialog(
                onDismissRequest = { showAccModal = false },
                title = { Text("ACC Proposal Ini?", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
                text = {
                    Column {
                        Text(
                            text = "${team.name} akan mendapat surat rekomendasi resmi untuk mengunggah proposal ke portal pendaftaran SIPP UNNES.",
                            fontSize = 13.sp,
                            color = Slate700,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = UnnesPurpleLight,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .clickable { accChecked = !accChecked },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = accChecked,
                                    onCheckedChange = { accChecked = it },
                                    modifier = Modifier.testTag("acc_confirm_checkbox")
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Saya telah meninjau draf naskah dan hasil AI Compliance Checker.",
                                    fontSize = 12.sp,
                                    color = UnnesPurpleDark,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            repository.recommendAccToSipp(team.id)
                            showAccModal = false
                            activeTab = "acc_done"
                        },
                        enabled = accChecked,
                        colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark),
                        modifier = Modifier.testTag("acc_dan_rekomendasikan_btn")
                    ) {
                        Text("ACC dan Rekomendasikan", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAccModal = false }) {
                        Text("Batal", color = Slate600)
                    }
                }
            )
        }
    }
}
