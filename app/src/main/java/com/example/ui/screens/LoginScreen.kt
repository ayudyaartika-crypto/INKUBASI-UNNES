package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserRole
import com.example.ui.components.unnesTextFieldColors
import com.example.ui.theme.*

@Composable
fun LoginScreen(
    initialRole: UserRole = UserRole.MAHASISWA,
    onLoginSuccess: (UserRole, String?) -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var selectedRole by remember { mutableStateOf(initialRole) }
    var email by remember { mutableStateOf("haifa@students.unnes.ac.id") }
    var password by remember { mutableStateOf("unnes2025") }
    var dosenEmail by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordVisible by remember { mutableStateOf(false) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        // Gradient Curved Header with UNNES Crest (Frame 3 & 19)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(UnnesBlue, UnnesPurpleDark)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(UnnesGold),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = "Logo UNNES",
                        tint = UnnesBlue,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "UNNES",
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    color = Color.White,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "UNIVERSITAS NEGERI SEMARANG",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Role Switcher Segmented Control
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(12.dp),
            color = Slate100
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedRole = UserRole.MAHASISWA }
                        .testTag("tab_login_mahasiswa"),
                    color = if (selectedRole == UserRole.MAHASISWA) Color.White else Color.Transparent,
                    shadowElevation = if (selectedRole == UserRole.MAHASISWA) 2.dp else 0.dp
                ) {
                    Text(
                        text = "Mahasiswa",
                        modifier = Modifier.padding(vertical = 10.dp),
                        textAlign = TextAlign.Center,
                        fontWeight = if (selectedRole == UserRole.MAHASISWA) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedRole == UserRole.MAHASISWA) UnnesPurpleDark else Slate600,
                        fontSize = 13.sp
                    )
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedRole = UserRole.DOSEN }
                        .testTag("tab_login_dosen"),
                    color = if (selectedRole == UserRole.DOSEN) Color.White else Color.Transparent,
                    shadowElevation = if (selectedRole == UserRole.DOSEN) 2.dp else 0.dp
                ) {
                    Text(
                        text = "Dosen Pembimbing",
                        modifier = Modifier.padding(vertical = 10.dp),
                        textAlign = TextAlign.Center,
                        fontWeight = if (selectedRole == UserRole.DOSEN) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedRole == UserRole.DOSEN) UnnesPurpleDark else Slate600,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (selectedRole == UserRole.MAHASISWA) {
            // Mahasiswa Login Form (Frame 3)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text = "Masuk ke Akun",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
                Text(
                    text = "Gunakan email UNNES untuk melanjutkan",
                    fontSize = 13.sp,
                    color = Slate500,
                    modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        if (emailError != null) emailError = null
                    },
                    label = { Text("Email UNNES") },
                    isError = emailError != null,
                    supportingText = emailError?.let { err -> { Text(err, color = DangerRed) } },
                    leadingIcon = {
                        Icon(imageVector = Icons.Outlined.Email, contentDescription = null, tint = Slate500)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("email_input"),
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = unnesTextFieldColors(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Outlined.Lock, contentDescription = null, tint = Slate500)
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (passwordVisible) "Sembunyikan" else "Tampilkan",
                                tint = Slate500
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = unnesTextFieldColors(),
                    singleLine = true
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = "Lupa password?",
                        color = UnnesPurpleDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { showForgotPasswordDialog = true }
                    )
                }

                if (showForgotPasswordDialog) {
                    AlertDialog(
                        onDismissRequest = { showForgotPasswordDialog = false },
                        title = { Text("Reset Kata Sandi UNNES", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                        text = {
                            Text(
                                text = "Tautan pemulihan kata sandi akun SSO UNNES dapat diakses melalui portal my.unnes.ac.id atau menggunakan tombol Masuk dengan SSO UNNES di bawah.",
                                fontSize = 13.sp,
                                color = Slate700
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = { showForgotPasswordDialog = false },
                                colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                            ) {
                                Text("Mengerti")
                            }
                        }
                    )
                }

                Button(
                    onClick = {
                        if (email.isBlank()) {
                            emailError = "Email tidak boleh kosong"
                        } else {
                            onLoginSuccess(UserRole.MAHASISWA, email.trim())
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("login_mahasiswa_submit"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                ) {
                    Text("Masuk", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Slate200)
                    Text(
                        text = "  atau  ",
                        color = Slate400,
                        fontSize = 12.sp
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Slate200)
                }

                OutlinedButton(
                    onClick = {
                        val ssoEmail = email.trim().ifBlank { "haifa@students.unnes.ac.id" }
                        onLoginSuccess(UserRole.MAHASISWA, ssoEmail)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sso_mahasiswa_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = UnnesBlue)
                ) {
                    Icon(imageVector = Icons.Default.Fingerprint, contentDescription = null, tint = UnnesBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Masuk dengan SSO UNNES", fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(text = "Belum punya akun? ", color = Slate500, fontSize = 13.sp)
                    Text(
                        text = "Daftar di sini",
                        color = UnnesPurpleDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .clickable { onNavigateToRegister() }
                            .testTag("daftar_disini_link")
                    )
                }
            }
        } else {
            // Dosen Login Form (Frame 19 & 36)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text = "Masuk ke Akun Dosen",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
                Text(
                    text = "Gunakan akun SSO UNNES untuk melanjutkan",
                    fontSize = 13.sp,
                    color = Slate500,
                    modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                )

                OutlinedTextField(
                    value = dosenEmail,
                    onValueChange = { dosenEmail = it },
                    label = { Text("Email Dosen UNNES (Opsional)") },
                    placeholder = { Text("contoh: andi.pratama@mail.unnes.ac.id", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Outlined.Email, contentDescription = null, tint = Slate500)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dosen_email_input"),
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = unnesTextFieldColors(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Info card regarding automated NIDN & data
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = UnnesPurpleLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = UnnesPurpleDark,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "NIDN, nama, fakultas, dan jurusan terisi otomatis dari akun SSO UNNES atau email Anda.",
                            fontSize = 13.sp,
                            color = UnnesPurpleDark,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { onLoginSuccess(UserRole.DOSEN, dosenEmail.trim().ifBlank { null }) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("login_dosen_sso_submit"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                ) {
                    Icon(imageVector = Icons.Default.School, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Masuk dengan SSO UNNES", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                Spacer(modifier = Modifier.height(28.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(text = "Bukan dosen? ", color = Slate500, fontSize = 13.sp)
                    Text(
                        text = "Masuk sebagai mahasiswa",
                        color = UnnesPurpleDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .clickable { selectedRole = UserRole.MAHASISWA }
                            .testTag("switch_to_mahasiswa_link")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
