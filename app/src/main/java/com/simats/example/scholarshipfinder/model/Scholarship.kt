package com.simats.example.scholarshipfinder.model

import com.google.gson.annotations.SerializedName

data class Scholarship(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("organization") val organization: String,
    @SerializedName("amount") val amount: String,
    @SerializedName("deadline") val deadline: String,
    @SerializedName("eligibility") val eligibility: String,
    @SerializedName("expired") val expired: String,
    @SerializedName("description") val description: String,
    @SerializedName("apply_url") val applyUrl: String? = null
)
