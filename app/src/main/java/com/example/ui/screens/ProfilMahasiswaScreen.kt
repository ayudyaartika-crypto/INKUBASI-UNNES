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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompetitionMode
import com.example.data.model.DraftProposalItem
import com.example.data.model.ProposalExample
import com.example.data.model.RequestStatus
import com.example.data.model.UserRole
import com.example.data.repository.AppRepository
import com.example.ui.components.unnesTextFieldColors
import com.example.ui.theme.*
import com.example.util.PdfDownloadHelper

private enum class ProfilMhsSubView {
    MENU,
    DATA_DIRI,
    DRAF_PROPOSAL,
    RIWAYAT,
    PENGATURAN
}

@Composable
fun ProfilMahasiswaScreen(
    repository: AppRepository,
    onLogout: () -> Unit
) {
    val profile by repository.mahasiswaProfile.collectAsState()
    val isAccRecommended by repository.isAccRecommended.collectAsState()
    val drafts by repository.draftProposals.collectAsState()
    val context = LocalContext.current

    var subView by remember { mutableStateOf(ProfilMhsSubView.MENU) }

    BackHandler(enabled = subView != ProfilMhsSubView.MENU) {
        subView = ProfilMhsSubView.MENU
    }

    when (subView) {
        ProfilMhsSubView.DATA_DIRI -> {
            DataDiriMahasiswaView(
                repository = repository,
                onBack = { subView = ProfilMhsSubView.MENU }
            )
            return
        }

        ProfilMhsSubView.DRAF_PROPOSAL -> {
            DrafProposalMahasiswaView(
                repository = repository,
                onBack = { subView = ProfilMhsSubView.MENU }
            )
            return
        }

        ProfilMhsSubView.RIWAYAT -> {
            RiwayatKeikutsertaanView(
                repository = repository,
                onBack = { subView = ProfilMhsSubView.MENU }
            )
            return
        }

        ProfilMhsSubView.PENGATURAN -> {
            PengaturanMahasiswaView(
                repository = repository,
                onBack = { subView = ProfilMhsSubView.MENU }
            )
            return
        }

        ProfilMhsSubView.MENU -> Unit
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Profile Identity Card - clickable to open Data Diri
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { subView = ProfilMhsSubView.DATA_DIRI }
                .testTag("profil_mahasiswa_identity_card")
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
                        text = profile.nama.take(1).uppercase(),
                        fontWeight = FontWeight.Black,
                        fontSize = 28.sp,
                        color = UnnesPurpleDark
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.nama,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = profile.email,
                        fontSize = 11.sp,
                        color = Slate600
                    )
                    Text(
                        text = "NIM ${profile.nim}",
                        fontSize = 12.sp,
                        color = Slate500
                    )
                    Text(
                        text = "${profile.jurusan} • ${profile.angkatan}",
                        fontSize = 12.sp,
                        color = UnnesPurpleDark,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ketuk untuk lihat & ubah profil",
                        fontSize = 11.sp,
                        color = UnnesBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Ubah Profil Mahasiswa",
                    tint = UnnesPurpleDark,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Role Switch Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = UnnesGoldLight),
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    repository.switchRole(UserRole.DOSEN)
                    Toast.makeText(context, "Beralih ke Peran Dosen Pembimbing", Toast.LENGTH_SHORT).show()
                }
                .testTag("profil_switch_to_dosen_card")
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.SwapHoriz,
                    contentDescription = null,
                    tint = Slate900,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Beralih ke Akun Dosen",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Slate900
                    )
                    Text(
                        text = "Uji alur verifikasi proposal dari perspektif Dosen Pembimbing",
                        fontSize = 11.sp,
                        color = Slate700
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Slate900
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Menu Options
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                ProfileMenuItem(
                    icon = Icons.Outlined.Person,
                    title = "Data Diri",
                    subtitle = "Profil, NIM, Fakultas, dan Minat Bakat UNNES",
                    testTag = "menu_data_diri",
                    onClick = { subView = ProfilMhsSubView.DATA_DIRI }
                )

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Slate100)

                ProfileMenuItem(
                    icon = Icons.Outlined.Description,
                    title = "Draf Proposal PKM & LIDM",
                    subtitle = "${drafts.size} Berkas tersimpan • Unggah & Unduh PDF",
                    testTag = "menu_draf_proposal",
                    onClick = { subView = ProfilMhsSubView.DRAF_PROPOSAL }
                )

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Slate100)

                ProfileMenuItem(
                    icon = Icons.Outlined.History,
                    title = "Riwayat Keikutsertaan",
                    subtitle = if (isAccRecommended) "1 Proyek Siap Terdaftar di SIPP UNNES" else "Inkubasi ${profile.activeMode.title} 2026",
                    testTag = "menu_riwayat_keikutsertaan",
                    onClick = { subView = ProfilMhsSubView.RIWAYAT }
                )

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Slate100)

                ProfileMenuItem(
                    icon = Icons.Outlined.Settings,
                    title = "Pengaturan",
                    subtitle = "Pengingat tenggat waktu, notifikasi bimbingan, cloud sync",
                    testTag = "menu_pengaturan",
                    onClick = { subView = ProfilMhsSubView.PENGATURAN }
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("profil_logout_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Slate900)
        ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Keluar", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun ProfileSubHeader(
    title: String,
    subtitle: String,
    onBack: () -> Unit
) {
    Surface(color = Color.White, shadowElevation = 2.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("profil_subview_back_btn")) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Slate900)
                Text(subtitle, fontSize = 11.sp, color = Slate500)
            }
        }
    }
}

@Composable
private fun DataDiriMahasiswaView(
    repository: AppRepository,
    onBack: () -> Unit
) {
    val profile by repository.mahasiswaProfile.collectAsState()
    val context = LocalContext.current

    var nama by remember(profile) { mutableStateOf(profile.nama) }
    var panggilan by remember(profile) { mutableStateOf(profile.panggilan) }
    var nim by remember(profile) { mutableStateOf(profile.nim) }
    var email by remember(profile) { mutableStateOf(profile.email) }
    var fakultas by remember(profile) { mutableStateOf(profile.fakultas) }
    var jurusan by remember(profile) { mutableStateOf(profile.jurusan) }
    var angkatan by remember(profile) { mutableStateOf(profile.angkatan) }
    var selectedTalents by remember(profile) { mutableStateOf(profile.talents.toSet()) }
    var selectedMode by remember(profile) { mutableStateOf(profile.activeMode) }

    val availableTalents = listOf(
        "UI/UX Design",
        "Penulisan Ilmiah",
        "Mobile Developer",
        "Video & Editing",
        "Riset & Metodologi",
        "Analisis RAB"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
    ) {
        ProfileSubHeader(
            title = "Data Diri Mahasiswa",
            subtitle = "Tersinkronisasi dengan akun SSO UNNES",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = { Text("Nama Lengkap") },
                        singleLine = true,
                        colors = unnesTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("data_diri_nama_input"),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = panggilan,
                        onValueChange = { panggilan = it },
                        label = { Text("Nama Panggilan") },
                        singleLine = true,
                        colors = unnesTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = nim,
                        onValueChange = { nim = it },
                        label = { Text("NIM") },
                        singleLine = true,
                        colors = unnesTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email UNNES") },
                        singleLine = true,
                        colors = unnesTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = fakultas,
                        onValueChange = { fakultas = it },
                        label = { Text("Fakultas") },
                        singleLine = true,
                        colors = unnesTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = jurusan,
                            onValueChange = { jurusan = it },
                            label = { Text("Program Studi") },
                            singleLine = true,
                            colors = unnesTextFieldColors(),
                            modifier = Modifier.weight(2f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = angkatan,
                            onValueChange = { angkatan = it },
                            label = { Text("Angkatan") },
                            singleLine = true,
                            colors = unnesTextFieldColors(),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Fokus Kompetisi Aktif",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompetitionMode.entries.forEach { mode ->
                            FilterChip(
                                selected = selectedMode == mode,
                                onClick = { selectedMode = mode },
                                label = { Text("${mode.title} (${if (mode == CompetitionMode.PKM) "8 Skema" else "5 Divisi"})") }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Minat & Keahlian Tim",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        availableTalents.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { talent ->
                                    val isSel = selectedTalents.contains(talent)
                                    FilterChip(
                                        selected = isSel,
                                        onClick = {
                                            selectedTalents = if (isSel) selectedTalents - talent else selectedTalents + talent
                                        },
                                        label = { Text(talent, fontSize = 11.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    repository.updateMahasiswaProfile(
                        profile.copy(
                            nama = nama.ifBlank { profile.nama },
                            panggilan = panggilan.ifBlank { profile.panggilan },
                            nim = nim.ifBlank { profile.nim },
                            email = email.ifBlank { profile.email },
                            fakultas = fakultas.ifBlank { profile.fakultas },
                            jurusan = jurusan.ifBlank { profile.jurusan },
                            angkatan = angkatan.ifBlank { profile.angkatan },
                            talents = selectedTalents.toList().ifEmpty { profile.talents },
                            activeMode = selectedMode
                        )
                    )
                    repository.switchMode(selectedMode)
                    Toast.makeText(context, "Data diri berhasil disimpan!", Toast.LENGTH_SHORT).show()
                    onBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("simpan_data_diri_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
            ) {
                Icon(imageVector = Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Simpan Perubahan", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DrafProposalMahasiswaView(
    repository: AppRepository,
    onBack: () -> Unit
) {
    val drafts by repository.draftProposals.collectAsState()
    val context = LocalContext.current

    val pdfPickerLauncher = rememberLauncherForActivityResult(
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

            var displayName = uri.lastPathSegment?.substringAfterLast('/') ?: "Draf_Proposal_Baru.pdf"
            var sizeLabel = "Berkas perangkat"
            try {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (cursor.moveToFirst()) {
                        if (nameIdx >= 0) displayName = cursor.getString(nameIdx) ?: displayName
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
            Toast.makeText(context, "Draf $displayName diunggah dari penyimpanan perangkat!", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
    ) {
        ProfileSubHeader(
            title = "Draf Proposal PKM & LIDM",
            subtitle = "${drafts.size} berkas tersimpan di perangkat & cloud UNNES",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
        ) {
            item {
                Button(
                    onClick = { pdfPickerLauncher.launch(arrayOf("*/*")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("profil_tambah_draf_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                ) {
                    Icon(imageVector = Icons.Outlined.UploadFile, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Unggah File dari Penyimpanan Perangkat", fontWeight = FontWeight.Bold)
                }
            }

            items(drafts, key = { it.id }) { draft ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                tint = DangerRed,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(draft.fileName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Slate900)
                                Text("${draft.scheme} • ${draft.version} • ${draft.fileSize}", fontSize = 11.sp, color = Slate500)
                            }
                            Surface(shape = RoundedCornerShape(6.dp), color = SuccessGreenLight) {
                                Text(
                                    text = draft.aiStatus,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Diunggah ${draft.uploadedAt}", fontSize = 11.sp, color = Slate400)
                            TextButton(onClick = {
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
                                    } catch (_: Exception) {
                                        Toast.makeText(context, "Berkas ${draft.fileName} tersimpan dari perangkat", Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    val doc = ProposalExample(
                                        id = draft.id,
                                        title = "Draf Proposal ${draft.fileName}",
                                        fileName = draft.fileName,
                                        fileSize = draft.fileSize,
                                        category = "Draf Mahasiswa",
                                        schemeBadge = draft.scheme,
                                        achievementBadge = draft.aiStatus,
                                        year = "2026",
                                        authors = "Tim Mahasiswa UNNES",
                                        summary = "Salinan draf proposal ${draft.scheme} (${draft.version}).",
                                        sections = listOf(
                                            "DETAIL DOKUMEN" to "Nama File: ${draft.fileName}\nSkema: ${draft.scheme}\nVersi: ${draft.version}\nStatus: ${draft.aiStatus}"
                                        )
                                    )
                                    val res = PdfDownloadHelper.generateAndSaveProposalPdf(context, doc)
                                    if (res.success && res.fileUri != null) {
                                        PdfDownloadHelper.openPdfWithSystemViewer(context, res.fileUri)
                                        Toast.makeText(context, "PDF tersimpan di ${res.displayLocation}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }) {
                                Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (!draft.localUri.isNullOrBlank()) "Buka Berkas" else "Unduh & Buka",
                                    fontWeight = FontWeight.Bold,
                                    color = UnnesPurpleDark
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
private fun RiwayatKeikutsertaanView(
    repository: AppRepository,
    onBack: () -> Unit
) {
    val profile by repository.mahasiswaProfile.collectAsState()
    val requests by repository.guidanceRequests.collectAsState()
    val isAccRecommended by repository.isAccRecommended.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
    ) {
        ProfileSubHeader(
            title = "Riwayat Keikutsertaan",
            subtitle = "Rekam jejak kompetisi PKM & LIDM UNNES",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = null, tint = UnnesGold, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Inkubasi ${profile.activeMode.title} UNNES 2026",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Slate900
                                )
                                Text(
                                    text = if (isAccRecommended) "Status: Lolos Rekomendasi ACC SIPP UNNES" else "Status: Proses Bimbingan & Penyusunan",
                                    fontSize = 12.sp,
                                    color = if (isAccRecommended) SuccessGreen else UnnesPurpleDark,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Riwayat Pengajuan Bimbingan",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Slate900
                )
            }

            items(requests, key = { it.id }) { req ->
                val statusColor = when (req.status) {
                    RequestStatus.ACCEPTED -> SuccessGreen
                    RequestStatus.REJECTED -> DangerRed
                    RequestStatus.PENDING -> UnnesGold
                }
                val statusBg = when (req.status) {
                    RequestStatus.ACCEPTED -> SuccessGreenLight
                    RequestStatus.REJECTED -> Color(0xFFFEE2E2)
                    RequestStatus.PENDING -> UnnesGoldLight
                }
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
                            Text(req.teamName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                            Surface(shape = RoundedCornerShape(6.dp), color = statusBg) {
                                Text(
                                    text = req.status.label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(req.proposalTitle, fontSize = 12.sp, color = Slate700)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${req.scheme} • Pembimbing: ${req.lecturerName}", fontSize = 11.sp, color = Slate500)
                        if (req.status == RequestStatus.REJECTED && !req.rejectionReason.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Catatan penolakan: ${req.rejectionReason}", fontSize = 11.sp, color = DangerRed)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Prestasi Sebelumnya",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Slate900,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = UnnesGoldLight,
                    border = BorderStroke(1.dp, UnnesGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Finalis Inkubasi PKM-KC Tingkat Fakultas (2025)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Slate900)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("FIPP UNNES • Peran: UI/UX & Penulis Latar Belakang", fontSize = 11.sp, color = Slate700)
                    }
                }
            }
        }
    }
}

@Composable
private fun PengaturanMahasiswaView(
    repository: AppRepository,
    onBack: () -> Unit
) {
    val settings by repository.appSettings.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
    ) {
        ProfileSubHeader(
            title = "Pengaturan Aplikasi",
            subtitle = "Notifikasi pengingat tenggat waktu & sinkronisasi cloud",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingsSwitchRow(
                        title = "Pengingat Tenggat Lini Masa",
                        subtitle = "Tampilkan notifikasi jadwal pendaftaran PKM & LIDM",
                        checked = settings.deadlineReminderEnabled,
                        onCheckedChange = {
                            repository.updateSettings(settings.copy(deadlineReminderEnabled = it))
                        }
                    )
                    HorizontalDivider(color = Slate100, modifier = Modifier.padding(vertical = 8.dp))
                    SettingsSwitchRow(
                        title = "Peringatan H-7 & H-1 Submit",
                        subtitle = "Notifikasi prioritas menjelang batas unggah SIMBelmawa",
                        checked = settings.reminderH7AndH1Enabled,
                        onCheckedChange = {
                            repository.updateSettings(settings.copy(reminderH7AndH1Enabled = it))
                        }
                    )
                    HorizontalDivider(color = Slate100, modifier = Modifier.padding(vertical = 8.dp))
                    SettingsSwitchRow(
                        title = "Notifikasi Chat Bimbingan",
                        subtitle = "Pemberitahuan langsung saat dosen membalas di Ruang Diskusi",
                        checked = settings.guidanceChatNotifEnabled,
                        onCheckedChange = {
                            repository.updateSettings(settings.copy(guidanceChatNotifEnabled = it))
                        }
                    )
                    HorizontalDivider(color = Slate100, modifier = Modifier.padding(vertical = 8.dp))
                    SettingsSwitchRow(
                        title = "Sinkronisasi Cloud Otomatis",
                        subtitle = "Cadangkan draf proposal ke repositori cloud UNNES",
                        checked = settings.cloudAutoSyncEnabled,
                        onCheckedChange = {
                            repository.updateSettings(settings.copy(cloudAutoSyncEnabled = it))
                        }
                    )
                }
            }

            Button(
                onClick = {
                    Toast.makeText(context, "Pengaturan disimpan", Toast.LENGTH_SHORT).show()
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().height(46.dp).testTag("simpan_pengaturan_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
            ) {
                Text("Simpan Pengaturan", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Slate900)
            Text(subtitle, fontSize = 11.sp, color = Slate500, lineHeight = 15.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = UnnesPurpleDark
            )
        )
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = UnnesPurpleDark,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = Slate900
            )
            Text(
                text = subtitle,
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
