package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.data.model.ActiveMentoredTeam
import com.example.data.model.GuidanceRequest
import com.example.data.model.UserRole
import com.example.data.repository.AppRepository
import com.example.ui.components.BelmawaBottomBar
import com.example.ui.components.UnnesHeader
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

enum class AppScreen {
    ONBOARDING,
    LOGIN,
    REGISTRATION_MAHASISWA,
    MAIN_APP,
    DETAIL_REQUEST_DOSEN,
    DETAIL_TEAM_DOSEN,
    NOTIFIKASI
}

class MainActivity : ComponentActivity() {
    private val repository = AppRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppHost(repository = repository)
            }
        }
    }
}

@Composable
fun MainAppHost(repository: AppRepository) {
    var currentScreen by remember { mutableStateOf(AppScreen.ONBOARDING) }
    var currentTab by remember { mutableIntStateOf(0) }
    var komunitasInitialSubView by remember { mutableStateOf<String?>(null) }
    var eksplorasiInitialSubView by remember { mutableStateOf<String?>(null) }

    val currentRole by repository.currentRole.collectAsState()
    val notifications by repository.notifications.collectAsState()
    val unreadNotifCount = remember(notifications, currentRole) {
        notifications.count { it.targetRole == currentRole && !it.isRead }
    }

    // Temporary holders for subscreen navigation
    var selectedRequest by remember { mutableStateOf<GuidanceRequest?>(null) }
    var selectedTeam by remember { mutableStateOf<ActiveMentoredTeam?>(null) }

    BackHandler(enabled = currentScreen != AppScreen.MAIN_APP && currentScreen != AppScreen.ONBOARDING) {
        when (currentScreen) {
            AppScreen.DETAIL_REQUEST_DOSEN,
            AppScreen.DETAIL_TEAM_DOSEN,
            AppScreen.NOTIFIKASI -> currentScreen = AppScreen.MAIN_APP
            AppScreen.REGISTRATION_MAHASISWA -> currentScreen = AppScreen.LOGIN
            AppScreen.LOGIN -> currentScreen = AppScreen.ONBOARDING
            else -> {}
        }
    }

    when (currentScreen) {
        AppScreen.ONBOARDING -> {
            OnboardingScreen(
                onNavigateToLogin = { role ->
                    repository.switchRole(role)
                    currentScreen = AppScreen.LOGIN
                }
            )
        }

        AppScreen.LOGIN -> {
            LoginScreen(
                initialRole = currentRole,
                onLoginSuccess = { role, email ->
                    repository.loginWithEmail(role, email)
                    currentScreen = AppScreen.MAIN_APP
                    currentTab = 0
                },
                onNavigateToRegister = {
                    currentScreen = AppScreen.REGISTRATION_MAHASISWA
                }
            )
        }

        AppScreen.REGISTRATION_MAHASISWA -> {
            RegistrationMahasiswaScreen(
                onRegistrationComplete = { profile ->
                    repository.updateMahasiswaProfile(profile)
                    repository.switchRole(UserRole.MAHASISWA)
                    repository.switchMode(profile.activeMode)
                    currentScreen = AppScreen.MAIN_APP
                    currentTab = 0
                },
                onBackToLogin = {
                    currentScreen = AppScreen.LOGIN
                }
            )
        }

        AppScreen.DETAIL_REQUEST_DOSEN -> {
            selectedRequest?.let { req ->
                DetailPermintaanDosenScreen(
                    request = req,
                    repository = repository,
                    onBack = { currentScreen = AppScreen.MAIN_APP }
                )
            } ?: run {
                currentScreen = AppScreen.MAIN_APP
            }
        }

        AppScreen.DETAIL_TEAM_DOSEN -> {
            selectedTeam?.let { team ->
                DetailProyekDosenScreen(
                    team = team,
                    repository = repository,
                    onBack = { currentScreen = AppScreen.MAIN_APP }
                )
            } ?: run {
                currentScreen = AppScreen.MAIN_APP
            }
        }

        AppScreen.NOTIFIKASI -> {
            NotifikasiScreen(
                role = currentRole,
                repository = repository,
                onBack = { currentScreen = AppScreen.MAIN_APP },
                onNotificationClick = { notif ->
                    currentScreen = AppScreen.MAIN_APP
                    when (notif.category) {
                        "Bimbingan" -> {
                            if (currentRole == UserRole.MAHASISWA) {
                                komunitasInitialSubView = "chat"
                                currentTab = 2
                            } else {
                                currentTab = 0
                            }
                        }
                        "Review" -> currentTab = 3
                        "Sistem" -> currentTab = if (currentRole == UserRole.MAHASISWA) 1 else 3
                        else -> currentTab = 0
                    }
                }
            )
        }

        AppScreen.MAIN_APP -> {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    val headerTitle = when (currentTab) {
                        0 -> if (currentRole == UserRole.MAHASISWA) "Inkubasi Belmawa" else "Mentorship Dosen"
                        1 -> "Eksplorasi Materi"
                        2 -> "Komunitas UNNES"
                        3 -> if (currentRole == UserRole.MAHASISWA) "Proyek & AI Checker" else "Proyek Bimbingan"
                        4 -> "Profil Pengguna"
                        else -> "Inkubasi UNNES"
                    }
                    val headerSubtitle = if (currentRole == UserRole.MAHASISWA) "Universitas Negeri Semarang" else "Sistem Pendampingan PKM & LIDM"

                    UnnesHeader(
                        title = headerTitle,
                        subtitle = headerSubtitle,
                        role = currentRole,
                        unreadNotifCount = unreadNotifCount,
                        onNotifClick = {
                            currentScreen = AppScreen.NOTIFIKASI
                        },
                        onRoleSwitchClick = {
                            val newRole = if (currentRole == UserRole.MAHASISWA) UserRole.DOSEN else UserRole.MAHASISWA
                            repository.switchRole(newRole)
                        }
                    )
                },
                bottomBar = {
                    BelmawaBottomBar(
                        currentTab = currentTab,
                        onTabSelected = { currentTab = it }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(Color(0xFFF8FAFC))
                ) {
                    when (currentTab) {
                        0 -> {
                            if (currentRole == UserRole.MAHASISWA) {
                                DashboardMahasiswaScreen(
                                    repository = repository,
                                    onNavigateToPanduan = { currentTab = 1 },
                                    onNavigateToProyek = { currentTab = 3 },
                                    onNavigateToProfil = { currentTab = 4 },
                                    onNavigateToKomunitasChat = {
                                        komunitasInitialSubView = "chat"
                                        currentTab = 2
                                    }
                                )
                            } else {
                                DashboardDosenScreen(
                                    repository = repository,
                                    onNavigateToDetailRequest = { req ->
                                        selectedRequest = req
                                        currentScreen = AppScreen.DETAIL_REQUEST_DOSEN
                                    },
                                    onNavigateToDetailTeam = { team ->
                                        selectedTeam = team
                                        currentScreen = AppScreen.DETAIL_TEAM_DOSEN
                                    },
                                    onNavigateToNotifikasi = {
                                        currentScreen = AppScreen.NOTIFIKASI
                                    },
                                    onNavigateToProfil = { currentTab = 4 },
                                    onNavigateToProyek = { currentTab = 3 },
                                    onNavigateToProposalExamples = {
                                        eksplorasiInitialSubView = "proposal_preview"
                                        currentTab = 1
                                    }
                                )
                            }
                        }

                        1 -> {
                            EksplorasiScreen(
                                repository = repository,
                                initialSubView = eksplorasiInitialSubView,
                                onConsumeInitialSubView = { eksplorasiInitialSubView = null }
                            )
                        }

                        2 -> {
                            if (currentRole == UserRole.MAHASISWA) {
                                KomunitasMahasiswaScreen(
                                    repository = repository,
                                    initialSubView = komunitasInitialSubView,
                                    onConsumeInitialSubView = { komunitasInitialSubView = null }
                                )
                            } else {
                                KomunitasDosenScreen(
                                    repository = repository,
                                    onNavigateToDetailRequest = { req ->
                                        selectedRequest = req
                                        currentScreen = AppScreen.DETAIL_REQUEST_DOSEN
                                    }
                                )
                            }
                        }

                        3 -> {
                            if (currentRole == UserRole.MAHASISWA) {
                                ProyekSayaMahasiswaScreen(repository = repository)
                            } else {
                                ProyekSayaDosenScreen(
                                    repository = repository,
                                    onNavigateToDetailTeam = { team ->
                                        selectedTeam = team
                                        currentScreen = AppScreen.DETAIL_TEAM_DOSEN
                                    }
                                )
                            }
                        }

                        4 -> {
                            if (currentRole == UserRole.MAHASISWA) {
                                ProfilMahasiswaScreen(
                                    repository = repository,
                                    onLogout = {
                                        currentScreen = AppScreen.LOGIN
                                    }
                                )
                            } else {
                                ProfilDosenScreen(
                                    repository = repository,
                                    onLogout = {
                                        currentScreen = AppScreen.LOGIN
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
