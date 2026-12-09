package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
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
import com.example.data.model.CompetitionMode
import com.example.data.model.MahasiswaProfile
import com.example.ui.components.StepIndicator
import com.example.ui.components.unnesTextFieldColors
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationMahasiswaScreen(
    onRegistrationComplete: (MahasiswaProfile) -> Unit,
    onBackToLogin: () -> Unit
) {
    var step by remember { mutableIntStateOf(1) }

    // Step 1: Data Diri
    var nim by remember { mutableStateOf("2501022632") }
    var fakultas by remember { mutableStateOf("Fakultas Ilmu Pendidikan dan Psikologi (FIPP)") }
    var jurusan by remember { mutableStateOf("Teknologi Pendidikan") }
    var angkatan by remember { mutableStateOf("2025") }

    val fakultasList = listOf(
        "Fakultas Ilmu Pendidikan dan Psikologi (FIPP)",
        "Fakultas Bahasa dan Seni (FBS)",
        "Fakultas Ilmu Sosial dan Ilmu Politik (FISIP)",
        "Fakultas Matematika dan IPA (FMIPA)",
        "Fakultas Teknik (FT)",
        "Fakultas Ilmu Keolahragaan (FIK)",
        "Fakultas Ekonomika dan Bisnis (FEB)",
        "Fakultas Hukum (FH)",
        "Fakultas Kedokteran (FK)"
    )
    val jurusanList = listOf(
        "Teknologi Pendidikan",
        "Pendidikan Guru Sekolah Dasar",
        "Pendidikan Guru PAUD",
        "Bimbingan dan Konseling",
        "Psikologi",
        "Pendidikan Luar Sekolah"
    )
    val angkatanList = listOf("2023", "2024", "2025", "2026")

    var fakultasExpanded by remember { mutableStateOf(false) }
    var jurusanExpanded by remember { mutableStateOf(false) }
    var angkatanExpanded by remember { mutableStateOf(false) }

    // Step 2: Talent
    val availableTalents = listOf(
        "UI/UX Design", "Penulisan Ilmiah", "Desain Grafis & Poster",
        "Riset & Metodologi", "Pemrograman Web/Mobile", "Analisis Finansial/RAB",
        "Video Editing & Animasi", "Public Speaking / Pitching"
    )
    val selectedTalents = remember { mutableStateListOf("UI/UX Design", "Penulisan Ilmiah") }

    // Step 3: Mode Lomba Pertama
    var selectedMode by remember { mutableStateOf(CompetitionMode.PKM) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Back button and header
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = {
                    if (step > 1) step-- else onBackToLogin()
                },
                modifier = Modifier.testTag("reg_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Slate800
                )
            }
            Text(
                text = "Buat Akun",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Text(
            text = "Lengkapi data diri untuk melanjutkan",
            fontSize = 13.sp,
            color = Slate500,
            modifier = Modifier.padding(start = 12.dp, top = 2.dp, bottom = 18.dp)
        )

        // Stepper
        StepIndicator(
            currentStep = step,
            steps = listOf("Data Diri", "Talent", "Mode Lomba")
        )

        Spacer(modifier = Modifier.height(28.dp))

        when (step) {
            1 -> {
                // STEP 1: Data Diri (Frame 4)
                Text(
                    text = "NIM",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Slate700
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = nim,
                    onValueChange = { nim = it },
                    placeholder = { Text("Masukan NIM") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_nim_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = unnesTextFieldColors(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Fakultas Dropdown
                Text(
                    text = "Fakultas",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Slate700
                )
                Spacer(modifier = Modifier.height(6.dp))
                ExposedDropdownMenuBox(
                    expanded = fakultasExpanded,
                    onExpandedChange = { fakultasExpanded = !fakultasExpanded }
                ) {
                    OutlinedTextField(
                        value = fakultas,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = fakultasExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                            .testTag("reg_fakultas_dropdown"),
                        shape = RoundedCornerShape(12.dp),
                        colors = unnesTextFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded = fakultasExpanded,
                        onDismissRequest = { fakultasExpanded = false }
                    ) {
                        fakultasList.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item, fontSize = 13.sp) },
                                onClick = {
                                    fakultas = item
                                    fakultasExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Jurusan Dropdown
                Text(
                    text = "Jurusan",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Slate700
                )
                Spacer(modifier = Modifier.height(6.dp))
                ExposedDropdownMenuBox(
                    expanded = jurusanExpanded,
                    onExpandedChange = { jurusanExpanded = !jurusanExpanded }
                ) {
                    OutlinedTextField(
                        value = jurusan,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = jurusanExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                            .testTag("reg_jurusan_dropdown"),
                        shape = RoundedCornerShape(12.dp),
                        colors = unnesTextFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded = jurusanExpanded,
                        onDismissRequest = { jurusanExpanded = false }
                    ) {
                        jurusanList.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item, fontSize = 13.sp) },
                                onClick = {
                                    jurusan = item
                                    jurusanExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Angkatan Dropdown
                Text(
                    text = "Angkatan",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Slate700
                )
                Spacer(modifier = Modifier.height(6.dp))
                ExposedDropdownMenuBox(
                    expanded = angkatanExpanded,
                    onExpandedChange = { angkatanExpanded = !angkatanExpanded }
                ) {
                    OutlinedTextField(
                        value = angkatan,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = angkatanExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                            .testTag("reg_angkatan_dropdown"),
                        shape = RoundedCornerShape(12.dp),
                        colors = unnesTextFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded = angkatanExpanded,
                        onDismissRequest = { angkatanExpanded = false }
                    ) {
                        angkatanList.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item, fontSize = 13.sp) },
                                onClick = {
                                    angkatan = item
                                    angkatanExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = { step = 2 },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("reg_step1_next_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                ) {
                    Text("Selanjutnya", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }

            2 -> {
                // STEP 2: Talent Keahlian (Frame 4 / Step 2)
                Text(
                    text = "Pilih Keahlian Utama",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
                Text(
                    text = "Keahlian ini digunakan oleh fitur Team Finder untuk mencocokkan Anda dengan tim kolaborasi lintas jurusan.",
                    fontSize = 13.sp,
                    color = Slate500,
                    modifier = Modifier.padding(top = 4.dp, bottom = 20.dp),
                    lineHeight = 18.sp
                )

                // Selection chips
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    availableTalents.forEach { talent ->
                        val isSelected = selectedTalents.contains(talent)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) UnnesPurpleLight else Slate50,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) UnnesPurpleDark else Slate200,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    if (isSelected) selectedTalents.remove(talent)
                                    else selectedTalents.add(talent)
                                }
                                .testTag("talent_chip_${talent.lowercase().replace(" ", "_")}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = talent,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) UnnesPurpleDark else Slate700,
                                    fontSize = 14.sp
                                )
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(UnnesPurpleDark),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = { step = 3 },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("reg_step2_next_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                ) {
                    Text("Selanjutnya", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }

            3 -> {
                // STEP 3: Mode Lomba Pertama (Frame 5)
                Text(
                    text = "Pilih Mode Lomba Pertama",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
                Text(
                    text = "Tentukan fokus perlombaan yang ingin kamu pelajari terlebih dahulu. Kamu dapat berganti mode kapan saja di beranda.",
                    fontSize = 13.sp,
                    color = Slate500,
                    modifier = Modifier.padding(top = 4.dp, bottom = 24.dp),
                    lineHeight = 18.sp
                )

                // Option 1: PKM
                val isPkm = selectedMode == CompetitionMode.PKM
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isPkm) UnnesPurpleLight else Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isPkm) 2.dp else 1.dp,
                            color = if (isPkm) UnnesPurpleDark else Slate200,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { selectedMode = CompetitionMode.PKM }
                        .testTag("mode_pkm_option")
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PKM",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = if (isPkm) UnnesPurpleDark else Slate800
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Program Kreativitas Mahasiswa",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Slate700
                            )
                            Text(
                                text = "8 Skema (PKM-RE, PKM-K, PKM-KC, dll)",
                                fontSize = 11.sp,
                                color = Slate500
                            )
                        }
                        Icon(
                            imageVector = if (isPkm) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isPkm) UnnesPurpleDark else Slate400,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Option 2: LIDM
                val isLidm = selectedMode == CompetitionMode.LIDM
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isLidm) UnnesPurpleLight else Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isLidm) 2.dp else 1.dp,
                            color = if (isLidm) UnnesPurpleDark else Slate200,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { selectedMode = CompetitionMode.LIDM }
                        .testTag("mode_lidm_option")
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "LIDM",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = if (isLidm) UnnesPurpleDark else Slate800
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Lomba Inovasi Digital Mahasiswa",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Slate700
                            )
                            Text(
                                text = "5 Divisi (ITDP, IPDP, VDP, PDP, MDP)",
                                fontSize = 11.sp,
                                color = Slate500
                            )
                        }
                        Icon(
                            imageVector = if (isLidm) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isLidm) UnnesPurpleDark else Slate400,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(36.dp))

                Button(
                    onClick = {
                        val profile = MahasiswaProfile(
                            nim = nim,
                            nama = "Artika Syntia Ayudya",
                            panggilan = "Haifa",
                            fakultas = fakultas,
                            jurusan = jurusan,
                            angkatan = angkatan,
                            talents = selectedTalents.toList(),
                            activeMode = selectedMode
                        )
                        onRegistrationComplete(profile)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("reg_finish_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                ) {
                    Text("Lanjut ke Beranda", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
