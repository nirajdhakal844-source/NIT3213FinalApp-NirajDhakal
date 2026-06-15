package com.example.nit3213finalapp.data.repository

import com.example.nit3213finalapp.data.api.ApiService
import com.example.nit3213finalapp.data.model.DashboardResponse
import com.example.nit3213finalapp.data.model.LoginRequest
import com.example.nit3213finalapp.data.model.LoginResponse
import retrofit2.Call

class Repository(
    private val apiService: ApiService
) {

    fun login(
        username: String,
        password: String
    ): Call<LoginResponse> {

        val request = LoginRequest(
            username = username,
            password = password
        )

        return apiService.login(request)
    }

    fun getDashboard(
        keypass: String
    ): Call<DashboardResponse> {

        return apiService.getDashboard(keypass)
    }
}