package com.straplakis.loginmanagementapp.ui.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.straplakis.loginmanagementapp.data.repository.SubscriptionsRepository
import com.straplakis.loginmanagementapp.ui.screens.SubscriptionsScreen
import com.straplakis.loginmanagementapp.ui.theme.LoginManagementAppTheme
import com.straplakis.loginmanagementapp.utils.DarkModeManager

class SubscriptionsActivity : ComponentActivity() {

    private val subscriptionsRepository = SubscriptionsRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val token = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("auth_token", null)

        if (token.isNullOrEmpty()) {
            Toast.makeText(this, "Please login again.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadSubscriptions(token)
    }

    private fun loadSubscriptions(token: String) {
        subscriptionsRepository.loadSubscriptions(
            token = token,
            onSuccess = { subscriptions ->
                runOnUiThread {
                    setContent {
                        val darkMode = DarkModeManager.isDarkMode(this)

                        LoginManagementAppTheme(darkTheme = darkMode) {
                            SubscriptionsScreen(
                                subscriptions = subscriptions,
                                onOpenProfile = {
                                    val intent = Intent(this, ProfileActivity::class.java)
                                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                                    startActivity(intent)
                                },
                                onOpenOrders = { startActivity(Intent(this, OrdersActivity::class.java)) },
                                onOpenTeachers = { startActivity(Intent(this, TeachersActivity::class.java)) },
                                onOpenLessons = { },
                                onOpenCalendar = { startActivity(Intent(this, CalendarActivity::class.java)) },
                                onOpenSettings = { startActivity(Intent(this, SettingsActivity::class.java)) },
                                onLogout = { logoutLocally() },
                                onOpenSubscription = { productId ->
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