package com.example.nit3213finalapp.data.model

data class LoginRequest(
    val username: String,
    val password: String
)

data class LoginResponse(
    val keypass: String
)

data class DashboardResponse(
    val entities: List<Map<String, Any?>>,
    val entityTotal: Int
)