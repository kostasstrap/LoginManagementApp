package com.straplakis.loginmanagementapp.ui.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.straplakis.loginmanagementapp.data.repository.AuthRepository
import com.straplakis.loginmanagementapp.ui.screens.LoginScreen
import com.straplakis.loginmanagementapp.ui.theme.LoginManagementAppTheme
import com.straplakis.loginmanagementapp.utils.DarkModeManager

class LoginActivity : ComponentActivity() {

    private val authRepository = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val darkMode = DarkModeManager.isDarkMode(this)

            LoginManagementAppTheme(darkTheme = darkMode) {
                LoginScreen(
                    onLoginClick = { username, password ->
                        handleLogin(username, password)
                    },
                    onForgotPasswordClick = {
                        startActivity(Intent(this, ForgotPasswordActivity::class.java))
                    }
                )
            }
        }
    }

    private fun handleLogin(username: String, password: String) {
        authRepository.login(
            username = username,
            password = password,
            onSuccess = { token ->
                runOnUiThread {
                    val sharedPref = getSharedPreferences("auth", MODE_PRIVATE)
                    sharedPref.edit().putString("auth_token", token).apply()
                    fetchProfileWithToken(token)
                }
            },
            onError = { message ->
                runOnUiThread {
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun fetchProfileWithToken(token: String) {
        authRepository.fetchProfile(
            token = token,
            onSuccess = { username, email, firstname, lastname, role, profilePicture ->
                runOnUiThread {
                    val intent = Intent(this, ProfileActivity::class.java)
                    intent.putExtra("username", username)
                    intent.putExtra("email", email)
                    intent.putExtra("firstname", firstname)
                    intent.putExtra("lastname", lastname)
                    intent.putExtra("role", role)
                    intent.putExtra("profile_picture", profilePicture)
                    startActivity(intent)
                }
            },
            onError = { message ->
                runOnUiThread {
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}