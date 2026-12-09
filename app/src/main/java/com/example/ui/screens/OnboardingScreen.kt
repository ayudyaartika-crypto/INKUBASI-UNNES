package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.UserRole
import com.example.ui.theme.*

@Composable
fun OnboardingScreen(
    onNavigateToLogin: (UserRole) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // UNNES Header Badge
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(UnnesGold),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = "UNNES Logo",
                        tint = UnnesBlue,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "UNNES",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = UnnesBlue,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "UNIVERSITAS NEGERI SEMARANG",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate500
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Title & Subtitle
            Text(
                text = "Mobile\nLearning",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = UnnesBlue,
                textAlign = TextAlign.Center,
                lineHeight = 36.sp
            )

            Box(
                modifier = Modifier
                    .width(60.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(UnnesGold)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Inkubasi Kompetisi Belmawa UNNES",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Slate700,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "\"Langkah kecil hari ini, prestasi besar esok nanti.\"",
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic,
                color = UnnesPurpleDark,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Hero Illustration
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .height(310.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(UnnesPurpleLight),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.unnes_onboarding_hero_1794475906945),
                    contentDescription = "Ilustrasi Mahasiswi Prestasi UNNES",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Bottom gradient wave overlay
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, UnnesBlue.copy(alpha = 0.85f))
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Buttons for Roles
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { onNavigateToLogin(UserRole.MAHASISWA) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("masuk_mahasiswa_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UnnesPurpleDark)
                ) {
                    Text(
                        text = "Masuk sebagai Mahasiswa",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null)
                }

                OutlinedButton(
                    onClick = { onNavigateToLogin(UserRole.DOSEN) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("masuk_dosen_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = UnnesBlue)
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = UnnesBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Masuk sebagai Dosen Pembimbing",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = UnnesBlue
                    )
                }
            }
        }
    }
}
