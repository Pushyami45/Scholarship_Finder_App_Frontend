package com.simats.example.scholarshipfinder.model

import com.google.gson.annotations.SerializedName

data class AdminScholarshipListResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String?,
    @SerializedName("scholarships") val scholarships: List<Scholarship>
)
