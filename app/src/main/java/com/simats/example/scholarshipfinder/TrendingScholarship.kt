package com.simats.example.scholarshipfinder

data class TrendingScholarship(
    val rank: Int,
    val name: String,
    val ministry: String,
    val description: String,
    val amount: String,
    val deadline: String,
    val isTrending: Boolean,
    val isPopular: Boolean
)
