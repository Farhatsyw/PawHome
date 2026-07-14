package com.example.pawhome.ui.screen.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pawhome.ui.theme.*

data class FaqItem(val question: String, val answer: String)
data class GuideStep(val emoji: String, val title: String, val desc: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpCenterScreen(
    onBack: () -> Unit,
    onNavigateToReportIssue: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("FAQ", "Cara Penggunaan")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Pusat Bantuan",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFFAFAFA)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(GradientStart, DeepPurple)),
                        RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    )
                    .padding(vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("💬", fontSize = 36.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Ada yang bisa kami bantu?",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                    Text(
                        "Temukan jawaban di bawah ini",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            // Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = PrimaryPurple
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                title,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            // Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selectedTab == 0) {
                    FaqSection()
                } else {
                    GuideSection()
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Report Issue CTA
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToReportIssue() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = LightPurple),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("🐞", fontSize = 28.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Tidak menemukan jawaban?",
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = PrimaryPurple
                            )
                            Text(
                                "Laporkan masalah ke tim kami",
                                fontFamily = PoppinsFontFamily,
                                fontSize = 12.sp,
                                color = PrimaryPurple.copy(alpha = 0.7f)
                            )
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = PrimaryPurple)
                    }
                }

                Spacer(modifier = Modifier.navigationBarsPadding())
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun FaqSection() {
    val faqList = listOf(
        FaqItem(
            "Bagaimana cara mengadopsi hewan peliharaan?",
            "Buka halaman Home, pilih hewan yang kamu minati, lalu tekan tombol 'Adopt'. Isi formulir adopsi dengan lengkap dan tunggu konfirmasi dari pemilik hewan. Kamu akan mendapat notifikasi saat permintaanmu disetujui atau ditolak."
        ),
        FaqItem(
            "Bagaimana cara mengunggah hewan untuk diadopsi?",
            "Tekan tombol '+' di halaman Home atau buka menu 'Submit Pet'. Isi informasi hewan seperti nama, jenis, usia, foto, dan lokasi. Setelah dikirim, hewan perlu diverifikasi admin sebelum tampil di daftar."
        ),
        FaqItem(
            "Berapa lama proses verifikasi hewan?",
            "Tim admin PawHome akan memverifikasi unggahanmu dalam 1x24 jam. Kamu akan mendapat notifikasi setelah proses verifikasi selesai."
        ),
        FaqItem(
            "Bagaimana cara melihat status adopsi saya?",
            "Buka menu Profil → 'Adoptions Saya'. Di sana kamu bisa melihat semua permintaan adopsi yang pernah kamu ajukan beserta statusnya."
        ),
        FaqItem(
            "Apakah saya bisa membatalkan permintaan adopsi?",
            "Saat ini pembatalan permintaan adopsi dilakukan dengan menghubungi pemilik hewan langsung melalui komunitas WhatsApp atau Discord yang tersedia di halaman Profil."
        ),
        FaqItem(
            "Mengapa akun saya tidak bisa login?",
            "Pastikan email dan password yang kamu masukkan sudah benar. Jika lupa password, gunakan fitur 'Ganti Password' setelah login. Jika akunmu terkena suspend, hubungi admin melalui Report Issue."
        ),
        FaqItem(
            "Bagaimana cara mengubah foto profil?",
            "Buka Profil → Edit Profile, lalu ketuk foto profil untuk memilih foto baru dari galerimu."
        )
    )

    Text(
        "Pertanyaan Umum",
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = TextPrimary
    )

    faqList.forEach { faq ->
        FaqCard(faq)
    }
}

@Composable
private fun FaqCard(faq: FaqItem) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(LightPurple, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("?", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold,
                        fontSize = 14.sp, color = PrimaryPurple)
                }
                Text(
                    faq.question,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    Icons.Default.ExpandMore,
                    null,
                    tint = PrimaryPurple,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(if (expanded) 180f else 0f)
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = BorderColor)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        faq.answer,
                        fontFamily = PoppinsFontFamily,
                        fontSize = 13.sp,
                        color = TextSecondary,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun GuideSection() {
    val steps = listOf(
        GuideStep("🔐", "Daftar / Masuk",
            "Buat akun baru dengan email dan password, atau langsung masuk jika sudah punya akun."),
        GuideStep("🏠", "Jelajahi Hewan",
            "Halaman Home menampilkan daftar hewan yang tersedia untuk diadopsi. Gunakan filter dan pencarian untuk menemukan hewan yang cocok."),
        GuideStep("🐾", "Lihat Detail Hewan",
            "Ketuk kartu hewan untuk melihat info lengkap: foto, usia, lokasi, dan deskripsi dari pemilik."),
        GuideStep("❤️", "Simpan Favorit",
            "Ketuk ikon hati untuk menyimpan hewan ke daftar favorit agar mudah ditemukan kembali."),
        GuideStep("📋", "Ajukan Adopsi",
            "Tekan tombol 'Adopt' di halaman detail, lalu isi formulir adopsi dengan informasi tentang dirimu."),
        GuideStep("📤", "Unggah Hewan",
            "Punya hewan yang ingin kamu carikan rumah baru? Gunakan fitur Submit Pet untuk mengunggah informasi hewan."),
        GuideStep("🔔", "Pantau Notifikasi",
            "Aktifkan notifikasi untuk mendapat update tentang status adopsi, like pada unggahanmu, dan keamanan akun."),
        GuideStep("👤", "Kelola Profil",
            "Edit nama, foto profil, dan email di halaman Edit Profile. Ubah password di menu Ganti Password.")
    )

    Text(
        "Cara Menggunakan PawHome",
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = TextPrimary
    )

    steps.forEachIndexed { index, step ->
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Step number + emoji
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(LightPurple, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(step.emoji, fontSize = 18.sp)
                    }
                    Text(
                        "${index + 1}",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 10.sp,
                        color = PrimaryPurple,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        step.title,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        step.desc,
                        fontFamily = PoppinsFontFamily,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}