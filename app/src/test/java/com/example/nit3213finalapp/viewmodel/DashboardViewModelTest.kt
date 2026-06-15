package com.example.nit3213finalapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.nit3213finalapp.data.api.ApiService
import com.example.nit3213finalapp.data.model.DashboardResponse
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

class DashboardViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var apiService: ApiService
    private lateinit var repository: Repository
    private lateinit var viewModel: DashboardViewModel
    private lateinit var dashboardCall: Call<DashboardResponse>

    @Before
    fun setUp() {
        apiService = mock(ApiService::class.java)

        @Suppress("UNCHECKED_CAST")
        dashboardCall =
            mock(Call::class.java) as Call<DashboardResponse>

        repository = Repository(apiService)
        viewModel = DashboardViewModel(repository)
    }

    @Test
    fun loadDashboard_emptyKeypass_returnsError() {
        viewModel.loadDashboard("")

        val state = viewModel.dashboardState.value

        assertTrue(state is DashboardState.Error)

        assertEquals(
            "Keypass was not received",
            (state as DashboardState.Error).message
        )
    }

    @Test
    fun loadDashboard_blankKeypass_returnsError() {
        viewModel.loadDashboard("   ")

        val state = viewModel.dashboardState.value

        assertTrue(state is DashboardState.Error)

        assertEquals(
            "Keypass was not received",
            (state as DashboardState.Error).message
        )
    }

    @Test
    fun loadDashboard_validKeypass_returnsEntities() {
        val keypass = "languages"

        `when`(
            apiService.getDashboard(keypass)
        ).thenReturn(dashboardCall)

        val entities = listOf(
            mapOf(
                "name" to "English",
                "family" to "Indo-European",
                "branch" to "Germanic",
                "speakers" to 1452000000,
                "description" to
                        "A West Germanic language."
            ),
            mapOf(
                "name" to "Spanish",
                "family" to "Indo-European",
                "branch" to "Romance",
                "speakers" to 559000000,
                "description" to
                        "A Romance language."
            )
        )

        val dashboardResponse = DashboardResponse(
            entities = entities,
            entityTotal = 2
        )

        doAnswer { invocation ->
            val callback =
                invocation.getArgument<Callback<DashboardResponse>>(0)

            callback.onResponse(
                dashboardCall,
                Response.success(dashboardResponse)
            )

            null
        }.`when`(dashboardCall).enqueue(any())

        viewModel.loadDashboard(keypass)

        val state = viewModel.dashboardState.value

        assertTrue(state is DashboardState.Success)

        val returnedDashboard =
            (state as DashboardState.Success)
                .dashboardResponse

        assertEquals(
            2,
            returnedDashboard.entityTotal
        )

        assertEquals(
            2,
            returnedDashboard.entities.size
        )

        assertEquals(
            "English",
            returnedDashboard.entities[0]["name"]
        )

        assertEquals(
            "Spanish",
            returnedDashboard.entities[1]["name"]
        )

        verify(apiService).getDashboard(keypass)
    }

    @Suppress("DEPRECATION")
    @Test
    fun loadDashboard_serverError_returnsError() {
        val keypass = "languages"

        `when`(
            apiService.getDashboard(keypass)
        ).thenReturn(dashboardCall)

        val mediaType =
            MediaType.parse("application/json")

        val errorBody =
            ResponseBody.create(
                mediaType,
                """{"error":"Server error"}"""
            )

        doAnswer { invocation ->
            val callback =
                invocation.getArgument<Callback<DashboardResponse>>(0)

            callback.onResponse(
                dashboardCall,
                Response.error(
                    500,
                    errorBody
                )
            )

            null
        }.`when`(dashboardCall).enqueue(any())

        viewModel.loadDashboard(keypass)

        val state = viewModel.dashboardState.value

        assertTrue(state is DashboardState.Error)

        assertEquals(
            "Dashboard error: 500",
            (state as DashboardState.Error).message
        )
    }

    @Test
    fun loadDashboard_networkFailure_returnsError() {
        val keypass = "languages"

        `when`(
            apiService.getDashboard(keypass)
        ).thenReturn(dashboardCall)

        doAnswer { invocation ->
            val callback =
                invocation.getArgument<Callback<DashboardResponse>>(0)

            callback.onFailure(
                dashboardCall,
                IOException("Unable to connect to server")
            )

            null
        }.`when`(dashboardCall).enqueue(any())

        viewModel.loadDashboard(keypass)

        val state = viewModel.dashboardState.value

        assertTrue(state is DashboardState.Error)

        assertEquals(
            "Unable to connect to server",
            (state as DashboardState.Error).message
        )
    }
}