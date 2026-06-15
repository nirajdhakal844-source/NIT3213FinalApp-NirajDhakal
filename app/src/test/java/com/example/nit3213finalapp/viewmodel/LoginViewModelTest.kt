package com.example.nit3213finalapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.nit3213finalapp.data.api.ApiService
import com.example.nit3213finalapp.data.model.LoginRequest
import com.example.nit3213finalapp.data.model.LoginResponse
import com.example.nit3213finalapp.data.repository.Repository
import okhttp3.MediaType
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.doAnswer
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.IOException

class LoginViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var apiService: ApiService
    private lateinit var repository: Repository
    private lateinit var viewModel: LoginViewModel
    private lateinit var loginCall: Call<LoginResponse>

    @Before
    fun setUp() {
        apiService = mock(ApiService::class.java)

        @Suppress("UNCHECKED_CAST")
        loginCall =
            mock(Call::class.java) as Call<LoginResponse>

        repository = Repository(apiService)
        viewModel = LoginViewModel(repository)
    }

    @Test
    fun login_emptyUsername_returnsError() {
        viewModel.login(
            username = "",
            password = "s8141347"
        )

        val state = viewModel.loginState.value

        assertTrue(state is LoginState.Error)

        assertEquals(
            "Enter your first name",
            (state as LoginState.Error).message
        )
    }

    @Test
    fun login_emptyPassword_returnsError() {
        viewModel.login(
            username = "Niraj",
            password = ""
        )

        val state = viewModel.loginState.value

        assertTrue(state is LoginState.Error)

        assertEquals(
            "Enter your student ID",
            (state as LoginState.Error).message
        )
    }

    @Test
    fun login_validCredentials_returnsKeypass() {
        val apiRequest = LoginRequest(
            username = "s8141347",
            password = "Niraj"
        )

        `when`(apiService.login(apiRequest))
            .thenReturn(loginCall)

        doAnswer { invocation ->
            val callback =
                invocation.getArgument<Callback<LoginResponse>>(0)

            callback.onResponse(
                loginCall,
                Response.success(
                    LoginResponse(
                        keypass = "languages"
                    )
                )
            )

            null
        }.`when`(loginCall).enqueue(any())

        viewModel.login(
            username = "Niraj",
            password = "s8141347"
        )

        val state = viewModel.loginState.value

        assertTrue(state is LoginState.Success)

        assertEquals(
            "languages",
            (state as LoginState.Success).keypass
        )

        verify(apiService).login(apiRequest)
    }

    @Suppress("DEPRECATION")
    @Test
    fun login_unauthorisedResponse_returnsError() {
        val apiRequest = LoginRequest(
            username = "s8141347",
            password = "WrongName"
        )

        `when`(apiService.login(apiRequest))
            .thenReturn(loginCall)

        val mediaType =
            MediaType.parse("application/json")

        val errorBody =
            ResponseBody.create(
                mediaType,
                """{"error":"Unauthorized"}"""
            )

        doAnswer { invocation ->
            val callback =
                invocation.getArgument<Callback<LoginResponse>>(0)

            callback.onResponse(
                loginCall,
                Response.error(
                    401,
                    errorBody
                )
            )

            null
        }.`when`(loginCall).enqueue(any())

        viewModel.login(
            username = "WrongName",
            password = "s8141347"
        )

        val state = viewModel.loginState.value

        assertTrue(state is LoginState.Error)

        assertEquals(
            "Incorrect username or password",
            (state as LoginState.Error).message
        )
    }

    @Test
    fun login_networkFailure_returnsError() {
        val apiRequest = LoginRequest(
            username = "s8141347",
            password = "Niraj"
        )

        `when`(apiService.login(apiRequest))
            .thenReturn(loginCall)

        doAnswer { invocation ->
            val callback =
                invocation.getArgument<Callback<LoginResponse>>(0)

            callback.onFailure(
                loginCall,
                IOException("No internet connection")
            )

            null
        }.`when`(loginCall).enqueue(any())

        viewModel.login(
            username = "Niraj",
            password = "s8141347"
        )

        val state = viewModel.loginState.value

        assertTrue(state is LoginState.Error)

        assertEquals(
            "No internet connection",
            (state as LoginState.Error).message
        )
    }
}