package com.straplakis.loginmanagementapp.ui.activities

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.straplakis.loginmanagementapp.data.model.QRHistoryItem
import com.straplakis.loginmanagementapp.data.repository.QRRepository
import com.straplakis.loginmanagementapp.ui.screens.QRScreen
import com.straplakis.loginmanagementapp.ui.theme.LoginManagementAppTheme
import com.straplakis.loginmanagementapp.utils.DarkModeManager

class QRActivity : ComponentActivity() {

    private val qrRepository = QRRepository()

    private var currentQrPayload: String = ""
    private var currentHistory: List<QRHistoryItem> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val token = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("auth_token", null)

        if (token.isNullOrEmpty()) {
            finish()
            return
        }

        fetchQRData(token)
    }

    private fun fetchQRData(token: String) {
        qrRepository.fetchQRData(
            token = token,
            onSuccess = { qrPayload ->
                currentQrPayload = qrPayload
                fetchQRHistory(token)
            },
            onError = {
                runOnUiThread { finish() }
            }
        )
    }

    private fun fetchQRHistory(token: String) {
        qrRepository.fetchQRHistory(
            token = token,
            onSuccess = { history ->
                currentHistory = history
                runOnUiThread {
                    showQRScreen(token)
                }
            },
            onError = {
                runOnUiThread {
                    showQRScreen(token)
                }
            }
        )
    }

    private fun showQRScreen(token: String) {
        setContent {
            val darkMode = DarkModeManager.isDarkMode(this)

            LoginManagementAppTheme(darkTheme = darkMode) {
                QRScreen(
                    qrContent = currentQrPayload,
                    history = currentHistory,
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
                    onLogout = { logoutLocally() },
                    onShare = { bitmap ->
                        saveQRHistory(token, currentQrPayload)
                        shareQR(bitmap)
                    }
                )
            }
        }
    }

    private fun saveQRHistory(token: String, qrPayload: String) {
        qrRepository.saveQRHistory(
            token = token,
            qrPayload = qrPayload,
            onComplete = {
                fetchQRHistory(token)
            }
        )
    }

    private fun shareQR(bitmap: Bitmap) {
        val path = android.provider.MediaStore.Images.Media.insertImage(
            contentResolver,
            bitmap,
            "QR Code",
            null
        )

        val uri = android.net.Uri.parse(path)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
        }

        startActivity(Intent.createChooser(intent, "Share QR Code"))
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