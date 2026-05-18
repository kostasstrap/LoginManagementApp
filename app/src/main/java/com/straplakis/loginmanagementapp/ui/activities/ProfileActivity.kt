package com.straplakis.loginmanagementapp.ui.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.straplakis.loginmanagementapp.ui.screens.ProfileScreen
import com.straplakis.loginmanagementapp.ui.theme.LoginManagementAppTheme
import com.straplakis.loginmanagementapp.utils.DarkModeManager
import com.straplakis.loginmanagementapp.data.repository.AuthRepository

class ProfileActivity : ComponentActivity() {

    private val authRepository = AuthRepository()
    private var lastDarkModeValue: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lastDarkModeValue = DarkModeManager.isDarkMode(this)

        val username = intent.getStringExtra("username") ?: "Unknown"
        val email = intent.getStringExtra("email") ?: "Unknown"
        val firstname = intent.getStringExtra("firstname") ?: "Unknown"
        val lastname = intent.getStringExtra("lastname") ?: "Unknown"
        val profilePicture = intent.getStringExtra("profile_picture") ?: ""

        setContent {
            val darkMode = DarkModeManager.isDarkMode(this)

            LoginManagementAppTheme(darkTheme = darkMode) {
                ProfileScreen(
                    username = username,
                    email = email,
                    firstname = firstname,
                    lastname = lastname,
                    profilePictureUrl = profilePicture,
                    onShowQR = {
                        val qrIntent = Intent(this, QRActivity::class.java)
                        qrIntent.putExtra("username", username)
                        startActivity(qrIntent)
                    },
                    onOpenOrders = {
                        startActivity(Intent(this, OrdersActivity::class.java))
                    },
                    onOpenTeachers = {
                        startActivity(Intent(this, TeachersActivity::class.java))
                    },
                    onOpenLessons = {
                        startActivity(Intent(this, SubscriptionsActivity::class.java))
                    },
                    onOpenCalendar = {
                        startActivity(Intent(this, CalendarActivity::class.java))
                    },
                    onLogout = {
                        logoutUser()
                    },
                    onOpenSettings = {
                        startActivity(Intent(this, SettingsActivity::class.java))
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()

        val currentDarkMode = DarkModeManager.isDarkMode(this)
        if (currentDarkMode != lastDarkModeValue) {
            lastDarkModeValue = currentDarkMode
            recreate()
        }
    }

    private fun logoutUser() {
        val sharedPref = getSharedPreferences("auth", MODE_PRIVATE)
        val token = sharedPref.getString("auth_token", null)

        if (token.isNullOrEmpty()) {
            Toast.makeText(this, "No token found. Please login again.", Toast.LENGTH_SHORT).show()
            navigateToLogin()
            return
        }

        authRepository.logout(
            token = token,
            onSuccess = {
                runOnUiThread {
                    sharedPref.edit().remove("auth_token").apply()
                    Toast.makeText(this, "Logout successful.", Toast.LENGTH_SHORT).show()
                    navigateToLogin()
                }
            },
            onError = { message ->
                runOnUiThread {
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}