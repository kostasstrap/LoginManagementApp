package com.straplakis.loginmanagementapp.data.model

data class UserProfile(
    val username: String,
    val email: String,
    val firstname: String,
    val lastname: String,
    val role: String,
    val profilePicture: String
)