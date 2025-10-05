package com.example.online.model

data class User(
    val email: String = "",
    val password: String = "",
    val role: String = "client" // "admin" أو "client"
)