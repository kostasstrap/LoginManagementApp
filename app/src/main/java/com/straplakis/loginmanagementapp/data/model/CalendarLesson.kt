package com.straplakis.loginmanagementapp.data.model

data class CalendarLesson(
    val productId: Int,
    val title: String,
    val schedule: String,
    val startDate: String,
    val endDate: String,
    val startTime: String,
    val endTime: String,
    val orderId: Int,
    val status: String
)

data class CalendarEvent(
    val date: String,
    val dayName: String,
    val title: String,
    val startTime: String,
    val endTime: String,
    val orderId: Int,
    val status: String
)