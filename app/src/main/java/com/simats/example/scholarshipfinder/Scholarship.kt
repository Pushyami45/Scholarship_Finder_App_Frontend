package com.simats.example.scholarshipfinder

data class Scholarship(
    val name: String,
    val description: String,
    val eligibility: String,
    val amount: String,
    val provider: String = "Unknown Provider",
    val deadline: String = "Open"
)
