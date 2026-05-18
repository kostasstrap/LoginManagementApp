package com.straplakis.loginmanagementapp.data.model

data class SubscriptionItem(
    val orderId: Int,
    val productId: Int,
    val title: String,
    val teacherName: String,
    val schedule: String,
    val startDate: String,
    val endDate: String,
    val startTime: String,
    val endTime: String,
    val status: String,
    val purchaseDate: String,
    val price: String,
    val currency: String,
    val image: String
)