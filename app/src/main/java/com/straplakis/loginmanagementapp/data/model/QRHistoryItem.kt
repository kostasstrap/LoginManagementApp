package com.straplakis.loginmanagementapp.data.model

data class QRHistoryItem(
    val id: Int,
    val scanType: String,
    val deviceInfo: String,
    val scannedAt: String
)