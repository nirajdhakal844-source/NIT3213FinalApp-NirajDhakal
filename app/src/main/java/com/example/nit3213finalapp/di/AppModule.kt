package com.example.nit3213finalapp.di

import com.example.nit3213finalapp.data.api.ApiService
import com.example.nit3213finalapp.data.repository.Repository
import com.example.nit3213finalapp.viewmodel.DashboardViewModel
import com.example.nit3213finalapp.viewmodel.LoginViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val appModule = module {

    single {
        Retrofit.Builder()
            .baseUrl(
                "https://nit3213api.onrender.com/"
            )
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
    }

    single<ApiService> {
        get<Retrofit>()
            .create(ApiService::class.java)
    }

    single {
        Repository(
            apiService = get()
        )
    }

    viewModel {
        LoginViewModel(
            repository = get()
        )
    }

    viewModel {
        DashboardViewModel(
            repository = get()
        )
    }
}