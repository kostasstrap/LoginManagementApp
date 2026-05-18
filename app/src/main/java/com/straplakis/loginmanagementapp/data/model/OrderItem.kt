package com.straplakis.loginmanagementapp.data.model

data class OrderItem(
    val orderId: Int,
    val date: String,
    val status: String,
    val total: String,
    val currency: String,
    val productId: Int,
    val title: String,
    val image: String,
    val price: String
)

data class FullLessonDetails(
    val productId: Int,
    val title: String,
    val image: String,
    val price: String,
    val description: String,
    val teacher: String,
    val prerequisites: String
)