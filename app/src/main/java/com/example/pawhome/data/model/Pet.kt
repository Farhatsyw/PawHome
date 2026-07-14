package com.example.pawhome.data.model

data class Pet(
    val id: String = "",
    val name: String = "",
    val breed: String = "",
    val category: String = "", // Dog, Cat, Rabbit, Bird
    val gender: String = "", // Male, Female
    val age: String = "",
    val weight: String = "",
    val color: String = "",
    val vaccinated: Boolean = false,
    val sterilized: Boolean = false,
    val description: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = "",
    val city: String = "",
    val province: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val ownerPhone: String = "",
    val imageUrl: String = "",
    val gallery: List<String> = emptyList(),
    val status: String = "waiting_verification", // waiting_verification, published, rejected
    val rejectionReason: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
