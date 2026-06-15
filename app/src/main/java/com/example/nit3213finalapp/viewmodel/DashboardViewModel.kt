package com.example.nit3213finalapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.nit3213finalapp.data.model.DashboardResponse
import com.example.nit3213finalapp.data.repository.Repository
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DashboardViewModel(
    private val repository: Repository
) : ViewModel() {

    private val _dashboardState =
        MutableLiveData<DashboardState>()

    val dashboardState: LiveData<DashboardState>
        get() = _dashboardState

    fun loadDashboard(keypass: String) {

        if (keypass.isBlank()) {
            _dashboardState.value =
                DashboardState.Error(
                    "Keypass was not received"
                )
            return
        }

        _dashboardState.value =
            DashboardState.Loading

        repository.getDashboard(keypass)
            .enqueue(object :
                Callback<DashboardResponse> {

                override fun onResponse(
                    call: Call<DashboardResponse>,
                    response: Response<DashboardResponse>
                ) {
                    if (response.isSuccessful) {
                        val dashboardResponse =
                            response.body()

                        if (dashboardResponse != null) {
                            _dashboardState.value =
                                DashboardState.Success(
                                    dashboardResponse
                                )
                        } else {
                            _dashboardState.value =
                                DashboardState.Error(
                                    "The server returned no data"
                                )
                        }
                    } else {
                        _dashboardState.value =
                            DashboardState.Error(
                                "Dashboard error: ${response.code()}"
                            )
                    }
                }

                override fun onFailure(
                    call: Call<DashboardResponse>,
                    throwable: Throwable
                ) {
                    _dashboardState.value =
                        DashboardState.Error(
                            throwable.message
                                ?: "Network connection failed"
                        )
                }
            })
    }
}

sealed class DashboardState {

    data object Loading : DashboardState()

    data class Success(
        val dashboardResponse: DashboardResponse
    ) : DashboardState()

    data class Error(
        val message: String
    ) : DashboardState()
}