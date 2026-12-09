package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatChannel
import com.example.data.model.LecturerItem
import com.example.data.model.QuotaStatus
import com.example.data.model.RequestStatus
import com.example.data.model.UserRole
import com.example.data.repository.AppRepository
import com.example.ui.components.unnesTextFieldColors
import com.example.ui.theme.*

@Composable
fun KomunitasMahasiswaScreen(
    repository: AppRepository,
    initialSubView: String? = null,
    onConsumeInitialSubView: () -> Unit = {}
) {
    var activeSubView by remember { mutableStateOf(initialSubView) } // "team_finder", "mentorship", "chat"
    var activeChatChannel by remember { mutableStateOf<ChatChannel?>(null) }
    var showEtikaChatModal by remember { mutableStateOf(false) }
    var selectedLecturerForRequest by remember { mutableStateOf<LecturerItem?>(null) }

    LaunchedEffect(initialSubView) {
        if (initialSubView != null) {
            activeSubView = initialSubView
            onConsumeInitialSubView()
        }
    }

    val candidates by repository.teamCandidates.collectAsState()
    val lecturers by repository.lecturers.collectAsState()
    val guidanceRequests by repository.guidanceRequests.collectAsState()
    val chatChannels by repository.chatChannels.collectAsState()
    val chatMessages by repository.chatMessages.collectAsState()
    val profile by repository.mahasiswaProfile.collectAsState()

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val etikaChatTemplate = """
Assalamualaikum Wr. Wb. / Selamat Pagi/Siang Bapak/Ibu [Nama Dosen],
Mohon maaf mengganggu waktunya.

Perkenalkan saya ${profile.nama} (NIM: ${profile.nim}) dari program studi ${profile.jurusan} angkatan ${profile.angkatan}.
Bersama ini kami bermaksud untuk memohon kesediaan Bapak/Ibu menjadi Dosen Pembimbing tim kami dalam program PKM / LIDM Belmawa UNNES dengan gagasan proposal:
"[Tuliskan Judul Gagasan/Karya]".

Draf mini proposal dan portofolio tim telah kami lampirkan melalui aplikasi Inkubasi Belmawa UNNES.
Besar harapan kami untuk dapat berkonsultasi dan mendapatkan arahan dari Bapak/Ibu.

Terima kasih banyak atas waktu dan perkenan Bapak/Ibu.
Wassalamualaikum Wr. Wb.
    """.trimIndent()

    // Subview 1: TEAM FINDER
    if (activeSubView == "team_finder") {
        BackHandler { activeSubView = null }
        var teamTab by remember { mutableIntStateOf(0) } // 0: Cari Tim, 1: Anggota Saya
        var teamSearch by remember { mutableStateOf("") }
        var selectedSkillFilter by remember { mutableStateOf("Semua") }

        val skillsList = listOf("Semua", "UI/UX Design", "Penulisan Ilmiah", "Mobile Developer", "Pitching & Video")

        val displayList = remember(candidates, teamTab, teamSearch, selectedSkillFilter) {
            candidates.filter { c ->
                val matchTab = if (teamTab == 0) true else c.isRecruited
                val matchSkill = if (selectedSkillFilter == "Semua") true else c.roleSkill.equals(selectedSkillFilter, ignoreCase = true)
                val matchSearch = c.name.contains(teamSearch, ignoreCase = true) || c.prodi.contains(teamSearch, ignoreCase = true)
                matchTab && matchSkill && matchSearch
            }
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
                    IconButton(
                        onClick = { activeSubView = null },
                        modifier = Modifier.testTag("team_finder_back_btn")
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                    Text(
                        text = "Team Finder",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Slate900,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(12.dp),
                color = Slate100
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { teamTab = 0 }
                            .testTag("tab_cari_tim"),
                        color = if (teamTab == 0) UnnesPurpleDark else Color.Transparent
                    ) {
                        Text(
                            text = "Cari Tim",
                            modifier = Modifier.padding(vertical = 10.dp),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (teamTab == 0) Color.White else Slate600,
                            textAlign = TextAlign.Center
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { teamTab = 1 }
                            .testTag("tab_anggota_saya"),
                        color = if (teamTab == 1) UnnesPurpleDark else Color.Transparent
                    ) {
                        val recruitedCount = candidates.count { it.isRecruited }
                        Text(
                            text = "Anggota Saya ($recruitedCount)",
                            modifier = Modifier.padding(vertical = 10.dp),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (teamTab == 1) Color.White else Slate600,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            OutlinedTextField(
                value = teamSearch,
                onValueChange = { teamSearch = it },
                placeholder = { Text("Cari nama mahasiswa atau jurusan...") },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = Slate500) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("team_search_input"),
                shape = RoundedCornerShape(12.dp),
                colors = unnesTextFieldColors(),
                singleLine = true
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        skillsList.take(3).forEach { skill ->
                            FilterChip(
                                selected = selectedSkillFilter == skill,
                                onClick = { selectedSkillFilter = skill },
                                label = { Text(skill, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                items(displayList) { candidate ->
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
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(UnnesPurpleLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = candidate.name.take(1),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = UnnesPurpleDark
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = candidate.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                                Text(text = "${candidate.prodi} • ${candidate.angkatan}", fontSize = 11.sp, color = Slate500)
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(shape = RoundedCornerShape(6.dp), color = Slate100) {
                                    Text(
                                        text = candidate.roleSkill,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = UnnesPurpleDark,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    repository.toggleRecruitCandidate(candidate.id)
                                    val msg = if (candidate.isRecruited) "Dihapus dari tim" else "Berhasil ditambahkan ke tim!"
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (candidate.isRecruited) SuccessGreenLight else UnnesPurpleLight)
                                    .testTag("recruit_btn_${candidate.id}")
                            ) {
                                Icon(
                                    imageVector = if (candidate.isRecruited) Icons.Default.Check else Icons.Default.Add,
                                    contentDescription = null,
                                    tint = if (candidate.isRecruited) SuccessGreen else UnnesPurpleDark
                                )
                            }
                        }
                    }
                }
            }
        }
        return
    }

    // Subview 2: MENTORSHIP DOSEN + STATUS PENGAJUAN BIMBINGAN
    if (activeSubView == "mentorship") {
        BackHandler { activeSubView = null }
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
                    IconButton(onClick = { activeSubView = null }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                    Text(
                        text = "Mentorship Dosen UNNES",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Slate900,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
            ) {
                // Etika Chat Dosen Banner Card
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = UnnesPurpleLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChatBubble,
                                contentDescription = null,
                                tint = UnnesPurpleDark,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Template Etika Chat Dosen",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = UnnesPurpleDark
                                )
                                Text(
                                    text = "Salin naskah salam dan permohonan bimbingan standar universitas.",
                                    fontSize = 11.sp,
                                    color = Slate600
                                )
                            }
                            Button(
                                onClick = { showEtikaChatModal = true },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("lihat_etika_chat_btn")
                            ) {
                                Text("Salin", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Status Pengajuan Bimbingan Saya (menunjukkan status Menunggu / Disetujui + tombol langsung ke Ruang Diskusi)
                if (guidanceRequests.isNotEmpty()) {
                    item {
                        Text(
                            text = "Status Pengajuan Bimbingan Saya",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Slate900
                        )
                    }

                    items(guidanceRequests) { req ->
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
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = when (req.status) {
                                            RequestStatus.ACCEPTED -> SuccessGreenLight
                                            RequestStatus.REJECTED -> DangerRedLight
                                            RequestStatus.PENDING -> UnnesGoldLight
                                        }
                                    ) {
                                        Text(
                                            text = req.status.label,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (req.status) {
                                                RequestStatus.ACCEPTED -> SuccessGreen
                                                RequestStatus.REJECTED -> DangerRed
                                                RequestStatus.PENDING -> Slate900
                                            },
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Dosen: ${req.lecturerName}", fontSize = 12.sp, color = UnnesPurpleDark, fontWeight = FontWeight.Medium)
                                Text(req.proposalTitle, fontSize = 12.sp, color = Slate700, maxLines = 2)

                                if (req.status == RequestStatus.REJECTED && !req.rejectionReason.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Alasan penolakan: ${req.rejectionReason}",
                                        fontSize = 11.sp,
                                        color = DangerRed
                                    )
                                }

                                if (req.status == RequestStatus.ACCEPTED) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = {
                                            val matchingChannel = chatChannels.firstOrNull {
                                                it.teamName.equals(req.teamName, ignoreCase = true) ||
                                                    it.lecturerName == req.lecturerName
                                            } ?: chatChannels.firstOrNull()
                                            activeChatChannel = matchingChannel
                                            activeSubView = "chat"
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("mulai_bimbingan_chat_btn_${req.id}"),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                                    ) {
                                        Icon(imageVector = Icons.Default.Forum, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Mulai Bimbingan di Ruang Diskusi", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Daftar Reviewer & Dosen Pembimbing",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Slate900
                    )
                }

                items(lecturers) { lecturer ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = lecturer.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Slate900
                                    )
                                    Text(
                                        text = "NIDN: ${lecturer.nidn} • ${lecturer.fakultas} ${lecturer.jurusan}",
                                        fontSize = 11.sp,
                                        color = Slate500
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (lecturer.status == QuotaStatus.OPEN) SuccessGreenLight else DangerRedLight
                                ) {
                                    Text(
                                        text = lecturer.status.label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (lecturer.status == QuotaStatus.OPEN) SuccessGreen else DangerRed,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Bidang Pembimbingan:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Slate700
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                lecturer.expertise.forEach { exp ->
                                    Surface(shape = RoundedCornerShape(6.dp), color = Slate100) {
                                        Text(
                                            text = exp,
                                            fontSize = 10.sp,
                                            color = Slate700,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Sisa kuota: ${lecturer.kuotaTersisa} dari ${lecturer.kuotaMaks} tim",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (lecturer.kuotaTersisa > 0) UnnesPurpleDark else DangerRed
                                )

                                Button(
                                    onClick = { selectedLecturerForRequest = lecturer },
                                    enabled = lecturer.kuotaTersisa > 0,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("ajukan_bimbingan_btn_${lecturer.id}")
                                ) {
                                    Text("Ajukan Bimbingan", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showEtikaChatModal) {
            AlertDialog(
                onDismissRequest = { showEtikaChatModal = false },
                title = { Text("Template Etika Chat Dosen", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text(
                            text = "Format etika sopan santun komunikasi akademik:",
                            fontSize = 12.sp,
                            color = Slate500
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Slate50,
                            modifier = Modifier.border(1.dp, Slate200, RoundedCornerShape(10.dp))
                        ) {
                            Text(
                                text = etikaChatTemplate,
                                fontSize = 11.sp,
                                color = Slate800,
                                modifier = Modifier.padding(12.dp),
                                lineHeight = 16.sp
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(etikaChatTemplate))
                            Toast.makeText(context, "Template berhasil disalin ke clipboard!", Toast.LENGTH_SHORT).show()
                            showEtikaChatModal = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                    ) {
                        Icon(imageVector = Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Salin Template")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEtikaChatModal = false }) {
                        Text("Tutup", color = Slate600)
                    }
                }
            )
        }

        selectedLecturerForRequest?.let { targetLecturer ->
            var inputTim by remember { mutableStateOf("Tim Inovasi Edukasi") }
            var inputJudul by remember { mutableStateOf("Media Pembelajaran Interaktif Berbasis Augmented Reality untuk Kelas IV SD") }
            var inputDeskripsi by remember { mutableStateOf("Pengembangan aplikasi AR 3D interaktif materi IPA tata surya untuk mendorong literasi digital siswa SD.") }
            var inputSkema by remember { mutableStateOf("PKM-KC") }

            AlertDialog(
                onDismissRequest = { selectedLecturerForRequest = null },
                title = { Text("Form Pengajuan Bimbingan", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text("Kepada: ${targetLecturer.name}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = UnnesPurpleDark)
                        Spacer(modifier = Modifier.height(10.dp))

                        Text(text = "Nama Tim", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Slate700)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = inputTim,
                            onValueChange = { inputTim = it },
                            modifier = Modifier.fillMaxWidth(),
                            colors = unnesTextFieldColors(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(text = "Skema Belmawa", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Slate700)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = inputSkema,
                            onValueChange = { inputSkema = it },
                            modifier = Modifier.fillMaxWidth(),
                            colors = unnesTextFieldColors(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(text = "Judul Proposal", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Slate700)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = inputJudul,
                            onValueChange = { inputJudul = it },
                            modifier = Modifier.fillMaxWidth(),
                            colors = unnesTextFieldColors(),
                            maxLines = 3
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(text = "Deskripsi Ide Singkat", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Slate700)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = inputDeskripsi,
                            onValueChange = { inputDeskripsi = it },
                            modifier = Modifier.fillMaxWidth(),
                            colors = unnesTextFieldColors(),
                            maxLines = 3
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Slate100,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Default.AttachFile, contentDescription = null, tint = Slate600)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Mini_Proposal_Tim.pdf", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate800)
                                    Text("Lampiran draf otomatis (1.8 MB)", fontSize = 10.sp, color = Slate500)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            repository.sendGuidanceRequest(
                                teamName = inputTim.ifBlank { "Tim Inovasi Edukasi" },
                                scheme = inputSkema.ifBlank { "PKM-KC" },
                                title = inputJudul,
                                description = inputDeskripsi,
                                members = listOf("${profile.panggilan} (Ketua)", "Artika Syntia", "Naufanida", "Afia Qonita"),
                                lecturerId = targetLecturer.id,
                                lecturerName = targetLecturer.name
                            )
                            Toast.makeText(context, "Permintaan bimbingan terkirim ke ${targetLecturer.name}!", Toast.LENGTH_LONG).show()
                            selectedLecturerForRequest = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark),
                        modifier = Modifier.testTag("kirim_pengajuan_bimbingan_btn")
                    ) {
                        Text("Kirim Pengajuan")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedLecturerForRequest = null }) {
                        Text("Batal", color = Slate600)
                    }
                }
            )
        }
        return
    }

    // Subview 3: IN-APP CHAT RUANG DISKUSI TERHUBUNG DENGAN DOSEN (#3)
    if (activeSubView == "chat") {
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${currentChannel.teamName} (${currentChannel.scheme})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Slate900
                            )
                            Text(
                                text = "Terhubung: ${currentChannel.lecturerName}",
                                fontSize = 11.sp,
                                color = SuccessGreen,
                                fontWeight = FontWeight.SemiBold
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
                        val isMe = msg.senderRole == UserRole.MAHASISWA
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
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
                                    bottomStart = if (isMe) 16.dp else 4.dp,
                                    bottomEnd = if (isMe) 4.dp else 16.dp
                                ),
                                color = if (isMe) UnnesPurpleDark else Color.White,
                                shadowElevation = 1.dp
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Text(
                                        text = msg.message,
                                        fontSize = 13.sp,
                                        color = if (isMe) Color.White else Slate900,
                                        lineHeight = 18.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = msg.timestamp,
                                        fontSize = 9.sp,
                                        color = if (isMe) Color.White.copy(alpha = 0.7f) else Slate400,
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
                        IconButton(
                            onClick = {
                                repository.sendChatMessage(
                                    channelId = currentChannel.id,
                                    text = "Lampiran berkas: Draf_Revisi_Terbaru.pdf",
                                    attachmentName = "Draf_Revisi_Terbaru.pdf"
                                )
                            },
                            modifier = Modifier.testTag("chat_attachment_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Lampiran", tint = UnnesPurpleDark)
                        }

                        OutlinedTextField(
                            value = messageInput,
                            onValueChange = { messageInput = it },
                            placeholder = { Text("Tulis pesan ke dosen...", fontSize = 13.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_message_input"),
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
                                .testTag("chat_send_button")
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
        } else {
            // Daftar Ruang Diskusi Bimbingan (menampilkan ruang tim yang sudah disetujui & terhubung dengan Dosen)
            BackHandler { activeSubView = null }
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
                        IconButton(onClick = { activeSubView = null }, modifier = Modifier.testTag("ruang_diskusi_back_btn")) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                        }
                        Column(modifier = Modifier.padding(start = 6.dp)) {
                            Text(
                                text = "Ruang Diskusi Bimbingan",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = Slate900
                            )
                            Text(
                                text = "Terhubung langsung dengan Dosen Pembimbing yang menyetujui",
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
                    contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
                ) {
                    if (chatChannels.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(imageVector = Icons.Outlined.Chat, contentDescription = null, tint = Slate400, modifier = Modifier.size(48.dp))
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("Belum Ada Ruang Bimbingan Aktif", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Slate900)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Ajukan bimbingan ke Dosen di menu Mentorship. Setelah dosen menyetujui, ruang diskusi akan otomatis terbuka di sini.",
                                        fontSize = 12.sp,
                                        color = Slate500,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Button(
                                        onClick = { activeSubView = "mentorship" },
                                        colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                                    ) {
                                        Text("Pilih Dosen Pembimbing")
                                    }
                                }
                            }
                        }
                    } else {
                        items(chatChannels) { channel ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        repository.markChannelRead(channel.id)
                                        activeChatChannel = channel
                                    }
                                    .testTag("mhs_chat_channel_${channel.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(UnnesPurpleLight),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = channel.teamName.take(2).uppercase(),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = UnnesPurpleDark
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = channel.teamName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = Slate900
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(shape = RoundedCornerShape(6.dp), color = UnnesPurpleLight) {
                                                Text(
                                                    text = channel.scheme,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = UnnesPurpleDark,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "Pembimbing: ${channel.lecturerName}",
                                            fontSize = 11.sp,
                                            color = SuccessGreen,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = channel.lastMessage,
                                            fontSize = 12.sp,
                                            color = Slate500,
                                            maxLines = 1
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(channel.lastTimestamp, fontSize = 10.sp, color = Slate400)
                                        if (channel.unreadCount > 0) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(UnnesPurpleDark),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("${channel.unreadCount}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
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
        return
    }

    // MAIN HUB KOMUNITAS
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
                text = "Komunitas & Kolaborasi",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
            Text(
                text = "Cari rekan tim lintas jurusan, ajukan bimbingan dosen, dan berdiskusi langsung.",
                fontSize = 12.sp,
                color = Slate500,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        // Card 1: Team Finder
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
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(UnnesPurpleLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.GroupAdd, contentDescription = null, tint = UnnesPurpleDark)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Team Finder", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Slate900)
                            Text("Cari anggota tim lintas jurusan (penulis, desainer, peneliti).", fontSize = 12.sp, color = Slate500)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { activeSubView = "team_finder" },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("hub_btn_cari_tim"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                    ) {
                        Text("Cari Tim", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }

        // Card 2: Mentorship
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
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(UnnesGoldLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.School, contentDescription = null, tint = Slate900)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Mentorship", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Slate900)
                            Text("Katalog dosen pembimbing, status pengajuan, & etika chat.", fontSize = 12.sp, color = Slate500)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { activeSubView = "mentorship" },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("hub_btn_lihat_katalog"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                    ) {
                        Text("Lihat Katalog & Status Pengajuan", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }

        // Card 3: Ruang Diskusi (Terhubung ke Dosen)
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
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE0E7FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Outlined.Chat, contentDescription = null, tint = UnnesPurpleDark)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Ruang Diskusi", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Slate900)
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(shape = RoundedCornerShape(8.dp), color = SuccessGreenLight) {
                                    Text(
                                        text = "${chatChannels.size} Terhubung",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SuccessGreen,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text("Bimbingan langsung dengan Dosen yang telah menyetujui tim Anda.", fontSize = 12.sp, color = Slate500)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { activeSubView = "chat" },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("hub_btn_masuk_chat"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                    ) {
                        Text("Masuk Ruang Diskusi", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}
