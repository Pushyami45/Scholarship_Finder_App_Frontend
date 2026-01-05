package com.simats.example.scholarshipfinder

import com.simats.example.scholarshipfinder.model.Scholarship

data class AdminScholarshipListResponse(
    val status: String,
    val data: List<Scholarship>,
    val filter: String?
)
