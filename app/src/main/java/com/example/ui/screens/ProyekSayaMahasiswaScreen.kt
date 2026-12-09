package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DraftProposalItem
import com.example.data.model.ProposalExample
import com.example.data.model.ReviewStatus
import com.example.data.repository.AppRepository
import com.example.ui.theme.*
import com.example.util.PdfDownloadHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ProyekSayaMahasiswaScreen(
    repository: AppRepository
) {
    val milestones by repository.milestones.collectAsState()
    val complianceItems by repository.complianceItems.collectAsState()
    val isAccRecommended by repository.isAccRecommended.collectAsState()
    val drafts by repository.draftProposals.collectAsState()
    val reviewNotes by repository.reviewNotes.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var showMilestoneDetail by remember { mutableStateOf(false) }
    var isScanning by remember { mutableStateOf(false) }
    var scanCompleted by remember { mutableStateOf(false) }
    var showScanDetails by remember { mutableStateOf(false) }
    var showUploadSuccess by remember { mutableStateOf(false) }

    val latestDraft = drafts.firstOrNull()

    // Langsung membuka penyimpanan file perangkat (Storage Access Framework)
    val deviceFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }

            var displayName = uri.lastPathSegment?.substringAfterLast('/') ?: "Berkas_Proposal.pdf"
            var sizeLabel = "Berkas perangkat"
            try {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (cursor.moveToFirst()) {
                        if (nameIdx >= 0) {
                            displayName = cursor.getString(nameIdx) ?: displayName
                        }
                        if (sizeIdx >= 0) {
                            val bytes = cursor.getLong(sizeIdx)
                            if (bytes > 0) {
                                val mb = bytes / (1024.0 * 1024.0)
                                sizeLabel = if (mb >= 1.0) String.format("%.1f MB", mb)
                                else "${(bytes / 1024).coerceAtLeast(1)} KB"
                            }
                        }
                    }
                }
            } catch (_: Exception) {
            }

            repository.addDraftProposal(
                fileName = displayName,
                fileSize = sizeLabel,
                scheme = "PKM-KC",
                localUri = uri.toString()
            )
            showUploadSuccess = true
            scanCompleted = false
            Toast.makeText(context, "Berhasil mengunggah $displayName dari penyimpanan perangkat", Toast.LENGTH_SHORT).show()
        }
    }

    val openDeviceFilePicker: () -> Unit = {
        deviceFilePickerLauncher.launch(arrayOf("*/*"))
    }

    BackHandler(enabled = showMilestoneDetail) {
        showMilestoneDetail = false
    }

    if (showMilestoneDetail) {
        MilestoneDetailView(
            repository = repository,
            onBack = { showMilestoneDetail = false }
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        item {
            Text(
                text = "Proyek Saya",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
            Text(
                text = "Pantau progres berkas, bimbingan, dan validasi format AI.",
                fontSize = 12.sp,
                color = Slate500,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        // 1. MILESTONE TRACKER
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Milestone Tracker",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Slate900
                        )
                        Text(
                            text = "Lihat Semua",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = UnnesPurpleDark,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showMilestoneDetail = true }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("lihat_semua_milestone_btn")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    milestones.forEach { m ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showMilestoneDetail = true }
                                .padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            m.isDone -> SuccessGreen
                                            m.isCurrent -> UnnesPurpleDark
                                            else -> Slate200
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (m.isDone) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                } else if (m.isCurrent) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(Slate400)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "${m.step}. ${m.title}",
                                fontSize = 13.sp,
                                fontWeight = if (m.isCurrent) FontWeight.Bold else FontWeight.Medium,
                                color = if (m.isDone) Slate800 else if (m.isCurrent) UnnesPurpleDark else Slate500,
                                modifier = Modifier.weight(1f)
                            )
                            if (m.isCurrent) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = UnnesPurpleLight
                                ) {
                                    Text(
                                        text = "Sekarang",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = UnnesPurpleDark,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (reviewNotes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = UnnesPurpleLight.copy(alpha = 0.6f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showMilestoneDetail = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RateReview,
                                    contentDescription = null,
                                    tint = UnnesPurpleDark,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${reviewNotes.size} catatan koreksi dari Dosen Pembimbing • Ketuk untuk rincian",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = UnnesPurpleDark
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. DOKUMEN PROPOSAL & MANAJEMEN BERKAS (LANGSUNG KE PENYIMPANAN PERANGKAT)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Manajemen Draf Proposal",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Slate900
                        )
                        Text(
                            text = "${drafts.size} berkas",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = UnnesPurpleDark
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    if (latestDraft != null) {
                        DraftFileRow(
                            draft = latestDraft,
                            onOpenFile = {
                                openDraftFromDeviceOrSample(context, latestDraft)
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = openDeviceFilePicker,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("upload_new_draft_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                    ) {
                        Icon(imageVector = Icons.Outlined.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Unggah File dari Penyimpanan Perangkat", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    if (showUploadSuccess && latestDraft != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "✓ ${latestDraft.fileName} (${latestDraft.fileSize}) siap dipindai oleh AI",
                            fontSize = 11.sp,
                            color = SuccessGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // 3. AI COMPLIANCE CHECKER
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(UnnesPurpleLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoFixHigh,
                                contentDescription = null,
                                tint = UnnesPurpleDark
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AI Compliance Checker",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Slate900
                            )
                            Text(
                                text = "Cek format PDF (margin 4-3-3-3, font TNR 12, spasi, RAB, pedoman)",
                                fontSize = 11.sp,
                                color = Slate500
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (isScanning) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = UnnesPurpleDark
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "AI sedang menganalisis struktur proposal...",
                                fontSize = 12.sp,
                                color = Slate600
                            )
                        }
                    } else if (scanCompleted) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SuccessGreenLight,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Lolos Pemeriksaan Format",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = SuccessGreen
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Semua syarat pedoman resmi Belmawa terpenuhi (8/8 parameter valid).",
                                    fontSize = 11.sp,
                                    color = Slate700
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = { showScanDetails = !showScanDetails },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (showScanDetails) "Sembunyikan Rincian AI" else "Lihat Rincian Parameter AI")
                        }

                        if (showScanDetails) {
                            Spacer(modifier = Modifier.height(10.dp))
                            complianceItems.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(SuccessGreen),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(item.parameter, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Slate900)
                                        Text("${item.requirement} • Nilai: ${item.foundValue}", fontSize = 11.sp, color = Slate500)
                                    }
                                }
                            }
                        }
                    } else {
                        Button(
                            onClick = {
                                isScanning = true
                                coroutineScope.launch {
                                    delay(1200)
                                    isScanning = false
                                    scanCompleted = true
                                    showScanDetails = true
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("scan_dokumen_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                        ) {
                            Icon(imageVector = Icons.Default.DocumentScanner, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Scan Dokumen dengan AI", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        // 4. PENDAFTARAN PORTAL RESMI SIPP UNNES
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isAccRecommended) UnnesGoldLight else Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (isAccRecommended) SuccessGreen else Slate300),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isAccRecommended) Icons.Default.Check else Icons.Default.Lock,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Portal Resmi SIPP UNNES",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Slate900
                            )
                            Text(
                                text = if (isAccRecommended) "Rekomendasi Dosen telah terbit! Anda siap mendaftar ke portal resmi."
                                else "Menunggu persetujuan (ACC) dari Dosen Pembimbing.",
                                fontSize = 11.sp,
                                color = if (isAccRecommended) Slate800 else Slate500
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            Toast.makeText(context, "Membuka portal https://sipp.unnes.ac.id", Toast.LENGTH_LONG).show()
                        },
                        enabled = isAccRecommended,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("daftar_sipp_unnes_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = UnnesBlue)
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Daftar ke SIPP UNNES", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

private fun openDraftFromDeviceOrSample(context: android.content.Context, draft: DraftProposalItem) {
    if (!draft.localUri.isNullOrBlank()) {
        try {
            val uri = Uri.parse(draft.localUri)
            val mimeType = context.contentResolver.getType(uri) ?: "application/pdf"
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Buka Berkas ${draft.fileName}"))
            return
        } catch (_: Exception) {
            Toast.makeText(context, "Berkas ${draft.fileName} tersimpan dari perangkat", Toast.LENGTH_SHORT).show()
            return
        }
    }

    val doc = buildDraftPreviewProposal(draft)
    val result = PdfDownloadHelper.generateAndSaveProposalPdf(context, doc)
    if (result.success && result.fileUri != null) {
        val opened = PdfDownloadHelper.openPdfWithSystemViewer(context, result.fileUri)
        Toast.makeText(
            context,
            if (opened) "Membuka ${draft.fileName}" else "PDF tersimpan di ${result.displayLocation}",
            Toast.LENGTH_SHORT
        ).show()
    }
}

@Composable
private fun DraftFileRow(
    draft: DraftProposalItem,
    onOpenFile: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Slate50,
        border = BorderStroke(1.dp, Slate200),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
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
                    text = draft.fileName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Slate900
                )
                Text(
                    text = "${draft.fileSize} • ${draft.version} • ${draft.uploadedAt}",
                    fontSize = 11.sp,
                    color = Slate500
                )
            }
            TextButton(onClick = onOpenFile) {
                Text("Buka", fontWeight = FontWeight.Bold, color = UnnesPurpleDark)
            }
        }
    }
}

@Composable
fun MilestoneDetailView(
    repository: AppRepository,
    onBack: () -> Unit
) {
    val milestones by repository.milestones.collectAsState()
    val reviewNotes by repository.reviewNotes.collectAsState()

    val totalSubTasks = milestones.sumOf { it.subTasks.size }.coerceAtLeast(1)
    val doneSubTasks = milestones.sumOf { stage -> stage.subTasks.count { it.isChecked } }
    val percent = ((doneSubTasks.toFloat() / totalSubTasks.toFloat()) * 100).toInt()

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("milestone_detail_back_btn")) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Milestone Tracker Lengkap",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Slate900
                    )
                    Text(
                        text = "Centang tugas setiap tahap untuk memperbarui progres",
                        fontSize = 11.sp,
                        color = Slate500
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = UnnesPurpleDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Progres Keseluruhan Proyek",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "$percent%",
                                color = UnnesGold,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { percent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = UnnesGold,
                            trackColor = Color.White.copy(alpha = 0.25f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$doneSubTasks dari $totalSubTasks daftar tugas selesai",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            items(milestones, key = { it.step }) { stage ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            stage.isDone -> SuccessGreen
                                            stage.isCurrent -> UnnesPurpleDark
                                            else -> Slate200
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (stage.isDone) {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                } else {
                                    Text(
                                        text = "${stage.step}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (stage.isCurrent) Color.White else Slate600
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stage.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Slate900
                                )
                                Text(
                                    text = stage.description,
                                    fontSize = 11.sp,
                                    color = Slate500,
                                    lineHeight = 15.sp
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = when {
                                    stage.isDone -> SuccessGreenLight
                                    stage.isCurrent -> UnnesPurpleLight
                                    else -> Slate100
                                }
                            ) {
                                Text(
                                    text = when {
                                        stage.isDone -> "Selesai"
                                        stage.isCurrent -> "Aktif"
                                        else -> "Nanti"
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        stage.isDone -> SuccessGreen
                                        stage.isCurrent -> UnnesPurpleDark
                                        else -> Slate500
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        if (stage.subTasks.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = Slate100)
                            Spacer(modifier = Modifier.height(6.dp))
                            stage.subTasks.forEach { task ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { repository.toggleMilestoneSubTask(stage.step, task.id) }
                                        .padding(vertical = 4.dp)
                                        .testTag("milestone_subtask_${task.id}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = task.isChecked,
                                        onCheckedChange = {
                                            repository.toggleMilestoneSubTask(stage.step, task.id)
                                        },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = SuccessGreen,
                                            uncheckedColor = Slate400
                                        )
                                    )
                                    Text(
                                        text = task.label,
                                        fontSize = 12.sp,
                                        color = if (task.isChecked) Slate500 else Slate800,
                                        textDecoration = if (task.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Catatan Koreksi Dosen Pembimbing",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Slate900,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            items(reviewNotes) { note ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = note.chapter,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = UnnesPurpleDark
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (note.status == ReviewStatus.APPROVED) SuccessGreenLight else Color(0xFFFEE2E2)
                            ) {
                                Text(
                                    text = note.status.label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (note.status == ReviewStatus.APPROVED) SuccessGreen else DangerRed,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = note.note,
                            fontSize = 12.sp,
                            color = Slate700,
                            lineHeight = 17.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = note.timestamp,
                            fontSize = 10.sp,
                            color = Slate400
                        )
                    }
                }
            }
        }
    }
}

private fun buildDraftPreviewProposal(draft: DraftProposalItem): ProposalExample {
    return ProposalExample(
        id = draft.id,
        title = "Draf Proposal Tim UNNES (${draft.fileName})",
        fileName = draft.fileName,
        fileSize = draft.fileSize,
        category = "Draf Tim",
        schemeBadge = draft.scheme,
        achievementBadge = draft.aiStatus,
        year = "2026",
        authors = "Tim Mahasiswa UNNES",
        summary = "Dokumen draf proposal ${draft.scheme} (${draft.version}) yang tersimpan di sistem manajemen berkas Inkubasi UNNES.",
        sections = listOf(
            "STATUS BERKAS" to "Nama File: ${draft.fileName}\nSkema: ${draft.scheme}\nVersi: ${draft.version}\nDiunggah: ${draft.uploadedAt}\nStatus AI Checker: ${draft.aiStatus}",
            "BAB 1 - 4 RINGKASAN DRAF" to "Naskah proposal telah disusun mengikuti format kertas A4, margin 4-3-3-3 cm, huruf Times New Roman 12 pt, spasi 1.15, serta dilengkapi rancangan anggaran biaya sesuai ketentuan Belmawa."
        )
    )
}
