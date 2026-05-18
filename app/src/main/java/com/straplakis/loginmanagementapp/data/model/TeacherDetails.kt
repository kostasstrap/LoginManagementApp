package com.straplakis.loginmanagementapp.data.model

data class TeacherLessonItem(
    val productId: Int,
    val title: String,
    val schedule: String
)

data class TeacherDetails(
    val name: String,
    val specialty: String,
    val shortBio: String,
    val bio: String,
    val icon: String
)