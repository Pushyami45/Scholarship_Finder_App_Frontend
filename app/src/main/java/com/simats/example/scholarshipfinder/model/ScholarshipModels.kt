package com.simats.example.scholarshipfinder.model

import com.google.gson.annotations.SerializedName

// Generic response for simple success/error messages
data class GenericResponse(
    val status: String,
    val message: String? = null
)

// Scholarship list response
data class ScholarshipResponse(
    val status: String,
    val count: Int?,
    val data: List<ScholarshipItem>?,
    val pagination: PaginationInfo?,
    val message: String?
)

data class ScholarshipItem(
    @SerializedName("scholarship_id") val scholarshipId: Int,
    val name: String,
    val provider: String?,
    val amount: String?,
    val deadline: String?,
    val description: String?,
    @SerializedName("parent_job_type") val parentJobType: String?,
    @SerializedName("income_range") val incomeRange: String?,
    val category: String?,
    @SerializedName("education_level") val educationLevel: String?,
    @SerializedName("eligibility_criteria") val eligibilityCriteria: String?,
    val benefits: String?,
    @SerializedName("documents_required") val documentsRequired: String?,
    @SerializedName("application_process") val applicationProcess: String?,
    @SerializedName("contact_info") val contactInfo: String?,
    @SerializedName("apply_url") val applyUrl: String?,
    @SerializedName("is_saved") var isSaved: Boolean?,
    @SerializedName("already_applied") val alreadyApplied: Boolean?,
    @SerializedName("not_eligible_reasons") val notEligibleReasons: List<String>?
)

data class PaginationInfo(
    @SerializedName("current_page") val currentPage: Int,
    @SerializedName("total_records") val totalRecords: Int,
    @SerializedName("total_pages") val totalPages: Int,
    @SerializedName("per_page") val perPage: Int?
)

// Profile response (Consolidated Structure)
data class FullProfileResponse(
    val status: String,
    val data: ProfileData?,
    val message: String?
)

data class ProfileData(
    @SerializedName("student_id") val studentId: Int?,
    val name: String?,
    val email: String?,
    val mobile: String?,
    /* Matches getprofile.php likely structure */
    @SerializedName("basic_details") val basic_details: BasicDetails?,
    @SerializedName("academic_details") val academic_details: AcademicDetails?,
    @SerializedName("parent_details") val parent_details: ParentDetails?,
    @SerializedName("income_details") val income_details: IncomeDetails?,
    @SerializedName("category_details") val category_details: CategoryDetails?
)

data class BasicDetails(
    val name: String?,
    val dob: String?,
    val gender: String?,
    val state: String?,
    val district: String?,
    val address: String?
)

data class AcademicDetails(
    val education_level: String?,
    val institute: String?,
    val course: String?,
    val year: String?,
    val percentage: String?
)

data class ParentDetails(
    val parent_job_type: String?,
    val occupation: String?
)

data class IncomeDetails(
    val income_range: String?
)

data class CategoryDetails(
    val category: String?
)

// Eligibility response with student profile
data class EligibilityResponse(
    val status: String,
    val count: Int?,
    val data: List<ScholarshipItem>?,
    @SerializedName("student_profile") val studentProfile: StudentProfile?,
    val message: String?
)

data class StudentProfile(
    @SerializedName("parent_job_type") val parentJobType: String?,
    @SerializedName("income_range") val incomeRange: String?,
    val category: String?,
    @SerializedName("education_level") val educationLevel: String?
)
