package com.example.pawhome.data.model

data class AdoptionRequest(
    val id: String = "",
    val petId: String = "",
    val petName: String = "",
    val petImageUrl: String = "",
    val petOwnerId: String = "",
    val userId: String = "",
    val userName: String = "",
    val phone: String = "",
    val address: String = "",
    val notes: String = "",
    val status: String = "pending", // pending, approved, rejected
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)