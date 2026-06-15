package com.example.nit3213finalapp.data.repository

import com.example.nit3213finalapp.data.api.ApiService
import com.example.nit3213finalapp.data.model.DashboardResponse
import com.example.nit3213finalapp.data.model.LoginRequest
import com.example.nit3213finalapp.data.model.LoginResponse
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import retrofit2.Call

class RepositoryTest {

    private lateinit var apiService: ApiService
    private lateinit var repository: Repository

    @Before
    fun setUp() {
        apiService = mock(ApiService::class.java)
        repository = Repository(apiService)
    }

    @Test
    fun login_correctCredentials_callsApiService() {
        val loginRequest = LoginRequest(
            username = "s8141347",
            password = "Niraj"
        )

        @Suppress("UNCHECKED_CAST")
        val expectedCall =
            mock(Call::class.java) as Call<LoginResponse>

        `when`(
            apiService.login(loginRequest)
        ).thenReturn(expectedCall)

        val actualCall = repository.login(
            username = "s8141347",
            password = "Niraj"
        )

        assertSame(expectedCall, actualCall)

        verify(apiService).login(loginRequest)
    }

    @Test
    fun getDashboard_validKeypass_callsApiService() {
        val keypass = "languages"

        @Suppress("UNCHECKED_CAST")
        val expectedCall =
            mock(Call::class.java) as Call<DashboardResponse>

        `when`(
            apiService.getDashboard(keypass)
        ).thenReturn(expectedCall)

        val actualCall =
            repository.getDashboard(keypass)

        assertSame(expectedCall, actualCall)

        verify(apiService).getDashboard(keypass)
    }
}