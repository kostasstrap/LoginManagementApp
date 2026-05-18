package com.straplakis.loginmanagementapp.ui.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.straplakis.loginmanagementapp.data.repository.OrdersRepository
import com.straplakis.loginmanagementapp.ui.screens.OrdersScreen
import com.straplakis.loginmanagementapp.ui.theme.LoginManagementAppTheme
import com.straplakis.loginmanagementapp.utils.DarkModeManager

class OrdersActivity : ComponentActivity() {

    private val ordersRepository = OrdersRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val token = getSharedPreferences("auth", MODE_PRIVATE).getString("auth_token", null)

        if (token.isNullOrEmpty()) {
            Toast.makeText(this, "Please login again.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadOrders(token)
    }

    private fun loadOrders(token: String) {
        ordersRepository.loadOrders(
            token = token,
            onSuccess = { orders ->
                runOnUiThread {
                    setContent {
                        val darkMode = DarkModeManager.isDarkMode(this)

                        LoginManagementAppTheme(darkTheme = darkMode) {
                            OrdersScreen(
                                orders = orders,
                                onOpenProfile = {
                                    val intent = Intent(this, ProfileActivity::class.java)
                                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                                    startActivity(intent)
                                },
                                onOpenOrders = { },
                                onOpenTeachers = { startActivity(Intent(this, TeachersActivity::class.java)) },
                                onOpenLessons = { startActivity(Intent(this, SubscriptionsActivity::class.java)) },
                                onOpenCalendar = { startActivity(Intent(this, CalendarActivity::class.java)) },
                                onOpenSettings = { startActivity(Intent(this, SettingsActivity::class.java)) },
                                onLogout = { logoutLocally() },
                                onViewSubscription = { productId ->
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