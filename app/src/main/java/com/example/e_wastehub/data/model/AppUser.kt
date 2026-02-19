package com.example.e_wastehub.data.model

data class AppUser(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "USER",
    val createdAt: Long = System.currentTimeMillis()
)
