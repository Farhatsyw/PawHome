package com.example.pawhome.ui.screen.admin

import androidx.compose.foundation.layout.*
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
import com.example.pawhome.data.repository.SettingsRepository
import com.example.pawhome.ui.theme.PrimaryPurple
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AdminCommunityLinksViewModel : ViewModel() {
    private val _whatsappLink = MutableStateFlow("")
    val whatsappLink: StateFlow<String> = _whatsappLink

    private val _discordLink = MutableStateFlow("")
    val discordLink: StateFlow<String> = _discordLink

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving

    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess

    init { load() }

    fun load() {
        viewModelScope.launch {
            _isLoading.value = true
            val links = SettingsRepository.getCommunityLinks()
            _whatsappLink.value = links.whatsappLink
            _discordLink.value = links.discordLink
            _isLoading.value = false
        }
    }

    fun onWhatsappChange(v: String) { _whatsappLink.value = v }
    fun onDiscordChange(v: String) { _discordLink.value = v }

    fun save() {
        viewModelScope.launch {
            _isSaving.value = true
            val res = SettingsRepository.updateCommunityLinks(_whatsappLink.value.trim(), _discordLink.value.trim())
            _isSaving.value = false
            _saveSuccess.value = res.isSuccess
        }
    }

    fun resetSaveSuccess() { _saveSuccess.value = false }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminCommunityLinksScreen(
    onBack: () -> Unit,
    viewModel: AdminCommunityLinksViewModel = viewModel()
) {
    val whatsappLink by viewModel.whatsappLink.collectAsState()
    val discordLink by viewModel.discordLink.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val saveSuccess by viewModel.saveSuccess.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            snackbarHostState.showSnackbar("Tautan tersimpan")
            viewModel.resetSaveSuccess()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Tautan Komunitas", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            if (isLoading) {
                CircularProgressIndicator(color = PrimaryPurple, modifier = Modifier.align(Alignment.Center))
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                ) {
                    Text(
                        "Atur tautan grup yang dibagikan ke pengguna untuk komunitas WhatsApp dan Discord.",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text("WhatsApp Group Link", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = whatsappLink,
                        onValueChange = viewModel::onWhatsappChange,
                        placeholder = { Text("https://chat.whatsapp.com/...") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text("Tautan Server Discord", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = discordLink,
                        onValueChange = viewModel::onDiscordChange,
                        placeholder = { Text("https://discord.gg/...") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    Button(
                        onClick = { viewModel.save() },
                        enabled = !isSaving,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.height(20.dp).width(20.dp))
                        } else {
                            Text("Simpan", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
