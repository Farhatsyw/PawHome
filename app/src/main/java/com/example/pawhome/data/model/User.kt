package com.example.pawhome.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "", // diisi user lewat Edit Profile
    val address: String = "", // diisi user lewat Edit Profile
    val bio: String = "", // maks 100 karakter, diisi user lewat Edit Profile
    val photoUrl: String = "",
    val authProvider: String = "email", // "email" atau "google"
    val role: String = "user", // user, admin
    val favoriteIds: List<String> = emptyList(),
    val adoptionCount: Int = 0,
    val bannedUntil: Long = 0, // epoch millis; 0 = not banned, otherwise banned until this timestamp
    val createdAt: Long = System.currentTimeMillis()
)