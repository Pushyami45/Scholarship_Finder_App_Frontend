package com.simats.example.scholarshipfinder.model

import com.google.gson.annotations.SerializedName

data class ProfileResponse(
    val status: String,
    val message: String,
    val name: String? = null,
    val age: String? = null,
    val gender: String? = null,
    val state: String? = null,
    @SerializedName("education_level") val educationLevel: String? = null,
    val marks: String? = null,
    @SerializedName("board_university") val boardUniversity: String? = null
)
