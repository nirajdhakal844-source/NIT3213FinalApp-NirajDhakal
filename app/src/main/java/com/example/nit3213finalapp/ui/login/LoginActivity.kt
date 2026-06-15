package com.example.nit3213finalapp.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.nit3213finalapp.R
import com.example.nit3213finalapp.ui.dashboard.DashboardActivity
import com.example.nit3213finalapp.viewmodel.LoginState
import com.example.nit3213finalapp.viewmodel.LoginViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class LoginActivity : AppCompatActivity() {

    private val loginViewModel: LoginViewModel by viewModel()

    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)

        observeLoginState()

        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            loginViewModel.login(
                username = username,
                password = password
            )
        }
    }

    private fun observeLoginState() {
        loginViewModel.loginState.observe(this) { state ->

            when (state) {
                is LoginState.Loading -> {
                    btnLogin.isEnabled = false
                    btnLogin.text = "Logging in..."
                }

                is LoginState.Success -> {
                    btnLogin.isEnabled = true
                    btnLogin.text = "Login"

                    val intent = Intent(
                        this,
                        DashboardActivity::class.java
                    )

                    intent.putExtra("KEYPASS", state.keypass)
                    startActivity(intent)
                }

                is LoginState.Error -> {
                    btnLogin.isEnabled = true
                    btnLogin.text = "Login"

                    Toast.makeText(
                        this,
                        state.message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}