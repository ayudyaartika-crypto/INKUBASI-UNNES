package com.example.data.repository

import com.example.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AppRepository {

    // Current Role
    private val _currentRole = MutableStateFlow(UserRole.MAHASISWA)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    // Mode: PKM vs LIDM
    private val _currentMode = MutableStateFlow(CompetitionMode.PKM)
    val currentMode: StateFlow<CompetitionMode> = _currentMode.asStateFlow()

    // Profiles
    private val _mahasiswaProfile = MutableStateFlow(MahasiswaProfile())
    val mahasiswaProfile: StateFlow<MahasiswaProfile> = _mahasiswaProfile.asStateFlow()

    private val _dosenProfile = MutableStateFlow(DosenProfile())
    val dosenProfile: StateFlow<DosenProfile> = _dosenProfile.asStateFlow()

    // Timelines (Complete PKM & LIDM)
    private val _timelineList = MutableStateFlow(
        listOf(
            TimelineItem("pkm-1", CompetitionMode.PKM, "Pendaftaran Akun SIMBelmawa", "1 Feb - 31 Mar 2026", "Pembukaan akun SIMBelmawa resmi untuk pengusul mahasiswa melalui operator kemahasiswaan UNNES.", "Selesai", reminderEnabled = false, isCompleted = true),
            TimelineItem("pkm-2", CompetitionMode.PKM, "Pengumuman Kuota & Review Internal UNNES", "15 April - 10 Mei 2026", "Penetapan kuota resmi per fakultas, unggah proposal internal ke SIPP UNNES, dan bimbingan terpusat.", "14 hari lagi", reminderEnabled = true, isCurrent = true),
            TimelineItem("pkm-3", CompetitionMode.PKM, "Validasi Format AI & Rekomendasi ACC Dosen", "11 Mei - 25 Mei 2026", "Pemeriksaan margin 4-3-3-3 cm, font TNR 12 pt, serta persetujuan akhir dosen pembimbing.", "29 hari lagi", reminderEnabled = true, isCompleted = false),
            TimelineItem("pkm-4", CompetitionMode.PKM, "Batas Akhir Unggah Proposal SIMBelmawa", "30 Mei 2026", "Batas akhir submit proposal final ke portal nasional SIMBelmawa Kemdikbudristek.", "34 hari lagi", reminderEnabled = true, isCompleted = false),
            TimelineItem("pkm-5", CompetitionMode.PKM, "Pengumuman Lolos Pendanaan Nasional", "15 Juli 2026", "Pengumuman tim penerima hibah pendanaan pelaksanaan PKM menuju PIMNAS.", "80 hari lagi", reminderEnabled = false, isCompleted = false),

            TimelineItem("lidm-1", CompetitionMode.LIDM, "Peluncuran & Seleksi Internal UNNES", "19 Mei - 19 Jul 2026", "Peluncuran LIDM VII (19 Mei), ToT juri internal (3–5 Jun), & seleksi internal UNNES (Klaster I maks 10 tim/divisi).", "Aktif", reminderEnabled = true, isCurrent = true),
            TimelineItem("lidm-2", CompetitionMode.LIDM, "Pendaftaran & Unggah Proposal Seleksi Nasional", "19 Mei - 19 Jul 2026", "Operator PT & tim mengunggah proposal PDF maks 8 MB dan tautan video proses ke portal kompetisicerdas.kemdiktisaintek.go.id.", "25 hari lagi", reminderEnabled = true, isCompleted = false),
            TimelineItem("lidm-3", CompetitionMode.LIDM, "Penjurian Seleksi Nasional & Pengumuman Finalis", "20 Jul - 18 Ags 2026", "Penjurian tahap nasional (20 Jul–13 Ags) dan pengumuman resmi tim finalis LIDM VII pada 18 Agustus 2026.", "55 hari lagi", reminderEnabled = true, isCompleted = false),
            TimelineItem("lidm-4", CompetitionMode.LIDM, "Penyelesaian Karya, HKI & Babak Final Luring", "19 Ags - 4 Nov 2026", "Penyempurnaan karya final, daftar ulang + bukti HKI (19–23 Okt), dan babak final luring 2–4 November 2026.", "90 hari lagi", reminderEnabled = true, isCompleted = false)
        )
    )
    val timelineList: StateFlow<List<TimelineItem>> = _timelineList.asStateFlow()

    // Announcements
    private val _announcements = MutableStateFlow(
        listOf(
            AnnouncementItem("anc-1", "Kuota Proposal PKM UNNES", "Dibuka hingga 30 Juni 2026", "Resmi UNNES", "Direktorat Kemahasiswaan UNNES membuka kuota pendanaan proposal internal bagi 150 tim terpilih."),
            AnnouncementItem("anc-2", "Sosialisasi Pedoman Teknis Belmawa", "18 Mei 2026", "Workshop", "Pelatihan penyusunan anggaran RAB dan kesesuaian format margin 4-3-3-3 cm bersama Reviewer Nasional."),
            AnnouncementItem("anc-3", "Jadwal Review Internal Tahap 1", "24 Mei 2026", "Bimbingan", "Unggah draft Bab 1-3 untuk ditinjau oleh dosen pembimbing sebelum batas unggah nasional.")
        )
    )
    val announcements: StateFlow<List<AnnouncementItem>> = _announcements.asStateFlow()

    // Team Candidates (Team Finder)
    private val _teamCandidates = MutableStateFlow(
        listOf(
            TeamCandidate("tc-1", "Artika Syntia Ayudya", "Teknologi Pendidikan", "2025", "UI/UX Design", isRecruited = true),
            TeamCandidate("tc-2", "Naufanida Adna Maghfira", "Pendidikan Bahasa Indonesia", "2024", "Penulisan Ilmiah", isRecruited = true),
            TeamCandidate("tc-3", "Afia Alya Qonita", "Teknik Informatika", "2025", "Mobile Developer", isRecruited = false),
            TeamCandidate("tc-4", "Bima Arya Prasetya", "Ilmu Komunikasi", "2024", "Pitching & Video", isRecruited = false),
            TeamCandidate("tc-5", "Siti Nurhaliza", "Manajemen Bisnis", "2025", "Analisis Keuangan & RAB", isRecruited = false),
            TeamCandidate("tc-6", "Fajar Dwi Nugroho", "Pendidikan IPA", "2024", "Riset & Metodologi", isRecruited = false)
        )
    )
    val teamCandidates: StateFlow<List<TeamCandidate>> = _teamCandidates.asStateFlow()

    // Lecturers Catalog
    private val _lecturers = MutableStateFlow(
        listOf(
            LecturerItem("dos-1", "Prof. Dr. Andi Pratama, M.Pd.", "0012345678", "FIPP", "Teknologi Pendidikan", listOf("Media Pembelajaran", "PKM-KC", "VDP LIDM"), kuotaTersisa = 2, kuotaMaks = 5, status = QuotaStatus.OPEN),
            LecturerItem("dos-2", "Dr. Tri Astuti, S.Pd., M.Pd.", "0023456789", "FIPP", "Kurikulum & Teknologi", listOf("PKM-PM", "Pengabdian Masyarakat", "IPDP LIDM"), kuotaTersisa = 1, kuotaMaks = 5, status = QuotaStatus.OPEN),
            LecturerItem("dos-3", "Dr. Hendra Kusuma, S.T., M.T.", "0034567890", "FT", "Teknik Informatika", listOf("PKM-PI", "AI & IoT", "ITDP LIDM"), kuotaTersisa = 0, kuotaMaks = 4, status = QuotaStatus.FULL),
            LecturerItem("dos-4", "Dra. Sri Wahyuni, M.Si.", "0045678901", "FMIPA", "Biologi", listOf("PKM-RE", "Riset Hayati"), kuotaTersisa = 3, kuotaMaks = 5, status = QuotaStatus.OPEN)
        )
    )
    val lecturers: StateFlow<List<LecturerItem>> = _lecturers.asStateFlow()

    // Guidance Requests (Permintaan Bimbingan)
    private val _guidanceRequests = MutableStateFlow(
        listOf(
            GuidanceRequest(
                id = "req-1",
                teamName = "Tim Inovasi Edukasi",
                scheme = "PKM-KC",
                proposalTitle = "Media Pembelajaran Interaktif Berbasis Augmented Reality untuk Siswa Sekolah Dasar",
                ideaDescription = "Pengembangan aplikasi AR 3D terintegrasi gamifikasi untuk materi IPA tata surya sekolah dasar di Semarang, guna meningkatkan pemahaman spasial siswa.",
                leaderName = "Haifa D.",
                members = listOf("Haifa D. (Ketua)", "Artika Syntia", "Naufanida", "Afia Qonita"),
                pdfFileName = "Mini_Proposal_Tim.pdf",
                pdfFileSize = "1.8 MB",
                lecturerId = "dos-1",
                lecturerName = "Prof. Dr. Andi Pratama, M.Pd.",
                status = RequestStatus.PENDING,
                timestamp = "5 mnt lalu"
            ),
            GuidanceRequest(
                id = "req-2",
                teamName = "Tim Smart Farming",
                scheme = "PKM-PI",
                proposalTitle = "Sistem Monitoring Nutrisi Hidroponik Otomatis Berbasis Internet of Things",
                ideaDescription = "Alat monitoring pH dan EC berbasis sensor ESP32 untuk kelompok tani binaan Gunungpati Semarang.",
                leaderName = "Rian Saputra",
                members = listOf("Rian Saputra", "Dian K.", "Farhan M."),
                pdfFileName = "Draft_PKMPI_SmartFarm.pdf",
                pdfFileSize = "2.1 MB",
                lecturerId = "dos-1",
                lecturerName = "Prof. Dr. Andi Pratama, M.Pd.",
                status = RequestStatus.PENDING,
                timestamp = "1 jam lalu"
            )
        )
    )
    val guidanceRequests: StateFlow<List<GuidanceRequest>> = _guidanceRequests.asStateFlow()

    // Active Teams
    private val _activeTeams = MutableStateFlow(
        listOf(
            ActiveMentoredTeam(
                id = "team-1",
                name = "Tim Kreatif 7",
                scheme = "PKM-KC",
                membersCount = 4,
                currentStage = 3,
                stageName = "Review Dosen Pembimbing",
                progressPercent = 60,
                statusBadge = "Perlu review",
                latestDraftName = "Proposal_PKM-KC-v2.pdf",
                latestDraftSize = "2,4 MB",
                latestDraftTime = "1 jam lalu",
                lecturerId = "dos-1",
                lecturerName = "Prof. Dr. Andi Pratama, M.Pd."
            ),
            ActiveMentoredTeam(
                id = "team-2",
                name = "Tim Mediaku",
                scheme = "LIDM Divisi VDP",
                membersCount = 3,
                currentStage = 2,
                stageName = "Draf Storyboard & Naskah",
                progressPercent = 40,
                statusBadge = "Dalam proses",
                latestDraftName = "Naskah_Video_Edukasi_v1.pdf",
                latestDraftSize = "1,5 MB",
                latestDraftTime = "Kemarin",
                lecturerId = "dos-1",
                lecturerName = "Prof. Dr. Andi Pratama, M.Pd."
            ),
            ActiveMentoredTeam(
                id = "team-3",
                name = "Tim Edulab",
                scheme = "PKM-PM",
                membersCount = 5,
                currentStage = 5,
                stageName = "Format Checking & Finalisasi",
                progressPercent = 95,
                statusBadge = "Siap ACC",
                latestDraftName = "Proposal_PKMPM_Final.pdf",
                latestDraftSize = "3,1 MB",
                latestDraftTime = "3 jam lalu",
                lecturerId = "dos-1",
                lecturerName = "Prof. Dr. Andi Pratama, M.Pd."
            )
        )
    )
    val activeTeams: StateFlow<List<ActiveMentoredTeam>> = _activeTeams.asStateFlow()

    // Connected Chat Channels (Shared between Mahasiswa & Dosen)
    private val _chatChannels = MutableStateFlow(
        listOf(
            ChatChannel(
                id = "ch-team-1",
                teamId = "team-1",
                teamName = "Tim Kreatif 7",
                scheme = "PKM-KC",
                membersCount = 4,
                lecturerId = "dos-1",
                lecturerName = "Prof. Dr. Andi Pratama, M.Pd.",
                lastMessage = "Bagus, saya cek catatan revisinya di menu Proyek.",
                lastTimestamp = "09:40",
                unreadCount = 1
            ),
            ChatChannel(
                id = "ch-team-2",
                teamId = "team-2",
                teamName = "Tim Mediaku",
                scheme = "LIDM Divisi VDP",
                membersCount = 3,
                lecturerId = "dos-1",
                lecturerName = "Prof. Dr. Andi Pratama, M.Pd.",
                lastMessage = "Terima kasih atas catatannya, Pak",
                lastTimestamp = "08:40",
                unreadCount = 0
            )
        )
    )
    val chatChannels: StateFlow<List<ChatChannel>> = _chatChannels.asStateFlow()

    // Chat Messages keyed by channelId
    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage("c-1", "ch-team-1", "Prof. Dr. Andi Pratama, M.Pd.", UserRole.DOSEN, "Selamat pagi tim. Silakan lengkapi draf Bab 3 mengenai alur integrasi Augmented Reality ya.", "09:15"),
            ChatMessage("c-2", "ch-team-1", "Haifa D.", UserRole.MAHASISWA, "Baik Bapak, draf revisi sudah kami selesaikan dan kami unggah ke sistem.", "09:34"),
            ChatMessage("c-3", "ch-team-1", "Prof. Dr. Andi Pratama, M.Pd.", UserRole.DOSEN, "Bagus, saya cek catatan revisinya di menu Proyek.", "09:40"),
            ChatMessage("c-4", "ch-team-2", "Tim Mediaku", UserRole.MAHASISWA, "Selamat pagi Pak, kami sudah mengunggah storyboard VDP LIDM.", "08:30"),
            ChatMessage("c-5", "ch-team-2", "Prof. Dr. Andi Pratama, M.Pd.", UserRole.DOSEN, "Sudah saya baca, pastikan durasi video 3-5 menit dengan resolusi 1080p.", "08:35"),
            ChatMessage("c-6", "ch-team-2", "Tim Mediaku", UserRole.MAHASISWA, "Terima kasih atas catatannya, Pak", "08:40")
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    // Milestone Stages with Sub-tasks
    private val _milestones = MutableStateFlow(
        listOf(
            MilestoneStage(
                step = 1,
                title = "Pembentukan ide & pemilihan skema",
                description = "Identifikasi masalah nyata dan pencocokan 8 skema PKM / 5 divisi LIDM.",
                isDone = true,
                isCurrent = false,
                subTasks = listOf(
                    MilestoneSubTask("ms-1-1", "Observasi masalah mitra / lingkungan", true),
                    MilestoneSubTask("ms-1-2", "Rekrut anggota tim lintas jurusan (3-5 orang)", true),
                    MilestoneSubTask("ms-1-3", "Menentukan skema (PKM-KC) / divisi LIDM", true)
                )
            ),
            MilestoneStage(
                step = 2,
                title = "Draf mini proposal internal",
                description = "Penyusunan latar belakang, solusi inovasi, dan pengajuan ke dosen pembimbing.",
                isDone = true,
                isCurrent = false,
                subTasks = listOf(
                    MilestoneSubTask("ms-2-1", "Menulis ringkasan gagasan & urgensi", true),
                    MilestoneSubTask("ms-2-2", "Mengajukan bimbingan ke Dosen Pembimbing UNNES", true)
                )
            ),
            MilestoneStage(
                step = 3,
                title = "Review & bimbingan dosen",
                description = "Diskusi interaktif di Ruang Bimbingan, revisi substansi, dan catatan koreksi dosen.",
                isDone = false,
                isCurrent = true,
                subTasks = listOf(
                    MilestoneSubTask("ms-3-1", "Konsultasi metodologi & kebaruan karya", true),
                    MilestoneSubTask("ms-3-2", "Perbaikan catatan revisi Bab 1 & Bab 2", false),
                    MilestoneSubTask("ms-3-3", "Validasi jadwal kegiatan & target luaran", false)
                )
            ),
            MilestoneStage(
                step = 4,
                title = "Proposal lengkap (Bab 1 sampai 4)",
                description = "Kelengkapan RAB (4 pos belanja Belmawa), daftar pustaka, dan lampiran biodata.",
                isDone = false,
                isCurrent = false,
                subTasks = listOf(
                    MilestoneSubTask("ms-4-1", "Finalisasi Bab 3 Metode & Bab 4 Anggaran RAB", false),
                    MilestoneSubTask("ms-4-2", "Kelengkapan TTD biodata ketua, anggota, & dosen", false)
                )
            ),
            MilestoneStage(
                step = 5,
                title = "Scan AI & format checking",
                description = "Validasi margin 4-3-3-3, font TNR 12 pt, ACC Dosen, & unggah ke SIPP/SIMBelmawa.",
                isDone = false,
                isCurrent = false,
                subTasks = listOf(
                    MilestoneSubTask("ms-5-1", "Lolos 100% AI Compliance Checker", false),
                    MilestoneSubTask("ms-5-2", "Mendapatkan Rekomendasi ACC Dosen ke SIPP UNNES", false),
                    MilestoneSubTask("ms-5-3", "Unggah final ke SIMBelmawa / Portal LIDM", false)
                )
            )
        )
    )
    val milestones: StateFlow<List<MilestoneStage>> = _milestones.asStateFlow()

    // Draft Proposals Repository (for Profil & Proyek Saya)
    private val _draftProposals = MutableStateFlow(
        listOf(
            DraftProposalItem("dr-1", "Proposal_PKM-KC-v2.pdf", "2.4 MB", "PKM-KC", "Versi 2.0", "1 jam lalu", "Lolos 8/8 Parameter AI"),
            DraftProposalItem("dr-2", "Mini_Proposal_Tim_Inovasi.pdf", "1.8 MB", "PKM-KC", "Versi 1.0 (Mini Proposal)", "2 hari lalu", "Disetujui untuk Bimbingan")
        )
    )
    val draftProposals: StateFlow<List<DraftProposalItem>> = _draftProposals.asStateFlow()

    // Review Notes from Lecturer
    private val _reviewNotes = MutableStateFlow(
        listOf(
            ReviewNote("rn-1", "team-1", "Bab 1: Pendahuluan", "Rumusan masalah sudah tajam. Tambahkan data statistik relevan dari Kemendikbudristek untuk memperkuat urgensi.", ReviewStatus.NEEDS_REVISION, "Kemarin 14:20"),
            ReviewNote("rn-2", "team-1", "Bab 2: Tinjauan Pustaka", "Kajian literatur AR interaktif sudah komprehensif dan mutakhir dalam 5 tahun terakhir.", ReviewStatus.APPROVED, "Kemarin 14:25")
        )
    )
    val reviewNotes: StateFlow<List<ReviewNote>> = _reviewNotes.asStateFlow()

    // AI Compliance Checklist Items
    private val _complianceItems = MutableStateFlow(
        listOf(
            AIComplianceItem("ai-1", "Margin Halaman", "Kiri 4 cm, Atas 3 cm, Kanan 3 cm, Bawah 3 cm", "4 - 3 - 3 - 3 cm", true, "Sesuai pedoman baku Belmawa"),
            AIComplianceItem("ai-2", "Jenis & Ukuran Font", "Times New Roman, 12 pt", "Times New Roman 12 pt", true, "Konsisten di seluruh badan naskah"),
            AIComplianceItem("ai-3", "Spasi Paragraf", "1.15 spasi, rata kanan-kiri (Justified)", "1.15 spasi justified", true, "Format paragraf rapi dan valid"),
            AIComplianceItem("ai-4", "Ukuran Kertas", "Standar ISO A4 (210 x 297 mm)", "A4 (210 x 297 mm)", true, "Orientasi portrait"),
            AIComplianceItem("ai-5", "Batas Halaman Utama", "Maksimal 10 Halaman (Daftar Isi s.d. Jadwal)", "9 Halaman", true, "Tidak melebihi batas regulasi"),
            AIComplianceItem("ai-6", "Sistematika Bab 1 - 4", "Bab 1 Pendahuluan, Bab 2 Gambaran Umum/Pustaka, Bab 3 Metode, Bab 4 Biaya & Jadwal", "Lengkap 4 Bab", true, "Struktur proposal valid 100%"),
            AIComplianceItem("ai-7", "Format Anggaran RAB", "Sesuai 4 pos belanja Belmawa (maks 80% bahan)", "Terperinci 4 pos", true, "RAB lolos kriteria kewajaran"),
            AIComplianceItem("ai-8", "Lembar Pengesahan", "Tanda tangan Ketua & Dosen Pembimbing UNNES", "Lengkap bertanda tangan", true, "Siap diajukan ke SIPP UNNES")
        )
    )
    val complianceItems: StateFlow<List<AIComplianceItem>> = _complianceItems.asStateFlow()

    // Learning Modules (Materi, Proposal, Roadmap) with detailed readable content
    private val _learningModules = MutableStateFlow(
        listOf(
            LearningModule(
                id = "lm-1",
                title = "Kunci Sukses Lolos Pendanaan PKM 2026",
                category = "Materi",
                subtitle = "Tips ideasi orisinil, kebaruan & lolos seleksi administrasi",
                description = "Panduan menemukan masalah nyata, merumuskan kebaruan inovasi, serta menghindari kesalahan fatal administrasi Belmawa.",
                videoDuration = "12 mnt • Bacaan",
                fullContent = listOf(
                    "1. Prinsip Dasar Ideasi PKM" to "Ide PKM terbaik berangkat dari masalah nyata yang terukur di lapangan (kesehatan, pendidikan, lingkungan, UMKM) lalu menawarkan solusi berbasis sains/teknologi yang unik dan belum banyak diterapkan.",
                    "2. Kriteria Penilaian Tahap 1 (Administrasi)" to "Pastikan seluruh tanda tangan lengkap, format kertas A4, margin 4-3-3-3 cm, font Times New Roman 12 pt, spasi 1.15, halaman inti tidak lebih dari 10 halaman, dan komposisi tim minimal terdiri dari 2 angkatan berbeda.",
                    "3. Kesalahan Umum yang Menyebabkan Gugur" to "Menganggarkan honorarium tim/pembimbing, membeli aset tetap (laptop/kamera/printer), salah menuliskan nama skema pada sampul, atau melewati batas akhir unggah SIMBelmawa."
                )
            ),
            LearningModule(
                id = "lm-2",
                title = "Teknik Menyusun Bab 1–3 Proposal Standar Belmawa",
                category = "Materi",
                subtitle = "Rumusan masalah tajam, kajian pustaka mutakhir & metode terstruktur",
                description = "Struktur penulisan ilmiah efektif agar gagasan mudah dipahami reviewer nasional dalam sekali baca.",
                videoDuration = "16 mnt • Bacaan",
                fullContent = listOf(
                    "Bab 1: Pendahuluan" to "Awali dengan data kuantitatif/fakta lapangan yang kuat, identifikasi celah masalah (gap analysis), lalu jelaskan urgensi serta target luaran wajib sesuai skema.",
                    "Bab 2: Tinjauan Pustaka / Gambaran Umum" to "Gunakan minimal 10–15 referensi ilmiah primer (jurnal terindeks 5 tahun terakhir) untuk riset/KC, atau profil mitra lengkap disertai peta lokasi dan potensi permasalahan untuk PKM-PM/PI.",
                    "Bab 3: Tahap Pelaksanaan / Metode" to "Sajikan diagram alir (flowchart) yang jelas, variabel pengamatan, indikator keberhasilan terukur, dan jadwal langkah kerja selama 4–5 bulan."
                )
            ),
            LearningModule(
                id = "lm-3",
                title = "Panduan Penyusunan RAB 4 Pos Belanja Belmawa",
                category = "Materi",
                subtitle = "Aturan pagu dana Rp6–8 juta (+PT maks Rp2 jt) & persentase RAB resmi",
                description = "Simulasi penyusunan Rencana Anggaran Biaya sesuai Panduan Umum PKM Belmawa 2026 agar lolos verifikasi kewajaran.",
                videoDuration = "10 mnt • Bacaan",
                fullContent = listOf(
                    "1. Komposisi 4 Pos Belanja Resmi 2026" to "• Belanja Bahan Habis Pakai (maksimal 60% dari total dana; disarankan dominan untuk kegiatan inti)\n• Sewa dan Jasa (maksimal 15%)\n• Perjalanan Lokal (maksimal 30%)\n• Lain-lain: publikasi, iklan medsos maks Rp500 rb, administrasi (maksimal 15%)",
                    "2. Item yang DILARANG di RAB" to "Honorarium ketua/anggota/dosen pendamping, konsumsi rapat tim, pembelian aset tetap/elektronik permanen (laptop, HP, printer, kamera), barang seharga >Rp1 juta per item, serta kuota internet >Rp100 rb/bulan."
                )
            ),
            LearningModule(
                id = "lm-4",
                title = "Panduan Resmi 5 Divisi LIDM VII Tahun 2026",
                category = "Materi",
                subtitle = "ITDP, IPDP, VDP, PDP, dan MDP — Ketentuan, GenAI ≤25% & HKI",
                description = "Ketentuan lengkap Kemendiktisaintek RI untuk 5 divisi LIDM VII 2026: syarat tim 3–4 mhs, similaritas maks 25%, transparansi AI, dan spesifikasi tiap divisi.",
                videoDuration = "15 mnt • Bacaan",
                fullContent = listOf(
                    "Divisi I — ITDP (Inovasi Teknologi Digital Pendidikan)" to "Teknologi Edutech berdampak & berintegritas (AI, Data Science, IoT, Blockchain). Proposal maks 8 MB (abstrak 150–200 kata) + Video proses YouTube 50% (seleksi) / 100% (final) MP4 720p maks 3 menit. Final: 10 mnt demo + 15 mnt tanya jawab.",
                    "Divisi II — IPDP (Inovasi Pembelajaran Digital Pendidikan)" to "Wajib bertumpu pada Kode IPDP (Tujuan, Peserta Didik, Materi, Strategi, Evaluasi), deep learning (pikir, hati, rasa, raga), dan 1 dari 7 Tema Karakter. Proposal maks 8 MB + Video proses 70%/100% maks 4 menit. Nilai final: 30% Seleksi + 70% Final.",
                    "Divisi III — VDP (Video Digital Pendidikan)" to "Video edukasi ESD/SDGs 3–5 menit (YouTube public 720p/1080p, watermark logo LIDM 2026 opacity 60% kanan atas), cuplikan pihak lain maks 10%, dan DILARANG memakai footage/aset gambar AI. Disertai Proposal maks 8 MB, Poster, & Dokumen Shooting.",
                    "Divisi IV — PDP (Poster Digital Pendidikan)" to "Poster portrait 4:5 (cetak final 80×100 cm CMYK 300 dpi) diunggah IG #LIDM2026 #PosterDigitalPendidikanLIDM. Wajib screenshot cek AI dari minimal 3 platform deteksi AI + video timelapse screen recording & kamera fisik menyorot monitor.",
                    "Divisi V — MDP (Microteaching Digital Pendidikan)" to "RPP/Modul Ajar alokasi 10 menit, Bahan Ajar, Media, LKPD, & Video Microteaching luring maks 10 menit (tanpa dipercepat, minimal 15 murid nyata non-avatar/animasi, watermark logo LIDM 2026 kanan atas). Bobot seleksi: 50% RPP + 50% Video."
                )
            ),
            LearningModule(
                id = "lm-5",
                title = "Strategi Pitching & Presentasi Finalis PIMNAS",
                category = "Materi",
                subtitle = "Menjawab pertanyaan juri & memamerkan luaran purwarupa",
                description = "Kiat menyusun slide presentasi 10 menit, demonstrasi produk langsung, dan menghadapi sesi tanya jawab dewan juri PIMNAS.",
                videoDuration = "14 mnt • Bacaan",
                fullContent = listOf(
                    "1. Struktur Slide Presentasi (Maks. 12 Slide)" to "Buka dengan Hook Masalah (1 menit), Solusi & Kebaruan (2 menit), Metode & Data Hasil Pelaksanaan (4 menit), Luaran & Dampak Keberlanjutan (2 menit), Kesimpulan (1 menit).",
                    "2. Tips Sesi Tanya Jawab Juri" to "Siapkan logbook aktivitas, bukti kuitansi anggaran, data hasil uji laboratorium/mitra, dan bagi peran jawaban sesuai kepakaran anggota tim."
                )
            ),
            LearningModule(
                id = "lm-6",
                title = "Bedah Proposal Emas PIMNAS 37 PKM-KC",
                category = "Proposal",
                subtitle = "Studi kasus tim UNNES peraih Medali Emas",
                description = "Tinjauan mendalam sistematika Bab 1 hingga Bab 4 yang dinilai sempurna oleh dewan juri PIMNAS.",
                downloadUrl = "Proposal_Emas_PIMNAS37_PKM_KC.pdf"
            ),
            LearningModule(
                id = "lm-7",
                title = "Kumpulan Proposal Lolos & Panduan PKM / LIDM 2026",
                category = "Proposal",
                subtitle = "Panduan PKM 2026, LIDM VII 2026, 5 Divisi, Operator PT & Proposal Lolos",
                description = "Akses 11 berkas PDF asli Buku Panduan PKM Belmawa 2026, Panduan LIDM VII 2026 beserta 5 divisinya, Operator PT, dan proposal lolos.",
                downloadUrl = "PKM-Panduan-Umum-2026.pdf"
            ),
            LearningModule(
                id = "lm-8",
                title = "Roadmap Step-by-Step Menuju SIMBelmawa & PIMNAS",
                category = "Roadmap",
                subtitle = "Alur tahapan persiapan, bimbingan dosen, s.d. upload nasional",
                description = "Petunjuk berurutan mulai dari ideasi, Team Finder, ACC dosen pembimbing di SIPP UNNES, hingga unggah ke SIMBelmawa.",
                videoDuration = "5 Tahapan"
            ),
            LearningModule(
                id = "lm-9",
                title = "Alur Kurasi & Babak Final Nasional LIDM",
                category = "Roadmap",
                subtitle = "Tahapan unggah karya 5 divisi hingga presentasi nasional",
                description = "Jadwal produksi karya digital, uji kelayakan pedagogis bersama dosen, penyisihan daring, dan final luring Puspresnas.",
                videoDuration = "4 Tahapan"
            )
        )
    )
    val learningModules: StateFlow<List<LearningModule>> = _learningModules.asStateFlow()

    val roadmapStages = listOf(
        RoadmapStageItem(
            step = 1,
            title = "Fase 1: Ideasi & Pembentukan Tim Lintas Jurusan",
            targetTime = "Minggu 1–2",
            description = "Identifikasi isu nyata berbasis data, tentukan 1 dari 8 skema PKM atau 5 Divisi LIDM, dan lengkapi komposisi tim lintas angkatan melalui Team Finder.",
            checklist = listOf(
                "Tentukan masalah utama & kebaruan solusi",
                "Rekrut 3–5 anggota lintas prodi/angkatan",
                "Pilih skema PKM atau Divisi LIDM (ITDP/IPDP/VDP/PDP/MDP)"
            )
        ),
        RoadmapStageItem(
            step = 2,
            title = "Fase 2: Pengajuan & Bimbingan Dosen Pembimbing",
            targetTime = "Minggu 3–4",
            description = "Susun mini proposal 2–3 halaman, kirim pengajuan melalui katalog Mentorship dengan template etika chat, dan mulai konsultasi di Ruang Diskusi.",
            checklist = listOf(
                "Ajukan mini proposal ke dosen sesuai bidang keahlian",
                "Diskusikan revisi Bab 1–3 di Ruang Diskusi",
                "Pastikan metode/spesifikasi karya disetujui dosen"
            )
        ),
        RoadmapStageItem(
            step = 3,
            title = "Fase 3: Penyusunan Proposal Lengkap & RAB",
            targetTime = "Minggu 5–6",
            description = "Lengkapi Bab 1–4 beserta RAB 4 pos belanja Belmawa, jadwal kegiatan, daftar pustaka 5 tahun terakhir, dan lembar biodata bertanda tangan.",
            checklist = listOf(
                "Susun Bab 1–4 maksimal 10 halaman inti",
                "Validasi proporsi RAB (min. 60% bahan habis pakai)",
                "Lengkapi surat kesediaan mitra (khusus PKM-PM/PI)"
            )
        ),
        RoadmapStageItem(
            step = 4,
            title = "Fase 4: AI Compliance Checker & ACC SIPP UNNES",
            targetTime = "Minggu 7",
            description = "Unggah draf dari penyimpanan perangkat di menu Proyek Saya, jalankan AI Compliance Checker (margin 4-3-3-3, TNR 12), dan dapatkan rekomendasi ACC dosen ke SIPP UNNES.",
            checklist = listOf(
                "Unggah PDF final ke Proyek Saya",
                "Pastikan lolos 8/8 parameter AI Compliance Checker",
                "Peroleh ACC Dosen untuk portal SIPP UNNES"
            )
        ),
        RoadmapStageItem(
            step = 5,
            title = "Fase 5: Unggah Nasional SIMBelmawa / Puspresnas",
            targetTime = "Minggu 8+",
            description = "Submit berkas final ke portal SIMBelmawa atau portal LIDM Puspresnas sebelum tenggat waktu, lanjutkan pelaksanaan program menuju PIMNAS / Final LIDM.",
            checklist = listOf(
                "Unggah proposal & lembar pengesahan ke SIMBelmawa",
                "Pantau pengumuman pendanaan & catat logbook",
                "Persiapan slide pitching menuju PIMNAS / Final LIDM"
            )
        )
    )

    // Downloadable Proposal Examples & Official Central Guidelines (Ketentuan Pusat)
    val proposalExamples = listOf(
        ProposalExample(
            id = "prop-7",
            title = "Buku Panduan Umum PKM Belmawa 2026 (Dokumen Resmi 35 Halaman)",
            fileName = "PKM-Panduan-Umum-2026.pdf",
            fileSize = "1.1 MB",
            category = "Ketentuan Pusat",
            schemeBadge = "Panduan Umum PKM 2026",
            achievementBadge = "Regulasi Resmi Kemendiktisaintek",
            year = "2026",
            authors = "Direktorat Pembelajaran dan Kemahasiswaan (Belmawa), Kemendiktisaintek RI",
            summary = "PDF asli Buku Panduan Umum PKM 2026 (35 hlm). Memuat skema pendanaan 8 bidang (Rp6–8 jt + dana PT maks Rp2 jt), 2 bidang insentif (Rp1,5 jt), 10 Tema Tematik PKM 2026, ketentuan uji similaritas maks 25%, penggunaan GenAI, batas unggah simbelmawa, dan rumus penilaian PKP2 menuju PIMNAS ke-39.",
            sections = listOf(
                "1. SKEMA & PAGU PENDANAAN PKM 2026" to "Skema Pendanaan 8 Bidang (PKM-RE, PKM-RSH, PKM-K, PKM-PM, PKM-PI, PKM-KC, PKM-KI, PKM-VGK) menerima dana Belmawa Rp6.000.000–Rp8.000.000 + dana pendamping PT maks Rp2.000.000 + instansi lain maks Rp1.000.000. Skema Insentif 2 Bidang (PKM-GFT & PKM-AI) memperoleh insentif Rp1.500.000.",
                "2. 10 TEMA TEMATIK PKM 2026" to "(1) Kemandirian Pangan, Energi & Air; (2) Kesehatan & Gizi; (3) Pencegahan Korupsi; (4) Pemberantasan Kemiskinan; (5) Pencegahan Narkoba; (6) Penguatan Pendidikan, Sains & Teknologi; (7) Kesetaraan Gender & Perlindungan Anak/Disabilitas; (8) Pelestarian Lingkungan & Mitigasi Bencana; (9) Pemerataan Ekonomi, UMKM & IKN; (10) Pelestarian Seni Budaya & Ekonomi Kreatif.",
                "3. ATURAN TIM, DOSEN & SIMILARITAS" to "Tim 3–5 mahasiswa aktif D3/D4/S1 terdaftar PDDikti (maks 1 proposal/mahasiswa, tidak merangkap PPK Ormawa/P2MW). Dosen pendamping wajib ber-NUPTK (maks 10 tim). Uji similaritas maks 25% (Turnitin/iThenticate) serta kepatuhan panduan GenAI (s.id/PanduanGenAI).",
                "4. UNGGAH SIMBELMAWA & PENILAIAN PKP2" to "Batas berkas di simbelmawa/pkm: proposal/laporan maks 5 MB; logbook maks 1 MB/kegiatan; kuitansi maks 1 MB/transaksi. Luaran wajib mencakup akun media sosial (ads maks Rp500.000). Rumus Nilai Akhir PKP2 menuju PIMNAS ke-39: NA = 0,3*NP + 0,2*NLK + 0,5*NM."
            ),
            assetPath = "pkm_docs/PKM-Panduan-Umum-2026.pdf"
        ),
        ProposalExample(
            id = "prop-pkm-pm-2026",
            title = "Buku Panduan PKM Pengabdian Kepada Masyarakat (PKM-PM) 2026 (39 Hlm)",
            fileName = "PKM-PM-2026.pdf",
            fileSize = "1.2 MB",
            category = "Ketentuan Pusat",
            schemeBadge = "Panduan PKM-PM 2026",
            achievementBadge = "Pedoman Skema PKM-PM Belmawa",
            year = "2026",
            authors = "Direktorat Pembelajaran dan Kemahasiswaan (Belmawa), Kemendiktisaintek RI",
            summary = "PDF asli Panduan PKM-PM 2026 (39 hlm). Mengatur syarat mitra non-profit (PKK, sekolah, karang taruna non-usaha, panti), jarak maks 200 km, pelaksanaan luring penuh, format penamaan file, sistematika 10 halaman inti, Daftar Pustaka Harvard Style, serta luaran Buku Pedoman Mitra.",
            sections = listOf(
                "1. KRITERIA MITRA & PELAKSANAAN" to "Mitra WAJIB non-profit (bukan UMKM/Poktan/unit berorientasi laba), disarankan 10–15 partisipan aktif dengan jarak lokasi maks 200 km dari kampus (dibuktikan peta Google Maps). Seluruh kegiatan dilaksanakan secara luring penuh dalam kurun 3–4 bulan.",
                "2. TATA TULIS & PENAMAAN BERKAS" to "Penamaan berkas: namaketua_namaPT_PKM-PM.pdf. Tanpa halaman sampul dan pengesahan pada PDF (diisi langsung di simbelmawa/pkm). Ukuran A4, margin kiri 4 cm, atas/kanan/bawah 3 cm, Times New Roman 12 pt, spasi 1,15, rata kiri-kanan. Bagian inti (Bab 1–Daftar Pustaka) maks 10 halaman.",
                "3. ATURAN RAB & DAFTAR PUSTAKA" to "Komposisi anggaran: Belanja Bahan maks 60%, Sewa maks 15%, Perjalanan lokal maks 30%, Lain-lain maks 15% (dilarang honorarium, beli laptop/HP/printer/kamera, item >Rp1 jt, atau kuota >Rp100 rb/bln). Daftar pustaka wajib Harvard Style tanpa menyingkat 'et al.' atau 'dkk'.",
                "4. LUARAN WAJIB & IKLAN MEDSOS" to "Luaran wajib: Laporan Kemajuan, Laporan Akhir, Buku Pedoman Mitra (SOP/manual operasional), dan Akun Media Sosial (iklan serentak 23 Mei, 20 Juni, 8 Agustus 2026 pukul 12.00 WIB dengan tagar #pkm #pkm2026 #pkmpendanaan2026)."
            ),
            assetPath = "pkm_docs/PKM-PM-2026.pdf"
        ),
        ProposalExample(
            id = "prop-pkm-kc-2026",
            title = "Buku Panduan PKM Karsa Cipta (PKM-KC) 2026 (39 Hlm)",
            fileName = "PKM-KC-2026.pdf",
            fileSize = "1.3 MB",
            category = "Ketentuan Pusat",
            schemeBadge = "Panduan PKM-KC 2026",
            achievementBadge = "Pedoman Skema PKM-KC Belmawa",
            year = "2026",
            authors = "Direktorat Pembelajaran dan Kemahasiswaan (Belmawa), Kemendiktisaintek RI",
            summary = "PDF asli Panduan PKM-KC 2026 (39 hlm). Menjelaskan karakteristik karya karsa & nalar minimal skala prototipe siap uji coba, alur Fase Inspirasi–Konstruksi–Implementasi, format Bab 1–4 maks 10 halaman inti, Lampiran 5 Gambaran Teknologi, dan Lampiran 6 Uji Similaritas.",
            sections = listOf(
                "1. KONSEP KARSA CIPTA & FASE IDEASI" to "PKM-KC mendorong mahasiswa menciptakan karya konstruktif berbasis karsa dan nalar (bukan sekadar memakai produk yang sudah ada) hingga minimal berwujud prototipe fungsional siap uji coba melalui Fase Inspirasi, Fase Konstruksi, dan Fase Implementasi.",
                "2. FORMAT PENULISAN & PENAMAAN BERKAS" to "Penamaan berkas: namaketua_namaPT_PKM-KC.pdf. Format A4, margin 4-3-3-3 cm, Times New Roman 12 pt, spasi 1,15. Bagian inti Bab 1 Pendahuluan, Bab 2 Tinjauan Pustaka, Bab 3 Tahap Pelaksanaan, Bab 4 Biaya & Jadwal (3–4 bulan), dan Daftar Pustaka Harvard Style maksimal 10 halaman.",
                "3. LAMPIRAN KHUSUS PKM-KC" to "Selain biodata, justifikasi anggaran, dan surat pernyataan ketua, PKM-KC wajib melampirkan Lampiran 5 (Gambaran Teknologi yang akan Dikembangkan) dan Lampiran 6 (Hasil Uji Similaritas dengan tingkat kemiripan maksimal 25%).",
                "4. LUARAN WAJIB PKM-KC 2026" to "Laporan Kemajuan, Laporan Akhir, Prototipe/Produk Fungsional (beserta konsep video prototipe untuk PKP2/akhir), dan Akun Media Sosial."
            ),
            assetPath = "pkm_docs/PKM-KC-2026.pdf"
        ),
        ProposalExample(
            id = "prop-8",
            title = "Buku Panduan Resmi LIDM VII Tahun 2026 — Kemendiktisaintek (78 Hlm)",
            fileName = "Panduan-LIDM-VII-2026.pdf",
            fileSize = "2.0 MB",
            category = "Ketentuan Pusat",
            schemeBadge = "Panduan Umum LIDM 2026",
            achievementBadge = "Regulasi Resmi Belmawa (78 Hlm)",
            year = "2026",
            authors = "Direktorat Pembelajaran dan Kemahasiswaan (Belmawa), Kemendiktisaintek RI",
            summary = "PDF asli Panduan LIDM VII Tahun 2026 (78 hlm). Tema: 'Literasi Digital Terbina, Talenta Indonesia Berdampak Nyata'. Mengatur jadwal Mei–Nov 2026, klasterisasi PT (UNNES Klaster I maks 10 tim/divisi), syarat tim 3–4 mhs, batas GenAI ≤25%, HKI finalis, serta rincian 5 divisi.",
            sections = listOf(
                "1. JADWAL & KLASTERISASI PT 2026" to "Peluncuran 19 Mei 2026; Pendaftaran & Seleksi Internal/Nasional 19 Mei–19 Jul 2026; Penjurian Nasional 20 Jul–13 Ags; Pengumuman Finalis 18 Ags; Daftar Ulang Final 19–23 Okt; Final Luring 2–4 Nov 2026 di portal kompetisicerdas.kemdiktisaintek.go.id. UNNES masuk Klaster I (maks 10 tim/divisi).",
                "2. ATURAN TIM, DOSEN & KEASLIAN" to "Tim 3–4 mahasiswa aktif S1/D4/D3 terdaftar PD-DIKTI (maks 2 tim/mhs, ketua maks 1 tim). Dosen pendamping ber-NUPTK (maks 5 tim total). Uji similaritas Turnitin/iThenticate maks 25% & penggunaan GenAI maks 25% + Surat Pernyataan Transparansi AI (Lampiran 5c). Finalis wajib melampirkan Bukti/Sertifikat HKI DJKI.",
                "3. SKALA PENILAIAN & 5 DIVISI RESMI" to "Skala nilai juri: 1, 2, 3, 5, 6, 7 (tanpa nilai 4; rentang 100–700). Meliputi Divisi I ITDP, Divisi II IPDP, Divisi III VDP, Divisi IV PDP, dan Divisi V MDP."
            ),
            assetPath = "pkm_docs/Panduan-LIDM-VII-2026.pdf"
        ),
        ProposalExample(
            id = "prop-lidm-itdp-2026",
            title = "Panduan Divisi I LIDM VII 2026 — Inovasi Teknologi Digital Pendidikan (ITDP) (14 Hlm)",
            fileName = "01-ITDP-LIDM-2026.pdf",
            fileSize = "1.5 MB",
            category = "Ketentuan Pusat",
            schemeBadge = "LIDM 2026 - Divisi ITDP",
            achievementBadge = "Sosialisasi Resmi Belmawa (14 Hlm)",
            year = "2026",
            authors = "Tim Teknis Divisi I ITDP — Dit. Belmawa Kemendiktisaintek RI",
            summary = "PDF asli panduan sosialisasi Divisi I ITDP LIDM VII 2026 (14 hlm). Subtema: 'Teknologi Digital untuk Ekosistem Pendidikan Berdampak dan Berintegritas'. Mengatur ruang lingkup edutech makro/mikro, proposal maks 8 MB, video proses 50%/100% ≤3 menit, dan format final 25 menit.",
            sections = listOf(
                "1. SUBTEMA & RUANG LINGKUP ITDP" to "Teknologi Digital untuk Ekosistem Pendidikan Berdampak dan Berintegritas. Fokus pada inovasi Edutech berbasis AI, Data Science, IoT, Blockchain, dll., baik skala Makro (manajemen/administrasi pendidikan) maupun Mikro (pembelajaran klasikal).",
                "2. KETENTUAN BERKAS & VIDEO PROSES" to "Format file: LIDM 2026 – ITDP – Kode PT – Nama Tim – Proposal.pdf (maks 8 MB, abstrak 150–200 kata). Video proses YouTube minimal progres 50% saat seleksi nasional dan 100% saat final, format MP4 720p durasi maks 3 menit (di luar intro & subtitle).",
                "3. PENILAIAN TAHAP FINAL" to "Durasi final 25 menit per tim (10 menit presentasi + demo langsung, 15 menit tanya jawab). Nilai final ITDP diambil 100% dari performa Tahap Final."
            ),
            assetPath = "pkm_docs/01-ITDP-LIDM-2026.pdf"
        ),
        ProposalExample(
            id = "prop-lidm-ipdp-2026",
            title = "Panduan Divisi II LIDM VII 2026 — Inovasi Pembelajaran Digital Pendidikan (IPDP) (16 Hlm)",
            fileName = "02-IPDP-LIDM-2026.pdf",
            fileSize = "2.1 MB",
            category = "Ketentuan Pusat",
            schemeBadge = "LIDM 2026 - Divisi IPDP",
            achievementBadge = "Sosialisasi Resmi Belmawa (16 Hlm)",
            year = "2026",
            authors = "Tim Teknis Divisi II IPDP — Dit. Belmawa Kemendiktisaintek RI",
            summary = "PDF asli panduan sosialisasi Divisi II IPDP LIDM VII 2026 (16 hlm). Subtema: 'Pembelajaran Digital Berdampak, Membangun Karakter, Mengatasi Tantangan Bangsa'. Mengatur Kode IPDP, deep learning, 7 Tema Karakter, dan video proses 70%/100% maks 4 menit.",
            sections = listOf(
                "1. KODE IPDP & 7 TEMA KARAKTER" to "Karya wajib berlandaskan Kode IPDP (Tujuan, Peserta Didik, Materi, Strategi, Evaluasi), pendekatan deep learning (pikir, hati, rasa, raga), dan 1 dari 7 Tema Penanaman Karakter (Lingkungan, Sosial, Kesehatan Mental/Anti-Perundungan, Kesiapsiagaan Bencana, Literasi Digital & Etika Medsos, Kewirausahaan Sosial & Finansial, Pola Hidup Sehat & Gizi).",
                "2. BERKAS PROPOSAL & VIDEO PROSES" to "Proposal PDF maks 8 MB (LIDM 2026 – Kode PT – Divisi IPDP – Nama Tim – Proposal.pdf). Video YouTube progres minimal 70% pada seleksi nasional & 100% saat final (MP4 720p maks 4 menit di luar intro & subtitle).",
                "3. BOBOT NILAI AKHIR" to "Nilai Akhir Babak Final IPDP merupakan gabungan 30% Nilai Seleksi Nasional + 70% Nilai Babak Final."
            ),
            assetPath = "pkm_docs/02-IPDP-LIDM-2026.pdf"
        ),
        ProposalExample(
            id = "prop-lidm-vdp-2026",
            title = "Panduan Divisi III LIDM VII 2026 — Video Digital Pendidikan (VDP) (11 Hlm)",
            fileName = "03-VDP-LIDM-2026.pdf",
            fileSize = "2.6 MB",
            category = "Ketentuan Pusat",
            schemeBadge = "LIDM 2026 - Divisi VDP",
            achievementBadge = "Sosialisasi Resmi Belmawa (11 Hlm)",
            year = "2026",
            authors = "Tim Teknis Divisi III VDP — Dit. Belmawa Kemendiktisaintek RI",
            summary = "PDF asli panduan sosialisasi Divisi III VDP LIDM VII 2026 (11 hlm). Subtema: 'Kreasi Video Digital sebagai Media Edukasi untuk Mewujudkan Masa Depan Berkelanjutan'. Mengatur durasi video 3–5 menit, larangan mutlak aset gambar/footage AI, watermark, & dokumen shooting.",
            sections = listOf(
                "1. SPESIFIKASI VIDEO & WATERMARK" to "Lingkup Education for Sustainable Development (ESD) / SDGs. Durasi inti 3–5 menit (tidak termasuk opening countdown & credit), resolusi 720p/1080p diunggah YouTube public dengan watermark logo LIDM 2026 opacity 60% di pojok kanan atas.",
                "2. LARANGAN ASET AI & HAK CIPTA" to "Divisi VDP DILARANG menggunakan footage/aset gambar AI generatif. Cuplikan pihak lain maksimal 10% dari total durasi dan wajib mencantumkan sumber (courtesy).",
                "3. KELENGKAPAN BERKAS & FINAL" to "Proposal PDF maks 8 MB dilengkapi Poster Video dan Dokumen Shooting (Sinopsis, Treatment, Storyboard, Naskah). Nilai Final VDP diambil 100% dari Tahap Final."
            ),
            assetPath = "pkm_docs/03-VDP-LIDM-2026.pdf"
        ),
        ProposalExample(
            id = "prop-lidm-pdp-2026",
            title = "Panduan Divisi IV LIDM VII 2026 — Poster Digital Pendidikan (PDP) (27 Hlm)",
            fileName = "04-PDP-LIDM-2026.pdf",
            fileSize = "5.9 MB",
            category = "Ketentuan Pusat",
            schemeBadge = "LIDM 2026 - Divisi PDP",
            achievementBadge = "Sosialisasi Resmi Belmawa (27 Hlm)",
            year = "2026",
            authors = "Tim Teknis Divisi IV PDP — Dit. Belmawa Kemendiktisaintek RI",
            summary = "PDF asli panduan sosialisasi Divisi IV PDP LIDM VII 2026 (27 hlm). Subtema: 'Visual Digital Menggerakkan Aksi, Literasi Berdampak Membangun Negeri'. Memuat aturan rasio 4:5 (80×100 cm 300 dpi), 3 platform cek AI, timelapse layar+kamera fisik, & tagar IG.",
            sections = listOf(
                "1. 3 PILAR TEMA & FORMAT POSTER" to "Pilar: (1) Akselerasi Literasi Pendidikan & Keuangan; (2) Ketahanan Sosial & Lingkungan; (3) Kedaulatan Pangan & Gizi. Poster portrait rasio 4:5 (cetak final 80×100 cm, CMYK, min 300 dpi). Logo Kemdiktisaintek + Diktisaintek Berdampak + Indonesia Emas 2045 di kiri atas; logo LIDM & PT di kanan atas. Unggah Instagram #LIDM2026 #PosterDigitalPendidikanLIDM.",
                "2. VERIFIKASI AUTENTISITAS WAJIB" to "Wajib melampirkan screenshot hasil cek AI dari minimal 3 platform berbeda (Hive Moderation, Was It AI, Is It AI, Fake Image Detector) DAN video timelapse kombinasi screen recording + kamera fisik menyorot monitor yang diunggah ke YouTube.",
                "3. SISTEMATIKA PROPOSAL & BOBOT FINAL" to "Sitasi proposal wajib Vancouver style dan menyertakan Rencana Tindak Lanjut (RTL) kampanye nyata. Nilai Akhir = 30% Seleksi Nasional + 70% Babak Final (pameran + 10 mnt orasi & video + 15 mnt tanya jawab)."
            ),
            assetPath = "pkm_docs/04-PDP-LIDM-2026.pdf"
        ),
        ProposalExample(
            id = "prop-lidm-mdp-2026",
            title = "Panduan Divisi V LIDM VII 2026 — Microteaching Digital Pendidikan (MDP) (15 Hlm)",
            fileName = "05-MDP-LIDM-2026.pdf",
            fileSize = "2.9 MB",
            category = "Ketentuan Pusat",
            schemeBadge = "LIDM 2026 - Divisi MDP",
            achievementBadge = "Sosialisasi Resmi Belmawa (15 Hlm)",
            year = "2026",
            authors = "Tim Teknis Divisi V MDP — Dit. Belmawa Kemendiktisaintek RI",
            summary = "PDF asli panduan sosialisasi Divisi V MDP LIDM VII 2026 (15 hlm). Subtema: 'Pengajaran Mikro Berbasis Digitalisasi yang Maju dan Berdampak'. Mengatur perangkat ajar 10 menit, video luring min 15 murid nyata, serta bobot penilaian 50% RPP + 50% Video.",
            sections = listOf(
                "1. PERANGKAT PEMBELAJARAN WAJIB" to "Dokumen lengkap berisi Cover, Lembar Pengesahan, RPP/Modul Ajar dengan alokasi waktu tepat 10 menit, Bahan Ajar, Media Pembelajaran Digital, dan LKPD.",
                "2. KETENTUAN VIDEO MICROTEACHING" to "Video praktik mengajar luring berdurasi maksimal 10 menit (tidak boleh dipercepat/speed-up), menghadirkan minimal 15 murid nyata (bukan avatar/animasi/rekayasa), dan wajib membubuhkan watermark logo LIDM 2026 di kanan atas.",
                "3. BOBOT SELEKSI NASIONAL & FINAL" to "Seleksi Nasional: 50% RPP/Modul Ajar + 50% Video Microteaching. Nilai Akhir Babak Final: 30% Nilai Seleksi Nasional + 70% Nilai Babak Final (presentasi luring maks 10 menit)."
            ),
            assetPath = "pkm_docs/05-MDP-LIDM-2026.pdf"
        ),
        ProposalExample(
            id = "prop-lidm-op-2026",
            title = "Panduan Aplikasi Operator Perguruan Tinggi LIDM 2026 — Belmawa (14 Hlm)",
            fileName = "Panduan-Operator-LIDM-2026.pdf",
            fileSize = "1.9 MB",
            category = "Ketentuan Pusat",
            schemeBadge = "Operator PT LIDM 2026",
            achievementBadge = "Panduan Portal Kompetisi Cerdas",
            year = "2026",
            authors = "Direktorat Pembelajaran dan Kemahasiswaan (Belmawa), Kemendiktisaintek RI",
            summary = "PDF asli panduan operasional operator perguruan tinggi pada portal kompetisicerdas.kemdiktisaintek.go.id (14 hlm). Menjelaskan alur registrasi operator PT, verifikasi Belmawa, pendaftaran tim lomba, pengisian manajer tim & pembimbing, serta pengesahan.",
            sections = listOf(
                "1. PORTAL & REGISTRASI OPERATOR PT" to "Operator perguruan tinggi mengakses https://kompetisicerdas.kemdiktisaintek.go.id untuk melakukan registrasi akun operator PT dan menunggu verifikasi resmi dari Belmawa.",
                "2. PENDAFTARAN TIM & PENGESAHAN" to "Melalui dashboard operator, PT menambahkan Tim Lomba per divisi sesuai kuota klaster, menginput data ketua/anggota, manajer tim, dosen pendamping ber-NUPTK, serta mengunggah lembar pengesahan resmi PT."
            ),
            assetPath = "pkm_docs/Panduan-Operator-LIDM-2026.pdf"
        ),
        ProposalExample(
            id = "prop-real-pm-1",
            title = "Pelatihan Pengolahan Ampas Tahu Sebagai Produk Pangan Kerupuk Dengan Ibu-Ibu PKK Kemanggisan Jakarta Barat",
            fileName = "Proposal_Lolos_PKM_PM_Ampas_Tahu_PKK_Kemanggisan.pdf",
            fileSize = "1.7 MB",
            category = "Proposal PIMNAS",
            schemeBadge = "PKM-PM (Proposal Asli)",
            achievementBadge = "Proposal Lolos Pendanaan PKM-PM",
            year = "2023",
            authors = "Mardiana Lestari, Sisca Nur Adilla, Muhamad Azhari Effendi (Pendamping: Angela Dirman, SE, M.Ak.) — Univ. Mercu Buana",
            summary = "Berkas PDF asli proposal PKM-PM lengkap (22 halaman) yang lolos didanai. Memuat Bab 1–4, rincian anggaran RAB Rp8.331.000, jadwal kegiatan 4 bulan, daftar pustaka, biodata bertanda tangan basah, surat pernyataan bermeterai, kesediaan mitra PKK, dan peta Google Maps.",
            sections = listOf(
                "BAB 1. PENDAHULUAN" to "Limbah industri tahu di kawasan Palmerah menghasilkan ±2,5 kuintal ampas tahu per hari yang umumnya dijual murah Rp15.000/karung, padahal mengandung protein tinggi (14,6%) dan serat (28,4%). Program ini melatih Ibu-Ibu PKK Kemanggisan mengolah ampas tahu menjadi produk kerupuk bernilai gizi.",
                "BAB 2. GAMBARAN UMUM MASYARAKAT MITRA" to "Mitra sasaran adalah 10 Ibu-Ibu PKK Kemanggisan Jakarta Barat (Ketua: Ibu Tuti Alawiyah, Jl. H. Saili Kemanggisan, jarak 9,8 km dari kampus). Mitra merupakan komunitas non-profit yang membutuhkan keterampilan pengolahan pangan ekonomis.",
                "BAB 3. TAHAP PELAKSANAAN" to "Formulasi kerupuk: 500 g ampas tahu dikukus 30 menit + 250 g tepung tapioka + bawang putih, garam, merica; dikukus 1 jam, diiris tipis, dikeringkan 3–5 hari, dan digoreng pada suhu 170°C. Pelaksanaan meliputi sosialisasi, uji coba, praktik langsung, pendampingan pengemasan, dan evaluasi.",
                "BAB 4. BIAYA, JADWAL & LAMPIRAN" to "RAB total Rp8.331.000 (Belmawa Rp6.942.500 + PT Rp1.388.500) terdiri atas bahan habis pakai Rp5.450.500, sewa jasa Rp1.775.000, perjalanan lokal Rp270.000, dan lain-lain Rp647.000 untuk jadwal 4 bulan, dilengkapi Lampiran 1–6 resmi."
            ),
            assetPath = "pkm_docs/Proposal_PKM_PM_Ampas_Tahu_PKK_Kemanggisan.pdf"
        ),
        ProposalExample(
            id = "prop-1",
            title = "AR-Solaris: Media Pembelajaran Tata Surya Berbasis Augmented Reality untuk Siswa SD",
            fileName = "Proposal_Emas_PIMNAS37_PKM_KC.pdf",
            fileSize = "2.4 MB",
            category = "Proposal PIMNAS",
            schemeBadge = "PKM-KC",
            achievementBadge = "Medali Emas PIMNAS Ke-37 UNNES",
            year = "2024",
            authors = "Tim Inovasi Edukasi FIPP & FT UNNES",
            summary = "Contoh proposal lengkap Karsa Cipta peraih Medali Emas PIMNAS Ke-37. Memuat perumusan masalah literasi sains, desain arsitektur AR 3D berbasis markerless, serta Rencana Anggaran Biaya (RAB) sesuai pagu Belmawa.",
            sections = listOf(
                "BAB 1. PENDAHULUAN" to "Pemahaman konsep astronomi dan tata surya pada siswa sekolah dasar sering terhambat karena media pembelajaran masih bersifat 2D statis. AR-Solaris hadir sebagai purwarupa aplikasi pembelajaran berbasis Augmented Reality 3D interaktif yang memungkinkan siswa memvisualisasikan rotasi dan revolusi planet secara nyata.",
                "BAB 2. TINJAUAN PUSTAKA" to "Kajian menggunakan model pengembangan multimedia interaktif ADDIE (Analyze, Design, Develop, Implement, Evaluate) yang dipadukan dengan teknologi Unity 3D dan ARCore SDK untuk performa ringan pada perangkat Android kelas menengah.",
                "BAB 3. TAHAP PELAKSANAAN" to "Tahap pelaksanaan meliputi studi kebutuhan guru SD, pemodelan aset 3D planet, integrasi kuis gamifikasi, uji validasi ahli media dan materi, serta uji coba terbatas di SD Negeri Sekaran Semarang.",
                "BAB 4. BIAYA & JADWAL KEGIATAN" to "Total anggaran disusun sesuai ketentuan Belmawa: Belanja Bahan Habis Pakai (60%), Sewa Jasa & Hosting (15%), Perjalanan Lokal (15%), serta Lain-lain/Publikasi (10%)."
            )
        ),
        ProposalExample(
            id = "prop-2",
            title = "Lentera Isyarat: Pendampingan Literasi Digital Inklusif bagi Komunitas Tunarungu Semarang",
            fileName = "Proposal_Lolos_PIMNAS_PKM_PM.pdf",
            fileSize = "1.9 MB",
            category = "Proposal PIMNAS",
            schemeBadge = "PKM-PM",
            achievementBadge = "Lolos Pendanaan & Finalis PIMNAS",
            year = "2025",
            authors = "Tim Peduli Inklusi UNNES",
            summary = "Contoh proposal PKM Pengabdian kepada Masyarakat (PKM-PM) lengkap dengan surat pernyataan kesediaan mitra non-profit dan matriks keberlanjutan program.",
            sections = listOf(
                "BAB 1. PENDAHULUAN" to "Mitra sasaran adalah Komunitas Pemuda Tunarungu Semarang yang menghadapi kendala akses pelatihan keterampilan kerja digital. Program ini merancang modul video pembelajaran berbahasa isyarat BISINDO.",
                "BAB 2. GAMBARAN UMUM MASYARAKAT MITRA" to "Profil mitra terdiri atas 35 anggota aktif berusia 17–25 tahun. Lokasi kegiatan berjarak 8 km dari kampus UNNES Sekaran dengan dukungan ruang belajar inklusif.",
                "BAB 3. METODE PELAKSANAAN" to "Metode Participatory Action Research (PAR) dalam 4 siklus: sosialisasi, pelatihan produksi konten digital, pendampingan pemasaran daring, dan evaluasi kemandirian mitra.",
                "BAB 4. BIAYA & JADWAL KEGIATAN" to "Alokasi anggaran fokus pada perlengkapan modul cetak BISINDO, perlengkapan pelatihan mitra, dan dokumentasi luaran buku pedoman mitra."
            )
        ),
        ProposalExample(
            id = "prop-3",
            title = "Bioplastik Nanokomposit Selulosa Sekam Padi dengan Agen Antimikroba ZnO",
            fileName = "Proposal_Lolos_PIMNAS_PKM_RE.pdf",
            fileSize = "2.2 MB",
            category = "Proposal PIMNAS",
            schemeBadge = "PKM-RE",
            achievementBadge = "Lolos Pendanaan & Finalis PIMNAS",
            year = "2025",
            authors = "Tim Riset Material Hijau FMIPA UNNES",
            summary = "Contoh proposal PKM Riset Eksakta (PKM-RE) lengkap dengan rancangan eksperimen uji tarik, karakterisasi FTIR/SEM, dan analisis statistik ANOVA.",
            sections = listOf(
                "BAB 1. PENDAHULUAN" to "Limbah sekam padi mengandung kadar selulosa tinggi yang berpotensi diolah menjadi kemasan pangan biodegradable sebagai alternatif plastik konvensional.",
                "BAB 2. TINJAUAN PUSTAKA" to "Penambahan nanopartikel ZnO meningkatkan kuat tarik membran bioplastik sekaligus memberikan aktivitas antibakteri terhadap Staphylococcus aureus.",
                "BAB 3. METODE RISET" to "Ekstraksi selulosa metode alkalisasi-bleaching, formulasi film metode solution casting dengan variasi konsentrasi ZnO (1%, 3%, 5%), dan uji biodegradasi tanah 14 hari.",
                "BAB 4. BIAYA & JADWAL" to "Anggaran difokuskan pada reagen kimia analitik (60%), sewa uji karakterisasi FTIR/SEM laboratorium (15%), dan transportasi pengambilan sampel (10%)."
            )
        ),
        ProposalExample(
            id = "prop-4",
            title = "EcoStride: Usaha Sepatu Kasual Ramah Lingkungan dari Limbah Kain Perca & Sabut Kelapa",
            fileName = "Proposal_Lolos_Belmawa_PKM_K.pdf",
            fileSize = "1.7 MB",
            category = "Proposal PIMNAS",
            schemeBadge = "PKM-K",
            achievementBadge = "Lolos Pendanaan PKM-K Belmawa",
            year = "2025",
            authors = "Tim Kreatif Wirausaha FE UNNES",
            summary = "Contoh proposal PKM Kewirausahaan (PKM-K) memuat analisis pasar STP, Business Model Canvas (BMC), perhitungan HPP, Break Even Point (BEP), dan cashflow 2 tahun.",
            sections = listOf(
                "BAB 1. PENDAHULUAN" to "Peluang pasar produk fesyen berkelanjutan di kalangan Gen Z sangat tinggi, sementara limbah kain perca konveksi di Semarang belum dimanfaatkan optimal.",
                "BAB 2. GAMBARAN UMUM RENCANA USAHA" to "Produk EcoStride memadukan kanvas perca upcycled dengan sol berbahan komposit sabut kelapa ringan. Proyeksi BEP tercapai pada penjualan 95 pasang sepatu.",
                "BAB 3. METODE PELAKSANAAN" to "Tahap pra-produksi, produksi batch awal 120 pasang, pemasaran omnichannel TikTok Shop/Shopee/Instagram, dan evaluasi kepuasan konsumen.",
                "BAB 4. BIAYA & JADWAL" to "Modal produksi bahan baku kain & sol (60%), jasa penjahitan khusus (15%), promosi digital & kemasan ramah lingkungan (15%)."
            )
        ),
        ProposalExample(
            id = "prop-5",
            title = "Naskah & Storyboard Karya: Jejak Aksara Nusantara Interaktif",
            fileName = "Karya_Finalis_LIDM_VDP_UNNES.pdf",
            fileSize = "2.1 MB",
            category = "Karya LIDM",
            schemeBadge = "LIDM - Divisi VDP",
            achievementBadge = "Finalis Nasional LIDM Puspresnas",
            year = "2025",
            authors = "Tim Sinema Edukasi Teknologi Pendidikan UNNES",
            summary = "Contoh naskah produksi, sinopsis, dan storyboard resmi Divisi Video Digital Pendidikan (VDP) LIDM sesuai format kurasi Puspresnas.",
            sections = listOf(
                "1. IDENTITAS KARYA & SINOPSIS" to "Judul: Jejak Aksara Nusantara. Divisi: Video Digital Pendidikan (VDP). Durasi: 4 Menit 30 Detik. Mengangkat urgensi pelestarian aksara Jawa melalui animasi gerak (motion graphic) beresolusi Full HD 1080p.",
                "2. ALUR NASKAH & STORYBOARD" to "Scene 1 (00:00-00:45): Pembuka masalah rendahnya minat generasi Z terhadap aksara daerah. Scene 2 (00:45-02:30): Penjelasan struktur sandhangan dan pasangan secara visual. Scene 3 (02:30-04:30): Simulasi penerapan dalam desain modern.",
                "3. SPESIFIKASI TEKNIS PUSPRESNAS" to "Rasio aspek 16:9, audio jernih bebas hak cipta (royalty free), wajib menyertakan takarir (subtitle) Bahasa Indonesia yang akurat, serta orisinalitas 100%."
            )
        ),
        ProposalExample(
            id = "prop-6",
            title = "EduSign AI: Aplikasi Penerjemah Bahasa Isyarat Real-Time untuk Pembelajaran Inklusif",
            fileName = "Karya_Finalis_LIDM_ITDP_UNNES.pdf",
            fileSize = "2.5 MB",
            category = "Karya LIDM",
            schemeBadge = "LIDM - Divisi ITDP",
            achievementBadge = "Finalis Nasional LIDM Puspresnas",
            year = "2025",
            authors = "Tim Teknologi Inklusif FT & FIPP UNNES",
            summary = "Contoh dokumen proposal teknis & arsitektur sistem Divisi Inovasi Teknologi Digital Pendidikan (ITDP) lengkap dengan uji akurasi model dan evaluasi pengguna.",
            sections = listOf(
                "1. LATAR BELAKANG & ARSITEKTUR" to "EduSign AI memanfaatkan deteksi pose tangan berbasis visi komputer ringan untuk menerjemahkan bahasa isyarat SIBI/BISINDO menjadi teks dan suara secara real-time di kelas.",
                "2. PENGEMBANGAN PURWARUPA" to "Antarmuka Android ramah pengguna dengan mode kontras tinggi, latihan interaktif kosakata akademik, dan sinkronisasi materi guru.",
                "3. EVALUASI & DAMPAK PEDAGOGIS" to "Uji kegunaan (System Usability Scale) memperoleh skor 86,5 dengan tingkat akurasi pengenalan gestur sebesar 93,4%."
            )
        )
    )

    // 8 Schemas of PKM
    val pkmSchemes = listOf(
        SchemeDetail("PKM-RE", "Riset Eksakta", "Riset", "Penelitian terukur pada rumpun ilmu sains dan teknologi mutakhir.", "Laporan Kemajuan, Laporan Akhir, Artikel Ilmiah, Akun Medsos", "Rp6.000.000 - Rp8.000.000 (+PT maks Rp2 jt)"),
        SchemeDetail("PKM-RSH", "Riset Sosial Humaniora", "Riset", "Riset berbasis fenomena sosial, budaya, dan kearifan lokal.", "Laporan Kemajuan, Laporan Akhir, Artikel Ilmiah, Akun Medsos", "Rp6.000.000 - Rp8.000.000 (+PT maks Rp2 jt)"),
        SchemeDetail("PKM-K", "Kewirausahaan", "Wirausaha", "Penciptaan rintisan usaha komersial yang berbasis inovasi produk mahasiswa.", "Laporan Kemajuan, Laporan Akhir, Produk Komersial, Akun Medsos", "Rp6.000.000 - Rp8.000.000 (+PT maks Rp2 jt)"),
        SchemeDetail("PKM-PM", "Pengabdian Masyarakat", "Sosial", "Bantuan iptek kepada mitra non-profit (PKK, sekolah, panti, komunitas).", "Laporan Kemajuan, Laporan Akhir, Buku Pedoman Mitra, Akun Medsos", "Rp6.000.000 - Rp8.000.000 (+PT maks Rp2 jt)"),
        SchemeDetail("PKM-PI", "Penerapan IPTEK", "Teknologi", "Bantuan solusi teknologi spesifik kepada mitra usaha mikro/produktif.", "Laporan Kemajuan, Laporan Akhir, Prototipe / Sistem Terpasang, Akun Medsos", "Rp6.000.000 - Rp8.000.000 (+PT maks Rp2 jt)"),
        SchemeDetail("PKM-KC", "Karsa Cipta", "Inovasi", "Kreasi ide konstruktif fungsional berwujud purwarupa atau aplikasi siap uji.", "Laporan Kemajuan, Laporan Akhir, Prototipe & Video, Akun Medsos", "Rp6.000.000 - Rp8.000.000 (+PT maks Rp2 jt)"),
        SchemeDetail("PKM-VGK", "Video Gagasan Konstruktif", "Kreatif", "Video animasi atau live action berisi gagasan solutif futuristik.", "Laporan Kemajuan, Laporan Akhir, Video YouTube, Akun Medsos", "Rp6.000.000 - Rp8.000.000 (+PT maks Rp2 jt)"),
        SchemeDetail("PKM-GFT", "Gagasan Futuristik Tertulis", "Karya Tulis", "Gagasan antisipatif futuristik jangka panjang berskala nasional/global.", "Artikel Gagasan Futuristik Tertulis", "Insentif Rp1.500.000")
    )

    // Official 5 Divisi LIDM VII 2026 (Dit. Belmawa Kemendiktisaintek RI)
    val lidmDivisions = listOf(
        SchemeDetail("ITDP", "Inovasi Teknologi Digital Pendidikan (Divisi I)", "Teknologi", "Inovasi edutech berbasis AI, Data Science, IoT, atau Blockchain (skala makro manajemen maupun mikro klasikal).", "Proposal PDF ≤8 MB, Video Proses 50%/100% (720p ≤3 mnt), Purwarupa & HKI", "Medali Emas/Perak/Perunggu & Dana Pembinaan"),
        SchemeDetail("IPDP", "Inovasi Pembelajaran Digital Pendidikan (Divisi II)", "Pedagogi", "Model, strategi, dan media pembelajaran digital berbasis Kode IPDP, deep learning & 7 Tema Karakter.", "Proposal PDF ≤8 MB, Video Proses 70%/100% (720p ≤4 mnt), Media & HKI", "Medali Emas/Perak/Perunggu & Dana Pembinaan"),
        SchemeDetail("VDP", "Video Digital Pendidikan (Divisi III)", "Media Visual", "Kreasi video edukasi berkelanjutan (ESD/SDGs) tanpa aset gambar AI, cuplikan luar maks 10%, berwatermark LIDM 2026.", "Proposal ≤8 MB, Poster & Dok. Shooting, Video 3–5 mnt (720p/1080p)", "Medali Emas/Perak/Perunggu & Dana Pembinaan"),
        SchemeDetail("PDP", "Poster Digital Pendidikan (Divisi IV)", "Desain Visual", "Poster kampanye literasi 3 pilar rasio 4:5 dengan 3 verifikasi deteksi AI & video timelapse layar+kamera fisik.", "Poster 4:5 (80×100 cm 300 dpi) di IG, 3 Cek AI, Timelapse & Proposal", "Medali Emas/Perak/Perunggu & Dana Pembinaan"),
        SchemeDetail("MDP", "Microteaching Digital Pendidikan (Divisi V)", "Microteaching", "Praktik mengajar mikro luring berbasis digitalisasi di hadapan minimal 15 murid nyata tanpa percepatan video.", "RPP/Modul Ajar 10 mnt, Bahan Ajar, LKPD & Video ≤10 mnt (≥15 murid)", "Medali Emas/Perak/Perunggu & Dana Pembinaan")
    )

    // Notifications (Unified for both Mahasiswa & Dosen)
    private val _notifications = MutableStateFlow(
        listOf(
            AppNotification("n-m1", UserRole.MAHASISWA, "Pengingat Tenggat Seleksi Internal", "Batas unggah draf seleksi internal PKM UNNES tersisa 14 hari lagi. Segera lengkapi Bab 1-4.", "Tenggat", "10 mnt lalu", isRead = false),
            AppNotification("n-m2", UserRole.MAHASISWA, "Catatan Review Dosen Pembimbing", "Prof. Dr. Andi Pratama memberikan 1 catatan revisi pada Bab 1: Pendahuluan.", "Review", "2 jam lalu", isRead = false),
            AppNotification("n-m3", UserRole.MAHASISWA, "Pembaruan Pedoman Belmawa 2026", "Ketentuan resmi pusat PKM & LIDM 2026 kini tersedia dan dapat diunduh di menu Eksplorasi.", "Sistem", "Kemarin", isRead = true),

            AppNotification("n-d1", UserRole.DOSEN, "Permintaan bimbingan baru", "Tim Inovasi Edukasi mengajukan proposal PKM-KC untuk Anda bimbing.", "Bimbingan", "5 mnt lalu", isRead = false),
            AppNotification("n-d2", UserRole.DOSEN, "Permintaan bimbingan baru", "Tim Smart Farming mengajukan proposal PKM-PI untuk Anda bimbing.", "Bimbingan", "1 jam lalu", isRead = false),
            AppNotification("n-d3", UserRole.DOSEN, "Verifikasi AI Checker Lolos", "Tim Edulab telah memindai proposal dengan hasil valid 100% (Siap ACC SIPP UNNES).", "Sistem", "3 jam lalu", isRead = false),
            AppNotification("n-d4", UserRole.DOSEN, "Pengingat Lini Masa Belmawa", "Batas seleksi internal proposal UNNES tersisa 14 hari lagi.", "Tenggat", "1 hari lalu", isRead = true)
        )
    )
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    // App Settings
    private val _appSettings = MutableStateFlow(AppSettings())
    val appSettings: StateFlow<AppSettings> = _appSettings.asStateFlow()

    // SIPP UNNES ACC status
    private val _isAccRecommended = MutableStateFlow(false)
    val isAccRecommended: StateFlow<Boolean> = _isAccRecommended.asStateFlow()

    // Methods
    fun extractNameFromEmail(email: String): Pair<String, String> {
        val cleanEmail = email.trim()
        val localPart = cleanEmail.substringBefore("@").trim()
        if (localPart.isBlank()) return "Mahasiswa UNNES" to "Mahasiswa"

        val spaced = localPart
            .replace(Regex("[._\\-+]+"), " ")
            .replace(Regex("([a-z])([A-Z])"), "$1 $2")

        val rawWords = spaced.split(Regex("\\s+")).filter { it.isNotBlank() }
        val cleanedWords = rawWords
            .map { it.replace(Regex("\\d+$"), "") }
            .filter { it.isNotBlank() }

        val finalWords = if (cleanedWords.isNotEmpty()) cleanedWords else rawWords
        val formattedWords = finalWords.map { word ->
            word.lowercase().replaceFirstChar { ch ->
                if (ch.isLowerCase()) ch.titlecase() else ch.toString()
            }
        }

        val fullName = formattedWords.joinToString(" ").ifBlank { localPart }
        val nickname = formattedWords.firstOrNull().orEmpty().ifBlank { fullName }
        return fullName to nickname
    }

    fun loginWithEmail(role: UserRole, email: String?) {
        _currentRole.value = role
        val trimmed = email?.trim().orEmpty()
        if (trimmed.isNotBlank()) {
            val (fullName, nickname) = extractNameFromEmail(trimmed)
            if (role == UserRole.MAHASISWA) {
                _mahasiswaProfile.update { current ->
                    current.copy(
                        nama = fullName,
                        panggilan = nickname,
                        email = trimmed
                    )
                }
            } else {
                _dosenProfile.update { current ->
                    current.copy(
                        nama = fullName
                    )
                }
            }
        }
    }

    fun switchRole(newRole: UserRole) {
        _currentRole.value = newRole
    }

    fun switchMode(newMode: CompetitionMode) {
        _currentMode.value = newMode
    }

    fun updateMahasiswaProfile(profile: MahasiswaProfile) {
        _mahasiswaProfile.value = profile
    }

    fun updateSettings(settings: AppSettings) {
        _appSettings.value = settings
    }

    fun toggleTimelineReminder(timelineId: String) {
        _timelineList.update { list ->
            list.map { item ->
                if (item.id == timelineId) item.copy(reminderEnabled = !item.reminderEnabled) else item
            }
        }
    }

    fun toggleMilestoneSubTask(stepNumber: Int, subTaskId: String) {
        _milestones.update { list ->
            list.map { stage ->
                if (stage.step == stepNumber) {
                    val updatedSubTasks = stage.subTasks.map { st ->
                        if (st.id == subTaskId) st.copy(isChecked = !st.isChecked) else st
                    }
                    val allChecked = updatedSubTasks.isNotEmpty() && updatedSubTasks.all { it.isChecked }
                    stage.copy(subTasks = updatedSubTasks, isDone = allChecked)
                } else stage
            }
        }
    }

    fun addDraftProposal(
        fileName: String,
        fileSize: String,
        scheme: String,
        localUri: String? = null
    ) {
        val nextVer = _draftProposals.value.size + 1
        val newDraft = DraftProposalItem(
            id = "dr-${System.currentTimeMillis()}",
            fileName = fileName,
            fileSize = fileSize,
            scheme = scheme,
            version = "Versi $nextVer.0",
            uploadedAt = "Baru saja",
            aiStatus = "Siap Dipindai AI",
            localUri = localUri
        )
        _draftProposals.update { listOf(newDraft) + it }
    }

    fun toggleRecruitCandidate(candidateId: String) {
        _teamCandidates.update { list ->
            list.map { candidate ->
                if (candidate.id == candidateId) {
                    candidate.copy(isRecruited = !candidate.isRecruited)
                } else candidate
            }
        }
    }

    fun sendGuidanceRequest(
        teamName: String,
        scheme: String,
        title: String,
        description: String,
        members: List<String>,
        lecturerId: String = "dos-1",
        lecturerName: String = "Prof. Dr. Andi Pratama, M.Pd."
    ) {
        val newReq = GuidanceRequest(
            id = "req-${System.currentTimeMillis()}",
            teamName = teamName,
            scheme = scheme,
            proposalTitle = title,
            ideaDescription = description,
            leaderName = _mahasiswaProfile.value.nama,
            members = members,
            pdfFileName = "Mini_Proposal_${teamName.replace(" ", "_")}.pdf",
            pdfFileSize = "2.2 MB",
            lecturerId = lecturerId,
            lecturerName = lecturerName,
            status = RequestStatus.PENDING,
            timestamp = "Baru saja"
        )
        _guidanceRequests.update { listOf(newReq) + it }

        // Notify Dosen
        val dosenNotif = AppNotification(
            id = "n-d-${System.currentTimeMillis()}",
            targetRole = UserRole.DOSEN,
            title = "Permintaan bimbingan baru",
            message = "$teamName mengajukan proposal $scheme: \"$title\"",
            category = "Bimbingan",
            timestamp = "Baru saja",
            isRead = false
        )
        _notifications.update { listOf(dosenNotif) + it }
    }

    fun acceptGuidanceRequest(requestId: String) {
        val req = _guidanceRequests.value.find { it.id == requestId } ?: return
        _guidanceRequests.update { list ->
            list.map { if (it.id == requestId) it.copy(status = RequestStatus.ACCEPTED) else it }
        }

        // Decrease lecturer quota
        _dosenProfile.update { dp ->
            val remaining = (dp.kuotaMaksimal - (dp.kuotaTerpakai + 1)).coerceAtLeast(0)
            dp.copy(
                kuotaTerpakai = dp.kuotaTerpakai + 1,
                statusKuota = if (remaining == 0) QuotaStatus.FULL else QuotaStatus.OPEN
            )
        }
        _lecturers.update { list ->
            list.map { lec ->
                if (lec.id == req.lecturerId || lec.name == req.lecturerName) {
                    val sisa = (lec.kuotaTersisa - 1).coerceAtLeast(0)
                    lec.copy(kuotaTersisa = sisa, status = if (sisa == 0) QuotaStatus.FULL else QuotaStatus.OPEN)
                } else lec
            }
        }

        // Add to active teams
        val newTeamId = "team-${System.currentTimeMillis()}"
        val newActive = ActiveMentoredTeam(
            id = newTeamId,
            name = req.teamName,
            scheme = req.scheme,
            membersCount = req.members.size.coerceAtLeast(3),
            currentStage = 3,
            stageName = "Review Dosen Pembimbing",
            progressPercent = 40,
            statusBadge = "Perlu review",
            latestDraftName = req.pdfFileName,
            latestDraftSize = req.pdfFileSize,
            latestDraftTime = "Baru saja",
            lecturerId = req.lecturerId,
            lecturerName = req.lecturerName
        )
        _activeTeams.update { listOf(newActive) + it }

        // Automatically create/connect a Chat Channel between Mahasiswa & Dosen!
        val existingChannel = _chatChannels.value.find {
            it.teamName.equals(req.teamName, ignoreCase = true) && it.lecturerName == req.lecturerName
        }
        val channelId = existingChannel?.id ?: "ch-$newTeamId"
        val welcomeMsg = "Halo ${req.teamName}, permintaan bimbingan Anda telah saya setujui. Silakan diskusikan draf dan revisi proposal di ruang bimbingan ini."

        if (existingChannel == null) {
            val newChannel = ChatChannel(
                id = channelId,
                teamId = newTeamId,
                teamName = req.teamName,
                scheme = req.scheme,
                membersCount = req.members.size.coerceAtLeast(3),
                lecturerId = req.lecturerId,
                lecturerName = req.lecturerName,
                lastMessage = welcomeMsg,
                lastTimestamp = "Baru saja",
                unreadCount = 1
            )
            _chatChannels.update { listOf(newChannel) + it }
        } else {
            _chatChannels.update { list ->
                list.map {
                    if (it.id == channelId) it.copy(lastMessage = welcomeMsg, lastTimestamp = "Baru saja", unreadCount = it.unreadCount + 1)
                    else it
                }
            }
        }

        val welcomeChatMsg = ChatMessage(
            id = "chat-welcome-${System.currentTimeMillis()}",
            channelId = channelId,
            senderName = req.lecturerName,
            senderRole = UserRole.DOSEN,
            message = welcomeMsg,
            timestamp = "Baru saja"
        )
        _chatMessages.update { it + welcomeChatMsg }

        // Notify Mahasiswa that guidance was approved and Ruang Diskusi is now open!
        val mhsNotif = AppNotification(
            id = "n-m-${System.currentTimeMillis()}",
            targetRole = UserRole.MAHASISWA,
            title = "Bimbingan Disetujui Dosen!",
            message = "${req.lecturerName} menyetujui permintaan bimbingan ${req.teamName}. Ruang Diskusi bimbingan kini telah terhubung.",
            category = "Bimbingan",
            timestamp = "Baru saja",
            isRead = false
        )
        _notifications.update { listOf(mhsNotif) + it }
    }

    fun rejectGuidanceRequest(requestId: String, reason: String) {
        val req = _guidanceRequests.value.find { it.id == requestId }
        _guidanceRequests.update { list ->
            list.map {
                if (it.id == requestId) it.copy(status = RequestStatus.REJECTED, rejectionReason = reason)
                else it
            }
        }
        if (req != null) {
            val mhsNotif = AppNotification(
                id = "n-m-${System.currentTimeMillis()}",
                targetRole = UserRole.MAHASISWA,
                title = "Pengajuan Bimbingan Ditolak",
                message = "${req.lecturerName} menolak pengajuan ${req.teamName}. Alasan: ${reason.ifBlank { "Kuota topik penuh" }}",
                category = "Bimbingan",
                timestamp = "Baru saja",
                isRead = false
            )
            _notifications.update { listOf(mhsNotif) + it }
        }
    }

    fun addReviewNote(teamId: String, chapter: String, note: String, status: ReviewStatus) {
        val newNote = ReviewNote(
            id = "rn-${System.currentTimeMillis()}",
            teamId = teamId,
            chapter = chapter,
            note = note,
            status = status,
            timestamp = "Hari ini"
        )
        _reviewNotes.update { listOf(newNote) + it }

        val mhsNotif = AppNotification(
            id = "n-m-${System.currentTimeMillis()}",
            targetRole = UserRole.MAHASISWA,
            title = "Catatan Koreksi Baru ($chapter)",
            message = "Status: ${status.label} — \"$note\"",
            category = "Review",
            timestamp = "Baru saja",
            isRead = false
        )
        _notifications.update { listOf(mhsNotif) + it }
    }

    fun sendChatMessage(
        channelId: String,
        text: String,
        attachmentName: String? = null
    ) {
        val senderRole = _currentRole.value
        val senderName = if (senderRole == UserRole.MAHASISWA) _mahasiswaProfile.value.panggilan else _dosenProfile.value.nama
        val msg = ChatMessage(
            id = "chat-${System.currentTimeMillis()}",
            channelId = channelId,
            senderName = senderName,
            senderRole = senderRole,
            message = text,
            timestamp = "Sekarang",
            attachmentName = attachmentName
        )
        _chatMessages.update { it + msg }
        _chatChannels.update { list ->
            list.map { ch ->
                if (ch.id == channelId) ch.copy(lastMessage = text, lastTimestamp = "Sekarang") else ch
            }
        }
    }

    fun markChannelRead(channelId: String) {
        _chatChannels.update { list ->
            list.map { if (it.id == channelId) it.copy(unreadCount = 0) else it }
        }
    }

    fun markAllNotificationsRead(role: UserRole) {
        _notifications.update { list ->
            list.map { if (it.targetRole == role) it.copy(isRead = true) else it }
        }
    }

    fun recommendAccToSipp(teamId: String) {
        _isAccRecommended.value = true
        _activeTeams.update { list ->
            list.map { if (it.id == teamId) it.copy(statusBadge = "Siap Unggah SIPP", currentStage = 5, progressPercent = 100) else it }
        }
        val mhsNotif = AppNotification(
            id = "n-m-${System.currentTimeMillis()}",
            targetRole = UserRole.MAHASISWA,
            title = "Proposal Di-ACC Dosen Pembimbing!",
            message = "Surat rekomendasi unggah SIPP UNNES telah diterbitkan. Silakan daftar melalui menu Proyek Saya.",
            category = "Bimbingan",
            timestamp = "Baru saja",
            isRead = false
        )
        _notifications.update { listOf(mhsNotif) + it }
    }

    fun toggleQuotaStatus() {
        _dosenProfile.update {
            val newStatus = if (it.statusKuota == QuotaStatus.OPEN) QuotaStatus.FULL else QuotaStatus.OPEN
            it.copy(statusKuota = newStatus)
        }
    }
}
