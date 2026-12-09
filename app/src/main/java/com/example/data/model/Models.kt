package com.example.data.model

enum class UserRole(val label: String) {
    MAHASISWA("Mahasiswa"),
    DOSEN("Dosen Pembimbing")
}

enum class CompetitionMode(val title: String, val subtitle: String) {
    PKM("PKM", "Program Kreativitas Mahasiswa (8 Skema)"),
    LIDM("LIDM", "Lomba Inovasi Digital Mahasiswa (5 Divisi)")
}

enum class QuotaStatus(val label: String) {
    OPEN("Buka Kuota"),
    FULL("Penuh")
}

enum class RequestStatus(val label: String) {
    PENDING("Menunggu"),
    ACCEPTED("Disetujui"),
    REJECTED("Ditolak")
}

enum class ReviewStatus(val label: String) {
    NEEDS_REVISION("Perlu revisi"),
    APPROVED("Sudah sesuai")
}

data class MahasiswaProfile(
    val nim: String = "2501022632",
    val nama: String = "Artika Syntia Ayudya",
    val panggilan: String = "Haifa",
    val email: String = "haifa@students.unnes.ac.id",
    val fakultas: String = "Fakultas Ilmu Pendidikan dan Psikologi (FIPP)",
    val jurusan: String = "Teknologi Pendidikan",
    val angkatan: String = "2025",
    val talents: List<String> = listOf("UI/UX Design", "Penulisan Ilmiah"),
    val activeMode: CompetitionMode = CompetitionMode.PKM
)

data class DosenProfile(
    val nidn: String = "0012345678",
    val nama: String = "Prof. Dr. Andi Pratama, M.Pd.",
    val fakultas: String = "Fakultas Ilmu Pendidikan dan Psikologi (FIPP)",
    val jurusan: String = "Teknologi Pendidikan",
    val angkatanTahun: String = "2024",
    val bidangKeahlian: List<String> = listOf("Media Pembelajaran Digital", "PKM-KC", "LIDM Divisi VDP", "Penulisan Ilmiah"),
    val statusKuota: QuotaStatus = QuotaStatus.OPEN,
    val kuotaTerpakai: Int = 3,
    val kuotaMaksimal: Int = 5,
    val portofolio: List<TrackRecordItem> = listOf(
        TrackRecordItem("PIMNAS Ke-37 (2024) - Medali Emas", "Tim PKM-KC UNNES (Juara I Favorit)"),
        TrackRecordItem("Finalis LIDM Belmawa 2025", "Divisi Video Digital Pendidikan (VDP)"),
        TrackRecordItem("PIMNAS Ke-36 (2023) - Medali Perak", "Tim PKM-PM UNNES Pemberdayaan Difabel")
    )
)

data class TrackRecordItem(
    val title: String,
    val subtitle: String
)

data class TimelineItem(
    val id: String,
    val mode: CompetitionMode,
    val title: String,
    val dateRange: String,
    val description: String,
    val daysRemaining: String = "",
    val reminderEnabled: Boolean = true,
    val isCompleted: Boolean = false,
    val isCurrent: Boolean = false
)

data class AnnouncementItem(
    val id: String,
    val title: String,
    val date: String,
    val category: String,
    val content: String
)

data class TeamCandidate(
    val id: String,
    val name: String,
    val prodi: String,
    val angkatan: String,
    val roleSkill: String,
    val isRecruited: Boolean = false
)

data class LecturerItem(
    val id: String,
    val name: String,
    val nidn: String,
    val fakultas: String,
    val jurusan: String,
    val expertise: List<String>,
    val kuotaTersisa: Int,
    val kuotaMaks: Int,
    val status: QuotaStatus = QuotaStatus.OPEN
)

data class GuidanceRequest(
    val id: String,
    val teamName: String,
    val scheme: String,
    val proposalTitle: String,
    val ideaDescription: String,
    val leaderName: String,
    val members: List<String>,
    val pdfFileName: String,
    val pdfFileSize: String,
    val lecturerId: String = "dos-1",
    val lecturerName: String = "Prof. Dr. Andi Pratama, M.Pd.",
    val status: RequestStatus = RequestStatus.PENDING,
    val rejectionReason: String? = null,
    val timestamp: String = "5 mnt lalu"
)

data class ActiveMentoredTeam(
    val id: String,
    val name: String,
    val scheme: String,
    val membersCount: Int,
    val currentStage: Int, // 1 to 5
    val stageName: String,
    val progressPercent: Int,
    val statusBadge: String, // "Perlu review", "Dalam Proses", "Siap ACC"
    val latestDraftName: String,
    val latestDraftSize: String,
    val latestDraftTime: String,
    val lecturerId: String = "dos-1",
    val lecturerName: String = "Prof. Dr. Andi Pratama, M.Pd."
)

data class ChatChannel(
    val id: String,
    val teamId: String,
    val teamName: String,
    val scheme: String,
    val membersCount: Int,
    val lecturerId: String,
    val lecturerName: String,
    val lastMessage: String,
    val lastTimestamp: String,
    val unreadCount: Int = 0
)

data class ChatMessage(
    val id: String,
    val channelId: String,
    val senderName: String,
    val senderRole: UserRole,
    val message: String,
    val timestamp: String,
    val attachmentName: String? = null
)

data class MilestoneSubTask(
    val id: String,
    val label: String,
    val isChecked: Boolean
)

data class MilestoneStage(
    val step: Int,
    val title: String,
    val description: String,
    val isDone: Boolean,
    val isCurrent: Boolean,
    val subTasks: List<MilestoneSubTask> = emptyList()
)

data class ReviewNote(
    val id: String,
    val teamId: String,
    val chapter: String,
    val note: String,
    val status: ReviewStatus,
    val timestamp: String
)

data class AIComplianceItem(
    val id: String,
    val parameter: String,
    val requirement: String,
    val foundValue: String,
    val isPassed: Boolean,
    val notes: String
)

data class LearningModule(
    val id: String,
    val title: String,
    val category: String, // "Materi", "Proposal", "Roadmap"
    val subtitle: String,
    val description: String,
    val downloadUrl: String? = null,
    val videoDuration: String? = null,
    val fullContent: List<Pair<String, String>> = emptyList()
)

data class RoadmapStageItem(
    val step: Int,
    val title: String,
    val targetTime: String,
    val description: String,
    val checklist: List<String>
)

data class SchemeDetail(
    val code: String,
    val name: String,
    val category: String,
    val description: String,
    val outputTarget: String,
    val fundRange: String
)

data class ProposalExample(
    val id: String,
    val title: String,
    val fileName: String,
    val fileSize: String,
    val category: String, // "Proposal PIMNAS", "Karya LIDM", "Ketentuan Pusat"
    val schemeBadge: String,
    val achievementBadge: String,
    val year: String,
    val authors: String,
    val summary: String,
    val sections: List<Pair<String, String>>,
    val assetPath: String? = null
)

data class AppNotification(
    val id: String,
    val targetRole: UserRole,
    val title: String,
    val message: String,
    val category: String, // "Tenggat", "Bimbingan", "Review", "Sistem"
    val timestamp: String,
    val isRead: Boolean = false
)

data class DraftProposalItem(
    val id: String,
    val fileName: String,
    val fileSize: String,
    val scheme: String,
    val version: String,
    val uploadedAt: String,
    val aiStatus: String,
    val localUri: String? = null
)

data class AppSettings(
    val deadlineReminderEnabled: Boolean = true,
    val reminderH7AndH1Enabled: Boolean = true,
    val guidanceChatNotifEnabled: Boolean = true,
    val cloudAutoSyncEnabled: Boolean = true
)
