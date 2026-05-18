package com.straplakis.loginmanagementapp.ui.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.straplakis.loginmanagementapp.data.repository.TeachersRepository
import com.straplakis.loginmanagementapp.ui.screens.TeachersScreen
import com.straplakis.loginmanagementapp.ui.theme.LoginManagementAppTheme
import com.straplakis.loginmanagementapp.utils.DarkModeManager

class TeachersActivity : ComponentActivity() {

    private val teachersRepository = TeachersRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val token = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("auth_token", null)

        if (token.isNullOrEmpty()) {
            Toast.makeText(this, "Please login again.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadTeachers(token)
    }

    private fun loadTeachers(token: String) {
        teachersRepository.loadTeachers(
            token = token,
            onSuccess = { teachers ->
                runOnUiThread {
                    setContent {
                        val darkMode = DarkModeManager.isDarkMode(this)

                        LoginManagementAppTheme(darkTheme = darkMode) {
                            TeachersScreen(
                                teachers = teachers,
                                onOpenProfile = {
                                    val intent = Intent(this, ProfileActivity::class.java)
                                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                                    startActivity(intent)
                                },
                                onOpenOrders = { startActivity(Intent(this, OrdersActivity::class.java)) },
                                onOpenTeachers = { },
                                onOpenLessons = { startActivity(Intent(this, SubscriptionsActivity::class.java)) },
                                onOpenCalendar = { startActivity(Intent(this, CalendarActivity::class.java)) },
                                onOpenSettings = { startActivity(Intent(this, SettingsActivity::class.java)) },
                                onLogout = { logoutLocally() },
                                onSubscriptionClick = { productId ->
                                    val intent = Intent(this, SubscriptionDetailActivity::class.java)
                                    intent.putExtra("product_id", productId)
                                    startActivity(intent)
                                }
                            )
                        }
                    }
                }
            },
            onError = { message ->
                runOnUiThread {
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        )
    }

    private fun logoutLocally() {
        getSharedPreferences("auth", MODE_PRIVATE)
            .edit()
            .remove("auth_token")
            .apply()

        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}