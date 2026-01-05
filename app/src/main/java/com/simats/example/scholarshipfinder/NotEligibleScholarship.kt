package com.simats.example.scholarshipfinder

data class NotEligibleScholarship(
    val name: String,
    val provider: String,
    val amount: String,
    val reason: String? = null,
    @com.google.gson.annotations.SerializedName("not_eligible_reasons")
    val reasons: List<String>? = null
)
