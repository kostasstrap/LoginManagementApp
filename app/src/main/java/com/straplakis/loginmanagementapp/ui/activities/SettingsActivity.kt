package com.straplakis.loginmanagementapp.ui.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.straplakis.loginmanagementapp.ui.screens.SettingsScreen
import com.straplakis.loginmanagementapp.ui.theme.LoginManagementAppTheme
import com.straplakis.loginmanagementapp.utils.DarkModeManager

class SettingsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val darkMode = DarkModeManager.isDarkMode(this)

            LoginManagementAppTheme(darkTheme = darkMode) {
                SettingsScreen(
                    onBack = { finish() },
                    onOpenProfile = {
                        val intent = Intent(this, ProfileActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                    },
                    onOpenOrders = { startActivity(Intent(this, OrdersActivity::class.java)) },
                    onOpenTeachers = { startActivity(Intent(this, TeachersActivity::class.java)) },
                    onOpenLessons = { startActivity(Intent(this, SubscriptionsActivity::class.java)) },
                    onOpenCalendar = { startActivity(Intent(this, CalendarActivity::class.java)) },
                    onLogout = { logoutLocally() },
                    onChangePassword = {
                        Toast.makeText(
                            this,
                            "Change Password feature will be added next.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
        }
    }

    private fun logoutLocally() {
        val sharedPref = getSharedPreferences("auth", MODE_PRIVATE)
        sharedPref.edit().remove("auth_token").apply()

        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}