package com.straplakis.loginmanagementapp.data.model

data class LessonTeacherDetails(
    val name: String,
    val specialty: String,
    val shortBio: String,
    val bio: String,
    val icon: String
)

data class LessonDetails(
    val productId: Int,
    val title: String,
    val image: String,
    val price: String,
    val description: String,
    val teacher: String,
    val teacherDetails: LessonTeacherDetails,
    val prerequisites: String
)