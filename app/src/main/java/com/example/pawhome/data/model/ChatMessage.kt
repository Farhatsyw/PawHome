package com.example.pawhome.data.model

/**
 * Pesan di Chat Komunitas (1 grup global untuk semua user).
 */
data class ChatMessage(
    val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderPhotoUrl: String = "",
    val text: String = "",
    val imageUrl: String = "", // kosong jika pesan tidak menyertakan gambar
    val replyToMessageId: String = "", // kosong jika bukan balasan
    val replyToSenderName: String = "",
    val replyToText: String = "", // snapshot teks pesan yang dibalas (atau "📷 Gambar" jika yang dibalas itu gambar)
    val timestamp: Long = System.currentTimeMillis()
)
