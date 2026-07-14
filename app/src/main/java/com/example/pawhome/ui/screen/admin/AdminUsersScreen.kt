package com.example.pawhome.ui.screen.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pawhome.data.model.User
import com.example.pawhome.data.repository.BanDuration
import com.example.pawhome.data.repository.UserRepository
import com.example.pawhome.ui.theme.PrimaryPurple
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdminUsersViewModel : ViewModel() {
    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            _isLoading.value = true
            // Admin accounts are not shown here — this list is for moderating regular users only
            _users.value = UserRepository.getAllUsers().filter { it.role != "admin" }
            _isLoading.value = false
        }
    }

    fun banUser(uid: String, duration: BanDuration) {
        viewModelScope.launch {
            val res = UserRepository.banUser(uid, duration.millis)
            if (res.isSuccess) loadUsers()
        }
    }

    fun unbanUser(uid: String) {
        viewModelScope.launch {
            val res = UserRepository.unbanUser(uid)
            if (res.isSuccess) loadUsers()
        }
    }

    fun deleteUser(uid: String) {
        viewModelScope.launch {
            val res = UserRepository.deleteUser(uid)
            if (res.isSuccess) loadUsers()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsersScreen(
    onBack: () -> Unit,
    viewModel: AdminUsersViewModel = viewModel()
) {
    val users by viewModel.users.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var banDialogUser by remember { mutableStateOf<User?>(null) }
    var deleteUserDialog by remember { mutableStateOf<User?>(null) }

    banDialogUser?.let { user ->
        BanDurationDialog(
            userName = user.name,
            onDismiss = { banDialogUser = null },
            onConfirm = { duration ->
                viewModel.banUser(user.uid, duration)
                banDialogUser = null
            }
        )
    }

    deleteUserDialog?.let { user ->
        AlertDialog(
            onDismissRequest = { deleteUserDialog = null },
            title = { Text("Yakin hapus akun ${user.name}?", fontWeight = FontWeight.Bold) },
            text = { Text("Semua data akan hilang.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteUser(user.uid)
                    deleteUserDialog = null
                }) {
                    Text("Hapus", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteUserDialog = null }) { Text("Batal") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Pengguna", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = PrimaryPurple, modifier = Modifier.align(Alignment.Center))
            } else if (users.isEmpty()) {
                Text(
                    text = "Belum ada pengguna terdaftar.",
                    color = Color.Gray,
                    fontSize = 16.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    items(users) { user ->
                        val isBanned = user.bannedUntil > System.currentTimeMillis()
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = user.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = user.email.takeIf { it.isNotEmpty() } ?: "-",
                                            fontSize = 14.sp,
                                            color = Color.Gray
                                        )
                                    }
                                    if (isBanned) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFFFFEDED)
                                        ) {
                                            Text(
                                                "DIBLOKIR",
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFE53935)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Adopsi: ${user.adoptionCount}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )

                                if (isBanned) {
                                    val untilText = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
                                        .format(Date(user.bannedUntil))
                                    Text(
                                        text = "Diblokir hingga $untilText",
                                        fontSize = 12.sp,
                                        color = Color(0xFFE53935)
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                if (isBanned) {
                                    OutlinedButton(
                                        onClick = { viewModel.unbanUser(user.uid) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Buka Blokir", fontSize = 13.sp)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { banDialogUser = user },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE53935)),
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Blokir Pengguna", fontSize = 13.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                TextButton(
                                    onClick = { deleteUserDialog = user },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Hapus Akun", fontSize = 12.sp, color = Color.Red)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BanDurationDialog(
    userName: String,
    onDismiss: () -> Unit,
    onConfirm: (BanDuration) -> Unit
) {
    var selected by remember { mutableStateOf(BanDuration.ONE_WEEK) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Blokir $userName", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    "Pilih durasi pemblokiran. Pengguna tidak bisa login sampai masa blokir habis.",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(12.dp))
                BanDuration.entries.forEach { duration ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selected == duration,
                            onClick = { selected = duration }
                        )
                        Text(duration.label, fontSize = 14.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selected) }) {
                Text("Blokir", color = Color(0xFFE53935), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}