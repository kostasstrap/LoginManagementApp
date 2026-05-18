package com.straplakis.loginmanagementapp.data.model

data class TeacherItem(
    val name: String,
    val details: TeacherDetails,
    val lessons: List<TeacherLessonItem>
)