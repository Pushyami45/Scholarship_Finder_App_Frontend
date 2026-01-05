package com.simats.example.scholarshipfinder.model

import com.google.gson.annotations.SerializedName

data class LoginResponse(
    val status: String,
    val message: String,
    @SerializedName("student_id") val student_id: Int? = null,
    @SerializedName("user_id") val userId: Int? = null,
    val name: String? = null,
    val email: String? = null,
    @SerializedName("user_type") val userType: String? = null,
    @SerializedName("profile_completed") val profile_completed: Boolean? = null
)
