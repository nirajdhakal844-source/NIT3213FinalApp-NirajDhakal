package com.example.nit3213finalapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.nit3213finalapp.data.model.LoginResponse
import com.example.nit3213finalapp.data.repository.Repository
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginViewModel(
    private val repository: Repository
) : ViewModel() {

    private val _loginState = MutableLiveData<LoginState>()

    val loginState: LiveData<LoginState>
        get() = _loginState

    fun login(
        username: String,
        password: String
    ) {
        if (username.isBlank()) {
            _loginState.value =
                LoginState.Error("Enter your first name")
            return
        }

        if (password.isBlank()) {
            _loginState.value =
                LoginState.Error("Enter your student ID")
            return
        }

        _loginState.value = LoginState.Loading

        /*
         * Assignment screen:
         * Username = Niraj
         * Password = s8141347
         *
         * API request:
         * username = s8141347
         * password = Niraj
         */
        repository.login(
            username = password,
            password = username
        ).enqueue(object : Callback<LoginResponse> {

            override fun onResponse(
                call: Call<LoginResponse>,
                response: Response<LoginResponse>
            ) {
                if (response.isSuccessful) {
                    val keypass = response.body()?.keypass

                    if (!keypass.isNullOrBlank()) {
                        _loginState.value =
                            LoginState.Success(keypass)
                    } else {
                        _loginState.value =
                            LoginState.Error(
                                "The server returned an empty keypass"
                            )
                    }
                } else {
                    val message = when (response.code()) {
                        400 -> "Invalid login request"
                        401 -> "Incorrect username or password"
                        404 -> "Login information was not found"
                        500, 502, 503, 504 ->
                            "The API server is unavailable"

                        else ->
                            "Login failed: ${response.code()}"
                    }

                    _loginState.value =
                        LoginState.Error(message)
                }
            }

            override fun onFailure(
                call: Call<LoginResponse>,
                throwable: Throwable
            ) {
                _loginState.value =
                    LoginState.Error(
                        throwable.message
                            ?: "Network connection failed"
                    )
            }
        })
    }
}

sealed class LoginState {

    data object Loading : LoginState()

    data class Success(
        val keypass: String
    ) : LoginState()

    data class Error(
        val message: String
    ) : LoginState()
}