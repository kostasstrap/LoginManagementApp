package com.straplakis.loginmanagementapp.ui.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.straplakis.loginmanagementapp.data.repository.AuthRepository
import com.straplakis.loginmanagementapp.ui.screens.ForgotPasswordScreen
import com.straplakis.loginmanagementapp.ui.theme.LoginManagementAppTheme
import com.straplakis.loginmanagementapp.utils.DarkModeManager

class ForgotPasswordActivity : ComponentActivity() {

    private val authRepository = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val darkMode = DarkModeManager.isDarkMode(this)

            LoginManagementAppTheme(darkTheme = darkMode) {
                ForgotPasswordScreen(
                    onBack = { finish() },
                    onGenerateResetLink = { userInput ->
                        generateResetLink(userInput)
                    }
                )
            }
        }
    }

    private fun generateResetLink(userInput: String) {
        authRepository.forgotPassword(
            userInput = userInput,
            onSuccess = { message, resetUrl ->
                runOnUiThread {
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(resetUrl))
                    startActivity(intent)
                }
            },
            onError = { message ->
                runOnUiThread {
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                }
            }
        )
    }
}