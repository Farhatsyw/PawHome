package com.example.pawhome.ui.screen.chat

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.pawhome.data.model.ChatMessage
import com.example.pawhome.data.model.User
import com.example.pawhome.data.repository.AuthRepository
import com.example.pawhome.data.repository.CommunityChatRepository
import com.example.pawhome.ui.theme.*
import com.example.pawhome.util.CloudinaryHelper
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ─────────────────────────────────────────────────────────────────────────────
// ViewModel
// ─────────────────────────────────────────────────────────────────────────────

class ChatViewModel : ViewModel() {
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    // Pesan yang sedang di-reply (null jika tidak ada)
    private val _replyTarget = MutableStateFlow<ChatMessage?>(null)
    val replyTarget: StateFlow<ChatMessage?> = _replyTarget

    private var listenerRegistration: ListenerRegistration? = null

    init {
        viewModelScope.launch {
            _currentUser.value = AuthRepository.getCurrentUser()
        }
        startListening()
    }

    private fun startListening() {
        listenerRegistration = CommunityChatRepository.listenToMessages { newMessages ->
            _messages.value = newMessages
        }
    }

    fun setReplyTarget(message: ChatMessage?) {
        _replyTarget.value = message
    }

    fun sendMessage(text: String, imageUri: Uri?, context: android.content.Context) {
        val user = _currentUser.value ?: run {
            _errorMessage.value = "Kamu harus login untuk mengirim pesan"
            return
        }
        if (text.isBlank() && imageUri == null) return

        viewModelScope.launch {
            _isSending.value = true
            _errorMessage.value = null
            try {
                var imageUrl = ""
                if (imageUri != null) {
                    imageUrl = CloudinaryHelper.uploadImage(imageUri, context, filenamePrefix = "chat_")
                        ?: throw Exception("Gagal mengunggah gambar")
                }

                val replyTo = _replyTarget.value
                val message = ChatMessage(
                    senderId = user.uid,
                    senderName = user.name.ifBlank { "Pengguna PawHome" },
                    senderPhotoUrl = user.photoUrl,
                    text = text.trim(),
                    imageUrl = imageUrl,
                    replyToMessageId = replyTo?.id ?: "",
                    replyToSenderName = replyTo?.senderName ?: "",
                    replyToText = replyTo?.let {
                        it.text.ifBlank { if (it.imageUrl.isNotEmpty()) "📷 Gambar" else "" }
                    } ?: ""
                )

                val result = CommunityChatRepository.sendMessage(message)
                result.onFailure { e -> _errorMessage.value = e.message ?: "Gagal mengirim pesan" }

                _replyTarget.value = null
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Gagal mengirim pesan"
            } finally {
                _isSending.value = false
            }
        }
    }

    fun deleteMessage(messageId: String) {
        viewModelScope.launch {
            CommunityChatRepository.deleteMessage(messageId)
        }
    }

    fun clearError() { _errorMessage.value = null }

    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Screen
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    onBack: () -> Unit,
    viewModel: ChatViewModel = viewModel()
) {
    val context = LocalContext.current
    val messages by viewModel.messages.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val isSending by viewModel.isSending.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val replyTarget by viewModel.replyTarget.collectAsState()

    var messageText by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var previewImageUrl by remember { mutableStateOf<String?>(null) } // untuk lihat gambar full-screen

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> selectedImageUri = uri }

    // Auto-scroll ke pesan paling baru setiap kali ada pesan baru masuk
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Komunitas PawHome 🐾",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Text(
                            "Ngobrol bareng pecinta hewan lainnya",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFFAFAFA)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Daftar pesan ─────────────────────────────────────────────
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(top = 80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("💬", fontSize = 48.sp)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "Belum ada obrolan",
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextSecondary
                                )
                                Text(
                                    "Jadilah yang pertama menyapa komunitas!",
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                items(messages, key = { it.id }) { message ->
                    val isMine = message.senderId == currentUser?.uid
                    val isAdmin = currentUser?.role == "admin"
                    ChatMessageBubble(
                        message = message,
                        isMine = isMine,
                        isAdmin = isAdmin,
                        onReplyClick = { viewModel.setReplyTarget(message) },
                        onDeleteClick = { viewModel.deleteMessage(message.id) },
                        onImageClick = { previewImageUrl = message.imageUrl }
                    )
                }
            }

            errorMessage?.let {
                Text(
                    it,
                    fontFamily = PoppinsFontFamily,
                    fontSize = 12.sp,
                    color = DangerRed,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            // ── Preview reply (kalau sedang membalas pesan tertentu) ──────
            replyTarget?.let { target ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF0EBFF))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Membalas ${target.senderName}",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = PrimaryPurple
                        )
                        Text(
                            target.text.ifBlank { if (target.imageUrl.isNotEmpty()) "📷 Gambar" else "" },
                            fontFamily = PoppinsFontFamily,
                            fontSize = 12.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { viewModel.setReplyTarget(null) }) {
                        Icon(Icons.Default.Close, contentDescription = "Batal balas", modifier = Modifier.size(18.dp))
                    }
                }
            }

            // ── Preview gambar yang dipilih (belum dikirim) ───────────────
            selectedImageUri?.let { uri ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = uri,
                        contentDescription = "Preview",
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Gambar siap dikirim",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { selectedImageUri = null }) {
                        Icon(Icons.Default.Close, contentDescription = "Batal", modifier = Modifier.size(18.dp))
                    }
                }
            }

            // ── Input bar ──────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = { imagePicker.launch("image/*") }) {
                    Icon(Icons.Default.Image, contentDescription = "Kirim gambar", tint = PrimaryPurple)
                }

                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Tulis pesan...", fontFamily = PoppinsFontFamily, fontSize = 14.sp) },
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f)
                    )
                )

                val canSend = (messageText.isNotBlank() || selectedImageUri != null) && !isSending
                IconButton(
                    onClick = {
                        val textToSend = messageText
                        val imageToSend = selectedImageUri
                        messageText = ""
                        selectedImageUri = null
                        viewModel.sendMessage(textToSend, imageToSend, context)
                    },
                    enabled = canSend,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (canSend) PrimaryPurple else Color.LightGray)
                ) {
                    if (isSending) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    // ── Full-screen image preview overlay ───────────────────────────────
    previewImageUrl?.let { url ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.9f))
                .clickable { previewImageUrl = null },
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = url,
                contentDescription = "Gambar diperbesar",
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Komponen bubble pesan
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun ChatMessageBubble(
    message: ChatMessage,
    isMine: Boolean,
    isAdmin: Boolean = false,
    onReplyClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onImageClick: () -> Unit
) {
    var showActions by remember { mutableStateOf(false) }
    val bubbleColor = if (isMine) PrimaryPurple else Color.White
    val textColor = if (isMine) Color.White else TextPrimary
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale("id", "ID")) }

    val canDelete = isAdmin || (isMine && System.currentTimeMillis() - message.timestamp < 30 * 60 * 1000L)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        if (!isMine) {
            // Avatar kecil untuk pesan orang lain
            if (message.senderPhotoUrl.isNotEmpty()) {
                AsyncImage(
                    model = message.senderPhotoUrl,
                    contentDescription = message.senderName,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .align(Alignment.Bottom),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(PrimaryPurple.copy(alpha = 0.2f))
                        .align(Alignment.Bottom),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        message.senderName.firstOrNull()?.uppercase() ?: "?",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = PrimaryPurple
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
        }

        Column(
            modifier = Modifier.widthIn(max = 270.dp),
            horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
        ) {
            if (!isMine) {
                Text(
                    message.senderName,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = PrimaryPurple,
                    modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                )
            }

            Card(
                shape = RoundedCornerShape(
                    topStart = if (isMine) 16.dp else 4.dp,
                    topEnd = if (isMine) 4.dp else 16.dp,
                    bottomStart = 16.dp,
                    bottomEnd = 16.dp
                ),
                colors = CardDefaults.cardColors(containerColor = bubbleColor),
                elevation = CardDefaults.cardElevation(1.dp),
                modifier = Modifier.clickable { showActions = !showActions }
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    // Reply preview di dalam bubble
                    if (message.replyToMessageId.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    (if (isMine) Color.White else PrimaryPurple).copy(alpha = 0.15f),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(8.dp)
                        ) {
                            Text(
                                message.replyToSenderName,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = textColor.copy(alpha = 0.9f)
                            )
                            Text(
                                message.replyToText,
                                fontFamily = PoppinsFontFamily,
                                fontSize = 11.sp,
                                color = textColor.copy(alpha = 0.75f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                    }

                    // Gambar (jika ada)
                    if (message.imageUrl.isNotEmpty()) {
                        AsyncImage(
                            model = message.imageUrl,
                            contentDescription = "Gambar",
                            modifier = Modifier
                                .widthIn(max = 220.dp)
                                .heightIn(max = 220.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onImageClick() },
                            contentScale = ContentScale.Crop
                        )
                        if (message.text.isNotEmpty()) Spacer(Modifier.height(6.dp))
                    }

                    // Teks pesan
                    if (message.text.isNotEmpty()) {
                        Text(
                            message.text,
                            fontFamily = PoppinsFontFamily,
                            fontSize = 14.sp,
                            color = textColor
                        )
                    }

                    Spacer(Modifier.height(2.dp))
                    Text(
                        timeFormat.format(Date(message.timestamp)),
                        fontFamily = PoppinsFontFamily,
                        fontSize = 10.sp,
                        color = textColor.copy(alpha = 0.6f),
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }

            // Tombol aksi (Reply / Delete) — muncul setelah bubble di-tap
            if (showActions) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp)
                ) {
                    Text(
                        "Balas",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = PrimaryPurple,
                        modifier = Modifier.clickable {
                            onReplyClick()
                            showActions = false
                        }
                    )
                    if (canDelete) {
                        Text(
                            "Hapus",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = DangerRed,
                            modifier = Modifier.clickable {
                                onDeleteClick()
                                showActions = false
                            }
                        )
                    }
                }
            }
        }
    }
}
