package com.straplakis.loginmanagementapp.ui.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.straplakis.loginmanagementapp.data.repository.LessonRepository
import com.straplakis.loginmanagementapp.ui.screens.LessonDetailScreen
import com.straplakis.loginmanagementapp.ui.theme.LoginManagementAppTheme
import com.straplakis.loginmanagementapp.utils.DarkModeManager

class SubscriptionDetailActivity : ComponentActivity() {

    private val lessonRepository = LessonRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val productId = intent.getIntExtra("product_id", 0)
        val token = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("auth_token", null)

        if (productId <= 0 || token.isNullOrEmpty()) {
            Toast.makeText(this, "Missing lesson data.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadLessonDetails(token, productId)
    }

    private fun loadLessonDetails(token: String, productId: Int) {
        lessonRepository.loadLessonDetails(
            token = token,
            productId = productId,
            onSuccess = { lesson ->
                runOnUiThread {
                    setContent {
                        val darkMode = DarkModeManager.isDarkMode(this)

                        LoginManagementAppTheme(darkTheme = darkMode) {
                            LessonDetailScreen(
                                lesson = lesson,
                                onOpenProfile = {
                                    val intent = Intent(this, ProfileActivity::class.java)
                                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                                    startActivity(intent)
                                },
                                onOpenOrders = { startActivity(Intent(this, OrdersActivity::class.java)) },
                                onOpenTeachers = { startActivity(Intent(this, TeachersActivity::class.java)) },
                                onOpenLessons = { startActivity(Intent(this, SubscriptionsActivity::class.java)) },
                                onOpenCalendar = { startActivity(Intent(this, CalendarActivity::class.java)) },
                                onOpenSettings = { startActivity(Intent(this, SettingsActivity::class.java)) },
                                onLogout = { logoutLocally() }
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