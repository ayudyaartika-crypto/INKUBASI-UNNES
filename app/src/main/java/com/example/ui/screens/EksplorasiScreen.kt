package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import com.example.data.model.CompetitionMode
import com.example.data.model.LearningModule
import com.example.data.model.ProposalExample
import com.example.data.model.RoadmapStageItem
import com.example.data.model.SchemeDetail
import com.example.data.repository.AppRepository
import com.example.ui.components.InAppPdfViewerScreen
import com.example.ui.components.unnesTextFieldColors
import com.example.ui.theme.*
import com.example.util.PdfDownloadHelper

@Composable
fun EksplorasiScreen(
    repository: AppRepository,
    initialSubView: String? = null,
    onConsumeInitialSubView: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Semua") }
    var activeSubView by remember { mutableStateOf<String?>(null) } // "skema", "proposal_preview", "roadmap"
    var selectedScheme by remember { mutableStateOf<SchemeDetail?>(null) }
    var selectedModule by remember { mutableStateOf<LearningModule?>(null) }
    var previewProposal by remember { mutableStateOf<ProposalExample?>(null) }
    var activePdfViewerProposal by remember { mutableStateOf<ProposalExample?>(null) }
    var propCategoryFilter by remember { mutableStateOf("Semua") }
    val downloadedIds = remember { mutableStateMapOf<String, PdfDownloadHelper.DownloadResult>() }

    LaunchedEffect(initialSubView) {
        if (initialSubView != null) {
            activeSubView = initialSubView
            onConsumeInitialSubView()
        }
    }

    val currentMode by repository.currentMode.collectAsState()
    var quickPdfGroup by remember(currentMode) {
        mutableStateOf(if (currentMode == CompetitionMode.LIDM) "LIDM" else "PKM")
    }

    val modules by repository.learningModules.collectAsState()
    val pkmSchemes = repository.pkmSchemes
    val lidmDivisions = repository.lidmDivisions
    val proposalExamples = repository.proposalExamples
    val roadmapStages = repository.roadmapStages
    val context = LocalContext.current

    val filterOptions = listOf("Semua", "Materi", "Proposal", "Roadmap")
    val propCategories = listOf("Semua", "Panduan LIDM 2026", "Panduan PKM 2026", "Proposal PIMNAS", "Karya LIDM", "Ketentuan Pusat")

    val matchesProposalCategory: (ProposalExample, String) -> Boolean = { prop, cat ->
        when (cat) {
            "Semua" -> true
            "Panduan LIDM 2026" -> prop.id == "prop-8" || prop.id.startsWith("prop-lidm-")
            "Panduan PKM 2026" -> prop.id == "prop-7" || prop.id.startsWith("prop-pkm-")
            else -> prop.category == cat
        }
    }

    val findOfficialPdfForScheme: (String) -> ProposalExample? = { code ->
        val targetId = when (code) {
            "ITDP" -> "prop-lidm-itdp-2026"
            "IPDP" -> "prop-lidm-ipdp-2026"
            "VDP" -> "prop-lidm-vdp-2026"
            "PDP" -> "prop-lidm-pdp-2026"
            "MDP" -> "prop-lidm-mdp-2026"
            "PKM-PM" -> "prop-pkm-pm-2026"
            "PKM-KC" -> "prop-pkm-kc-2026"
            else -> if (code.startsWith("PKM")) "prop-7" else "prop-8"
        }
        proposalExamples.find { it.id == targetId }
    }

    val filteredModules = remember(modules, searchQuery, selectedFilter) {
        modules.filter { item ->
            val matchCategory = if (selectedFilter == "Semua") true else item.category.equals(selectedFilter, ignoreCase = true)
            val matchQuery = searchQuery.isBlank() ||
                item.title.contains(searchQuery, ignoreCase = true) ||
                item.subtitle.contains(searchQuery, ignoreCase = true) ||
                item.description.contains(searchQuery, ignoreCase = true)
            matchCategory && matchQuery
        }
    }

    val matchedSchemes = remember(searchQuery, selectedFilter) {
        if (searchQuery.isBlank() || (selectedFilter != "Semua" && selectedFilter != "Materi")) emptyList()
        else (pkmSchemes + lidmDivisions).filter {
            it.code.contains(searchQuery, ignoreCase = true) ||
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredProposals = remember(searchQuery, selectedFilter, propCategoryFilter) {
        if (selectedFilter != "Proposal" && searchQuery.isBlank()) emptyList()
        else proposalExamples.filter { prop ->
            val matchCat = if (selectedFilter == "Proposal") {
                matchesProposalCategory(prop, propCategoryFilter)
            } else true
            val matchQuery = searchQuery.isBlank() ||
                prop.title.contains(searchQuery, ignoreCase = true) ||
                prop.schemeBadge.contains(searchQuery, ignoreCase = true) ||
                prop.category.contains(searchQuery, ignoreCase = true) ||
                prop.authors.contains(searchQuery, ignoreCase = true) ||
                prop.summary.contains(searchQuery, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    val filteredRoadmap = remember(searchQuery, selectedFilter) {
        if (selectedFilter != "Roadmap" && searchQuery.isBlank()) emptyList()
        else roadmapStages.filter { stage ->
            searchQuery.isBlank() ||
                stage.title.contains(searchQuery, ignoreCase = true) ||
                stage.description.contains(searchQuery, ignoreCase = true) ||
                stage.checklist.any { it.contains(searchQuery, ignoreCase = true) }
        }
    }

    val officialBundledPdfs = remember(proposalExamples) {
        proposalExamples.filter { !it.assetPath.isNullOrBlank() }
    }
    val bundledPkmPdfs = remember(officialBundledPdfs) {
        officialBundledPdfs.filter { it.id == "prop-7" || it.id.startsWith("prop-pkm-") || it.id.startsWith("prop-real-") }
    }
    val bundledLidmPdfs = remember(officialBundledPdfs) {
        officialBundledPdfs.filter { it.id == "prop-8" || it.id.startsWith("prop-lidm-") }
    }

    val openDownloadAndSave: (ProposalExample) -> Unit = { prop ->
        val res = PdfDownloadHelper.generateAndSaveProposalPdf(context, prop)
        downloadedIds[prop.id] = res
        if (res.success) {
            Toast.makeText(context, "Berhasil disimpan: ${res.displayLocation}", Toast.LENGTH_LONG).show()
            val openedExternally = res.fileUri?.let { uri ->
                PdfDownloadHelper.openPdfWithSystemViewer(context, uri)
            } ?: false
            if (!openedExternally) {
                activePdfViewerProposal = prop
            }
        } else {
            Toast.makeText(context, res.errorMessage ?: "Gagal mengunduh", Toast.LENGTH_SHORT).show()
        }
    }

    activePdfViewerProposal?.let { viewingProp ->
        InAppPdfViewerScreen(
            proposal = viewingProp,
            onDownloadAndSave = { openDownloadAndSave(viewingProp) },
            onBack = { activePdfViewerProposal = null }
        )
        return
    }

    if (activeSubView == "skema") {
        BackHandler { activeSubView = null }
        var skemaTab by remember { mutableIntStateOf(0) }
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
                        modifier = Modifier.testTag("skema_back_button")
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                    Text(
                        text = "8 Skema PKM & 5 Divisi LIDM",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Slate900,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }

            TabRow(
                selectedTabIndex = skemaTab,
                containerColor = Color.White,
                contentColor = UnnesPurpleDark
            ) {
                Tab(
                    selected = skemaTab == 0,
                    onClick = { skemaTab = 0 },
                    text = { Text("8 Skema PKM", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = skemaTab == 1,
                    onClick = { skemaTab = 1 },
                    text = { Text("5 Divisi LIDM", fontWeight = FontWeight.Bold) }
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (skemaTab == 0) {
                    items(pkmSchemes) { s ->
                        SchemeDetailCard(scheme = s, badgeBg = UnnesPurpleLight, badgeFg = UnnesPurpleDark) {
                            selectedScheme = s
                        }
                    }
                } else {
                    items(lidmDivisions) { div ->
                        SchemeDetailCard(scheme = div, badgeBg = UnnesGoldLight, badgeFg = Slate900) {
                            selectedScheme = div
                        }
                    }
                }
            }
        }
        selectedScheme?.let { sc ->
            SchemeDetailDialog(
                scheme = sc,
                officialPdf = findOfficialPdfForScheme(sc.code),
                onOpenOfficialPdf = { pdf ->
                    selectedScheme = null
                    activePdfViewerProposal = pdf
                },
                onDismiss = { selectedScheme = null }
            )
        }
        return
    }

    if (activeSubView == "proposal_preview") {
        BackHandler { activeSubView = null }
        val displayedProposals = remember(propCategoryFilter) {
            proposalExamples.filter { matchesProposalCategory(it, propCategoryFilter) }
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
                    IconButton(onClick = { activeSubView = null }, modifier = Modifier.testTag("proposal_back_btn")) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                    Column(modifier = Modifier.padding(start = 6.dp)) {
                        Text(
                            text = "Proposal PIMNAS & Ketentuan Pusat",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Slate900
                        )
                        Text(
                            text = "Unduh contoh proposal lolos & pedoman resmi PKM / LIDM 2026",
                            fontSize = 11.sp,
                            color = Slate500
                        )
                    }
                }
            }

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(propCategories) { cat ->
                    FilterChip(
                        selected = propCategoryFilter == cat,
                        onClick = { propCategoryFilter = cat },
                        label = {
                            Text(
                                cat,
                                fontSize = 12.sp,
                                fontWeight = if (propCategoryFilter == cat) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = UnnesPurpleLight,
                            selectedLabelColor = UnnesPurpleDark
                        )
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(displayedProposals) { prop ->
                    ProposalDownloadCard(
                        prop = prop,
                        downloadInfo = downloadedIds[prop.id],
                        onPreview = { activePdfViewerProposal = prop },
                        onDownloadOrOpen = { openDownloadAndSave(prop) }
                    )
                }
            }
        }

        previewProposal?.let { prop ->
            ProposalReaderDialog(
                proposal = prop,
                onDownload = {
                    val res = PdfDownloadHelper.generateAndSaveProposalPdf(context, prop)
                    downloadedIds[prop.id] = res
                    if (res.success) {
                        Toast.makeText(context, "File PDF disimpan ke ${res.displayLocation}", Toast.LENGTH_LONG).show()
                        res.fileUri?.let { uri ->
                            PdfDownloadHelper.openPdfWithSystemViewer(context, uri)
                        }
                    } else {
                        Toast.makeText(context, res.errorMessage ?: "Gagal mengunduh", Toast.LENGTH_SHORT).show()
                    }
                },
                onDismiss = { previewProposal = null }
            )
        }
        return
    }

    if (activeSubView == "roadmap") {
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
                    IconButton(onClick = { activeSubView = null }, modifier = Modifier.testTag("roadmap_back_btn")) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                    Text(
                        text = "Roadmap Menuju PIMNAS & LIDM",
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
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(roadmapStages) { stage ->
                    RoadmapStageCard(stage = stage)
                }
            }
        }
        return
    }

    // MAIN EKSPLORASI VIEW
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        item {
            Text(
                text = "Eksplorasi Belajar",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
            Text(
                text = "Pusat panduan, materi pelatihan, pedoman pusat, dan proposal juara.",
                fontSize = 12.sp,
                color = Slate500,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari materi, skema PKM/LIDM, proposal...") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = Slate500)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Hapus pencarian", tint = Slate500)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_materi_input"),
                shape = RoundedCornerShape(14.dp),
                colors = unnesTextFieldColors(),
                singleLine = true
            )
        }

        // Strict Category Filter Chips: Semua | Materi | Proposal | Roadmap
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filterOptions.forEach { filter ->
                    val isSelected = selectedFilter == filter
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedFilter = filter },
                        label = {
                            Text(
                                text = filter,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = UnnesPurpleLight,
                            selectedLabelColor = UnnesPurpleDark
                        ),
                        modifier = Modifier.testTag("filter_chip_${filter.lowercase()}")
                    )
                }
            }
        }

        // Top navigation cards strictly matching the active filter (when not searching)
        if (searchQuery.isBlank()) {
            if (selectedFilter == "Semua" || selectedFilter == "Materi") {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeSubView = "skema" }
                            .testTag("card_skema_belmawa")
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
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(UnnesPurpleLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.MenuBook, contentDescription = null, tint = UnnesPurpleDark)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "8 Skema PKM & 5 Divisi LIDM",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Slate900
                                )
                                Text(
                                    text = "ITDP, IPDP, VDP, PDP, MDP & rincian seluruh skema PKM",
                                    fontSize = 11.sp,
                                    color = Slate500
                                )
                            }
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Slate400)
                        }
                    }
                }
            }

            if (selectedFilter == "Semua") {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeSubView = "proposal_preview" }
                            .testTag("card_contoh_proposal")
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
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(UnnesGoldLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.Description, contentDescription = null, tint = Slate900)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Contoh Proposal Lolos PIMNAS & Ketentuan Pusat",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Slate900
                                )
                                Text(
                                    text = "Baca & unduh PDF asli Panduan PKM, LIDM 2026 & proposal lolos",
                                    fontSize = 11.sp,
                                    color = Slate500
                                )
                            }
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Slate400)
                        }
                    }
                }
            }

            if ((selectedFilter == "Semua" || selectedFilter == "Materi") && officialBundledPdfs.isNotEmpty()) {
                item {
                    val activeGroupPdfs = if (quickPdfGroup == "LIDM") bundledLidmPdfs else bundledPkmPdfs
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Panduan Asli PKM, LIDM 2026 & Proposal",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Slate900,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(shape = RoundedCornerShape(8.dp), color = SuccessGreenLight) {
                                    Text(
                                        text = "${officialBundledPdfs.size} PDF Asli",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SuccessGreen,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Ketuk dokumen untuk membaca halaman demi halaman atau mengunduh PDF resmi.",
                                fontSize = 11.sp,
                                color = Slate500
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = quickPdfGroup == "PKM",
                                    onClick = { quickPdfGroup = "PKM" },
                                    label = {
                                        Text(
                                            text = "PKM & Proposal (${bundledPkmPdfs.size})",
                                            fontSize = 11.sp,
                                            fontWeight = if (quickPdfGroup == "PKM") FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = UnnesPurpleLight,
                                        selectedLabelColor = UnnesPurpleDark
                                    ),
                                    modifier = Modifier.testTag("quick_pdf_tab_pkm")
                                )
                                FilterChip(
                                    selected = quickPdfGroup == "LIDM",
                                    onClick = { quickPdfGroup = "LIDM" },
                                    label = {
                                        Text(
                                            text = "LIDM VII 2026 (${bundledLidmPdfs.size})",
                                            fontSize = 11.sp,
                                            fontWeight = if (quickPdfGroup == "LIDM") FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = UnnesGoldLight,
                                        selectedLabelColor = Slate900
                                    ),
                                    modifier = Modifier.testTag("quick_pdf_tab_lidm")
                                )
                            }
                            activeGroupPdfs.forEach { pdfDoc ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Slate50,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { activePdfViewerProposal = pdfDoc }
                                        .testTag("quick_pdf_${pdfDoc.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PictureAsPdf,
                                            contentDescription = null,
                                            tint = DangerRed,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = pdfDoc.title,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Slate900,
                                                lineHeight = 16.sp
                                            )
                                            Text(
                                                text = "${pdfDoc.schemeBadge} • ${pdfDoc.fileSize}",
                                                fontSize = 11.sp,
                                                color = UnnesPurpleDark,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "Baca PDF",
                                            tint = Slate400,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { activeSubView = "proposal_preview" }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Lihat Semua ${proposalExamples.size} Dokumen & Proposal →",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UnnesPurpleDark
                                )
                            }
                        }
                    }
                }
            }

            if (selectedFilter == "Semua") {

                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeSubView = "roadmap" }
                            .testTag("card_peta_belajar")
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
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFE0F2FE)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.Timeline, contentDescription = null, tint = UnnesBlue)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Peta Belajar (Roadmap)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Slate900
                                )
                                Text(
                                    text = "Ikuti alur belajar 5 fase menuju PIMNAS & LIDM",
                                    fontSize = 11.sp,
                                    color = Slate500
                                )
                            }
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Slate400)
                        }
                    }
                }
            }
        }

        // Matched schemes during search (only in Semua or Materi)
        if (matchedSchemes.isNotEmpty()) {
            item {
                Text(
                    text = "Skema PKM & Divisi LIDM Terkait (${matchedSchemes.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = UnnesPurpleDark
                )
            }
            items(matchedSchemes) { sc ->
                SchemeDetailCard(scheme = sc, badgeBg = UnnesPurpleLight, badgeFg = UnnesPurpleDark) {
                    selectedScheme = sc
                }
            }
        }

        // Category-specific rich content sections
        when (selectedFilter) {
            "Proposal" -> {
                item {
                    Text(
                        text = "Contoh Proposal Lolos & Ketentuan Pusat (${filteredProposals.size})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(propCategories) { cat ->
                            FilterChip(
                                selected = propCategoryFilter == cat,
                                onClick = { propCategoryFilter = cat },
                                label = {
                                    Text(
                                        cat,
                                        fontSize = 11.sp,
                                        fontWeight = if (propCategoryFilter == cat) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = UnnesGoldLight,
                                    selectedLabelColor = Slate900
                                )
                            )
                        }
                    }
                }

                if (filteredProposals.isEmpty()) {
                    item {
                        EmptySearchCard(searchQuery = searchQuery)
                    }
                } else {
                    items(filteredProposals, key = { it.id }) { prop ->
                        ProposalDownloadCard(
                            prop = prop,
                            downloadInfo = downloadedIds[prop.id],
                            onPreview = { activePdfViewerProposal = prop },
                            onDownloadOrOpen = { openDownloadAndSave(prop) }
                        )
                    }
                }
            }

            "Roadmap" -> {
                item {
                    Text(
                        text = "Peta Belajar 5 Fase Menuju PIMNAS & LIDM",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Text(
                        text = "Alur bertahap mulai dari ideasi tim hingga submit SIMBelmawa & Puspresnas.",
                        fontSize = 12.sp,
                        color = Slate500
                    )
                }

                if (filteredRoadmap.isEmpty() && filteredModules.isEmpty()) {
                    item {
                        EmptySearchCard(searchQuery = searchQuery)
                    }
                } else {
                    items(filteredRoadmap, key = { it.step }) { stage ->
                        RoadmapStageCard(stage = stage)
                    }

                    if (filteredModules.isNotEmpty()) {
                        item {
                            Text(
                                text = "Panduan Alur Kompetisi (${filteredModules.size})",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Slate900,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        items(filteredModules, key = { it.id }) { mod ->
                            LearningModuleCard(item = mod) {
                                activeSubView = "roadmap"
                            }
                        }
                    }
                }
            }

            else -> {
                // "Semua" or "Materi"
                if (selectedFilter == "Semua" && searchQuery.isNotBlank() && filteredProposals.isNotEmpty()) {
                    item {
                        Text(
                            text = "Proposal & Ketentuan Pusat Terkait (${filteredProposals.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = UnnesPurpleDark
                        )
                    }
                    items(filteredProposals, key = { "search_${it.id}" }) { prop ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { activePdfViewerProposal = prop }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null, tint = DangerRed)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prop.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Slate900)
                                    Text("${prop.schemeBadge} • ${prop.fileSize}", fontSize = 11.sp, color = Slate500)
                                }
                                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Slate400)
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = if (selectedFilter == "Materi") "Daftar Materi Pembelajaran (${filteredModules.size})"
                        else "Daftar Modul, Proposal & Roadmap (${filteredModules.size})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate900,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (filteredModules.isEmpty() && matchedSchemes.isEmpty() && filteredProposals.isEmpty()) {
                    item {
                        EmptySearchCard(searchQuery = searchQuery)
                    }
                } else {
                    items(filteredModules, key = { it.id }) { item ->
                        LearningModuleCard(item = item) {
                            when (item.category) {
                                "Proposal" -> activeSubView = "proposal_preview"
                                "Roadmap" -> activeSubView = "roadmap"
                                else -> {
                                    if (item.fullContent.isNotEmpty()) {
                                        selectedModule = item
                                    } else {
                                        activeSubView = "skema"
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedScheme?.let { sc ->
        SchemeDetailDialog(
            scheme = sc,
            officialPdf = findOfficialPdfForScheme(sc.code),
            onOpenOfficialPdf = { pdf ->
                selectedScheme = null
                activePdfViewerProposal = pdf
            },
            onDismiss = { selectedScheme = null }
        )
    }

    selectedModule?.let { mod ->
        MateriReaderDialog(
            module = mod,
            onOpenSchemes = {
                selectedModule = null
                activeSubView = "skema"
            },
            onDismiss = { selectedModule = null }
        )
    }

    previewProposal?.let { prop ->
        ProposalReaderDialog(
            proposal = prop,
            onDownload = {
                val res = PdfDownloadHelper.generateAndSaveProposalPdf(context, prop)
                downloadedIds[prop.id] = res
                if (res.success) {
                    Toast.makeText(context, "File PDF disimpan ke ${res.displayLocation}", Toast.LENGTH_LONG).show()
                    res.fileUri?.let { uri ->
                        PdfDownloadHelper.openPdfWithSystemViewer(context, uri)
                    }
                } else {
                    Toast.makeText(context, res.errorMessage ?: "Gagal mengunduh", Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { previewProposal = null }
        )
    }
}

@Composable
private fun EmptySearchCard(searchQuery: String) {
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
            Icon(imageVector = Icons.Default.SearchOff, contentDescription = null, tint = Slate400, modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tidak ada konten untuk \"$searchQuery\"",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = Slate700
            )
            Text(
                text = "Coba kata kunci lain seperti PKM, LIDM, VDP, RAB, atau Pedoman.",
                fontSize = 12.sp,
                color = Slate500
            )
        }
    }
}

@Composable
private fun LearningModuleCard(
    item: LearningModule,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("module_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when (item.category) {
                        "Materi" -> UnnesPurpleLight
                        "Proposal" -> UnnesGoldLight
                        else -> Color(0xFFE0F2FE)
                    }
                ) {
                    Text(
                        text = item.category,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (item.category) {
                            "Materi" -> UnnesPurpleDark
                            "Proposal" -> Slate900
                            else -> UnnesBlue
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (item.videoDuration != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.MenuBook, contentDescription = null, tint = UnnesPurpleDark, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = item.videoDuration, fontSize = 11.sp, color = Slate500)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = item.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = item.description, fontSize = 12.sp, color = Slate600, lineHeight = 16.sp)
            if (item.fullContent.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Baca Materi Lengkap →",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = UnnesPurpleDark
                )
            }
        }
    }
}

@Composable
private fun RoadmapStageCard(stage: RoadmapStageItem) {
    Card(
        shape = RoundedCornerShape(14.dp),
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
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(UnnesPurpleLight),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${stage.step}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = UnnesPurpleDark
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = stage.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                    Text(text = "Estimasi: ${stage.targetTime}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = UnnesBlue)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = stage.description, fontSize = 12.sp, color = Slate600, lineHeight = 17.sp)
            Spacer(modifier = Modifier.height(8.dp))
            stage.checklist.forEach { point ->
                Row(
                    modifier = Modifier.padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = point, fontSize = 11.sp, color = Slate700)
                }
            }
        }
    }
}

@Composable
private fun ProposalDownloadCard(
    prop: ProposalExample,
    downloadInfo: PdfDownloadHelper.DownloadResult?,
    onPreview: () -> Unit,
    onDownloadOrOpen: () -> Unit
) {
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (prop.category == "Ketentuan Pusat") UnnesGoldLight else UnnesPurpleLight
                    ) {
                        Text(
                            text = prop.schemeBadge,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (prop.category == "Ketentuan Pusat") Slate900 else UnnesPurpleDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (!prop.assetPath.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SuccessGreenLight
                        ) {
                            Text(
                                text = "PDF Asli",
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = SuccessGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${prop.fileSize} • PDF",
                    fontSize = 11.sp,
                    color = Slate500,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = null,
                    tint = DangerRed,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = prop.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Slate900,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${prop.achievementBadge} (${prop.year})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SuccessGreen
                    )
                    Text(
                        text = prop.authors,
                        fontSize = 11.sp,
                        color = Slate500,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = prop.summary,
                fontSize = 12.sp,
                color = Slate600,
                lineHeight = 17.sp
            )

            if (downloadInfo != null && downloadInfo.success) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SuccessGreenLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "✓ Tersimpan di ${downloadInfo.displayLocation}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SuccessGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPreview,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("baca_proposal_${prop.id}"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (!prop.assetPath.isNullOrBlank()) "Baca PDF" else "Pratinjau",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onDownloadOrOpen,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("unduh_proposal_${prop.id}"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                ) {
                    Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (downloadInfo?.success == true) "Buka PDF" else "Unduh PDF",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun MateriReaderDialog(
    module: LearningModule,
    onOpenSchemes: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(module.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 21.sp) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(shape = RoundedCornerShape(8.dp), color = UnnesPurpleLight) {
                    Text(
                        text = "${module.category} • ${module.videoDuration ?: "Panduan Resmi"}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = UnnesPurpleDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(module.description, fontSize = 12.sp, color = Slate700, lineHeight = 17.sp)
                HorizontalDivider(color = Slate200)
                module.fullContent.forEach { (heading, body) ->
                    Text(heading, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = UnnesPurpleDark)
                    Text(body, fontSize = 12.sp, color = Slate800, lineHeight = 18.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
            ) {
                Text("Selesai Baca")
            }
        },
        dismissButton = {
            TextButton(onClick = onOpenSchemes) {
                Text("Lihat Skema", color = UnnesBlue, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun SchemeDetailCard(
    scheme: SchemeDetail,
    badgeBg: Color,
    badgeFg: Color,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(8.dp), color = badgeBg) {
                    Text(
                        text = scheme.code,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(shape = RoundedCornerShape(8.dp), color = Slate100) {
                    Text(
                        text = scheme.fundRange,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = Slate800,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = scheme.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Slate900)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = scheme.description, fontSize = 12.sp, color = Slate600, lineHeight = 16.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Target Luaran: ${scheme.outputTarget}",
                fontSize = 11.sp,
                color = UnnesBlue,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun SchemeDetailDialog(
    scheme: SchemeDetail,
    officialPdf: ProposalExample? = null,
    onOpenOfficialPdf: (ProposalExample) -> Unit = {},
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${scheme.code} — ${scheme.name}", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Kategori: ${scheme.category}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = UnnesPurpleDark)
                Text(scheme.description, fontSize = 13.sp, color = Slate700, lineHeight = 18.sp)
                Surface(shape = RoundedCornerShape(8.dp), color = Slate100, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Target Luaran Wajib:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate800)
                        Text(scheme.outputTarget, fontSize = 12.sp, color = Slate700)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Pendanaan / Penghargaan:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate800)
                        Text(scheme.fundRange, fontSize = 12.sp, color = UnnesBlue, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
            ) {
                Text("Tutup")
            }
        },
        dismissButton = officialPdf?.let { pdf ->
            {
                TextButton(onClick = { onOpenOfficialPdf(pdf) }) {
                    Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null, tint = DangerRed, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Baca Panduan PDF", color = UnnesPurpleDark, fontWeight = FontWeight.Bold)
                }
            }
        }
    )
}

@Composable
private fun ProposalReaderDialog(
    proposal: ProposalExample,
    onDownload: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(proposal.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 20.sp) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(shape = RoundedCornerShape(8.dp), color = UnnesGoldLight) {
                    Text(
                        text = "${proposal.schemeBadge} • ${proposal.achievementBadge}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate900,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text("Penyusun: ${proposal.authors}", fontSize = 11.sp, color = Slate500)
                Text(proposal.summary, fontSize = 12.sp, color = Slate700, lineHeight = 17.sp)
                HorizontalDivider(color = Slate200)
                proposal.sections.forEach { (heading, content) ->
                    Text(heading, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = UnnesPurpleDark)
                    Text(content, fontSize = 12.sp, color = Slate800, lineHeight = 17.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDownload,
                colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
            ) {
                Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Unduh PDF")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = Slate600)
            }
        }
    )
}
