package com.example

import com.example.data.model.CompetitionMode
import com.example.data.model.RequestStatus
import com.example.data.model.ReviewStatus
import com.example.data.model.UserRole
import com.example.data.repository.AppRepository
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ExampleUnitTest {
    private lateinit var repository: AppRepository

    @Before
    fun setup() {
        repository = AppRepository()
    }

    @Test
    fun testRoleAndModeSwitching() {
        assertEquals(UserRole.MAHASISWA, repository.currentRole.value)
        repository.switchRole(UserRole.DOSEN)
        assertEquals(UserRole.DOSEN, repository.currentRole.value)

        assertEquals(CompetitionMode.PKM, repository.currentMode.value)
        repository.switchMode(CompetitionMode.LIDM)
        assertEquals(CompetitionMode.LIDM, repository.currentMode.value)
    }

    @Test
    fun testGuidanceRequestCreatesConnectedChatChannelAndNotifications() {
        val initialRequests = repository.guidanceRequests.value.size
        repository.sendGuidanceRequest(
            teamName = "Tim Robotika",
            scheme = "PKM-KC",
            title = "Robot Pembersih Sungai Otomatis",
            description = "Inovasi robot amfibi pembersih sampah sungai perkotaan",
            members = listOf("Budi (Ketua)", "Siti", "Andi"),
            lecturerId = "dos-1",
            lecturerName = "Prof. Dr. Andi Pratama, M.Pd."
        )

        val updatedRequests = repository.guidanceRequests.value
        assertEquals(initialRequests + 1, updatedRequests.size)
        val newReq = updatedRequests.first()
        assertEquals("Tim Robotika", newReq.teamName)
        assertEquals(RequestStatus.PENDING, newReq.status)

        val initialActiveTeams = repository.activeTeams.value.size
        val initialChannels = repository.chatChannels.value.size
        repository.acceptGuidanceRequest(newReq.id)

        val acceptedReq = repository.guidanceRequests.value.find { it.id == newReq.id }
        assertEquals(RequestStatus.ACCEPTED, acceptedReq?.status)
        assertEquals(initialActiveTeams + 1, repository.activeTeams.value.size)

        // Connected chat channel created with welcome message & student notification
        assertEquals(initialChannels + 1, repository.chatChannels.value.size)
        val createdChannel = repository.chatChannels.value.first()
        assertEquals("Tim Robotika", createdChannel.teamName)
        assertEquals("Prof. Dr. Andi Pratama, M.Pd.", createdChannel.lecturerName)

        // Two-way chat message works on new channel
        repository.switchRole(UserRole.MAHASISWA)
        repository.sendChatMessage(createdChannel.id, "Terima kasih Pak atas persetujuannya!")
        val channelMsgs = repository.chatMessages.value.filter { it.channelId == createdChannel.id }
        assertTrue(channelMsgs.any { it.message.contains("Terima kasih Pak") })
    }

    @Test
    fun testOfficialLidmDivisionsAndProposals() {
        val codes = repository.lidmDivisions.map { it.code }
        assertEquals(listOf("ITDP", "IPDP", "VDP", "PDP", "MDP"), codes)
        assertTrue(repository.proposalExamples.any { it.category == "Ketentuan Pusat" })
        assertTrue(repository.proposalExamples.any { it.category == "Proposal PIMNAS" })
    }

    @Test
    fun testNotificationsMarkReadAndTimelineMilestoneToggles() {
        val mhsUnreadBefore = repository.notifications.value.count { it.targetRole == UserRole.MAHASISWA && !it.isRead }
        assertTrue(mhsUnreadBefore > 0)
        repository.markAllNotificationsRead(UserRole.MAHASISWA)
        val mhsUnreadAfter = repository.notifications.value.count { it.targetRole == UserRole.MAHASISWA && !it.isRead }
        assertEquals(0, mhsUnreadAfter)

        val item = repository.timelineList.value.first()
        val beforeReminder = item.reminderEnabled
        repository.toggleTimelineReminder(item.id)
        assertEquals(!beforeReminder, repository.timelineList.value.first { it.id == item.id }.reminderEnabled)

        val subTask = repository.milestones.value.first { it.step == 3 }.subTasks.first()
        val beforeSub = subTask.isChecked
        repository.toggleMilestoneSubTask(3, subTask.id)
        val updatedSub = repository.milestones.value.first { it.step == 3 }.subTasks.first { it.id == subTask.id }
        assertEquals(!beforeSub, updatedSub.isChecked)
    }

    @Test
    fun testCandidateRecruitment() {
        val candidate = repository.teamCandidates.value.first()
        val originalRecruitState = candidate.isRecruited
        repository.toggleRecruitCandidate(candidate.id)
        val updated = repository.teamCandidates.value.first { it.id == candidate.id }
        assertEquals(!originalRecruitState, updated.isRecruited)
    }

    @Test
    fun testReviewNoteAndAccWorkflow() {
        val initialNotes = repository.reviewNotes.value.size
        repository.addReviewNote("team-1", "Bab 3: Metode", "Rancangan pengujian sistem sangat jelas.", ReviewStatus.APPROVED)
        assertEquals(initialNotes + 1, repository.reviewNotes.value.size)

        assertFalse(repository.isAccRecommended.value)
        repository.recommendAccToSipp("team-1")
        assertTrue(repository.isAccRecommended.value)
    }

    @Test
    fun testDosenQuotaToggle() {
        val currentStatus = repository.dosenProfile.value.statusKuota
        repository.toggleQuotaStatus()
        val toggledStatus = repository.dosenProfile.value.statusKuota
        assertNotEquals(currentStatus, toggledStatus)
    }

    @Test
    fun testLoginWithEmailUpdatesProfileName() {
        repository.loginWithEmail(UserRole.MAHASISWA, "ayudya.artika25@gmail.com")
        val mhs = repository.mahasiswaProfile.value
        assertEquals("Ayudya Artika", mhs.nama)
        assertEquals("Ayudya", mhs.panggilan)
        assertEquals("ayudya.artika25@gmail.com", mhs.email)

        repository.loginWithEmail(UserRole.MAHASISWA, "ayudyaartika@gmail.com")
        assertEquals("Ayudyaartika", repository.mahasiswaProfile.value.nama)

        repository.loginWithEmail(UserRole.DOSEN, "siti_aminah@mail.unnes.ac.id")
        assertEquals("Siti Aminah", repository.dosenProfile.value.nama)
    }

    @Test
    fun testExplorationCategoriesAndRichMaterials() {
        val allModules = repository.learningModules.value
        val materi = allModules.filter { it.category == "Materi" }
        val proposal = allModules.filter { it.category == "Proposal" }
        val roadmap = allModules.filter { it.category == "Roadmap" }

        assertEquals(5, materi.size)
        assertEquals(2, proposal.size)
        assertEquals(2, roadmap.size)
        assertTrue(materi.all { it.fullContent.isNotEmpty() })

        assertEquals(17, repository.proposalExamples.size)
        assertTrue(repository.proposalExamples.any { it.category == "Karya LIDM" })
        val bundledPdfs = repository.proposalExamples.filter { !it.assetPath.isNullOrBlank() }
        assertEquals(11, bundledPdfs.size)
        assertTrue(bundledPdfs.any { it.assetPath == "pkm_docs/PKM-Panduan-Umum-2026.pdf" })
        assertTrue(bundledPdfs.any { it.assetPath == "pkm_docs/PKM-PM-2026.pdf" })
        assertTrue(bundledPdfs.any { it.assetPath == "pkm_docs/PKM-KC-2026.pdf" })
        assertTrue(bundledPdfs.any { it.assetPath == "pkm_docs/Proposal_PKM_PM_Ampas_Tahu_PKK_Kemanggisan.pdf" })
        assertTrue(bundledPdfs.any { it.assetPath == "pkm_docs/Panduan-LIDM-VII-2026.pdf" })
        assertTrue(bundledPdfs.any { it.assetPath == "pkm_docs/01-ITDP-LIDM-2026.pdf" })
        assertTrue(bundledPdfs.any { it.assetPath == "pkm_docs/02-IPDP-LIDM-2026.pdf" })
        assertTrue(bundledPdfs.any { it.assetPath == "pkm_docs/03-VDP-LIDM-2026.pdf" })
        assertTrue(bundledPdfs.any { it.assetPath == "pkm_docs/04-PDP-LIDM-2026.pdf" })
        assertTrue(bundledPdfs.any { it.assetPath == "pkm_docs/05-MDP-LIDM-2026.pdf" })
        assertTrue(bundledPdfs.any { it.assetPath == "pkm_docs/Panduan-Operator-LIDM-2026.pdf" })
        assertEquals(5, repository.roadmapStages.size)
    }

    @Test
    fun testDraftProposalStoresLocalDeviceUri() {
        val uriString = "content://com.android.providers.downloads.documents/document/42"
        repository.addDraftProposal(
            fileName = "Proposal_PKM_Revisi_Final.pdf",
            fileSize = "2.4 MB",
            scheme = "PKM-KC",
            localUri = uriString
        )

        val latest = repository.draftProposals.value.first()
        assertEquals("Proposal_PKM_Revisi_Final.pdf", latest.fileName)
        assertEquals("2.4 MB", latest.fileSize)
        assertEquals(uriString, latest.localUri)
    }
}
