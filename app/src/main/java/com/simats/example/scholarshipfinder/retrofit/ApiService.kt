package com.simats.example.scholarshipfinder.retrofit

import com.simats.example.scholarshipfinder.model.*
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    
    // ==================== AUTH ENDPOINTS ====================
    
    @FormUrlEncoded
    @POST("login.php")
    fun login(
        @Field("email") email: String,
        @Field("password") password: String,
        @Field("type") type: String
    ): Call<ResponseBody>

    @FormUrlEncoded
    @POST("studentregister.php")
    fun register(
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("mobile") mobile: String,
        @Field("password") password: String
    ): Call<RegisterResponse>

    // ==================== PROFILE ENDPOINTS ====================
    
    @FormUrlEncoded
    @POST("getprofile.php")
    fun getProfile(
        @Field("student_id") studentId: Int
    ): Call<FullProfileResponse>

    @FormUrlEncoded
    @POST("getprofile.php")
    fun getFullProfile(
        @Field("student_id") studentId: Int
    ): Call<ResponseBody>

    @FormUrlEncoded
    @POST("savebasicprofile.php")
    fun saveBasicProfile(
        @Field("student_id") studentId: Int,
        @Field("full_name") fullName: String,
        @Field("age") age: String,
        @Field("dob") dob: String,
        @Field("gender") gender: String,
        @Field("state") state: String,
        @Field("district") district: String,
        @Field("address") address: String
    ): Call<GenericResponse>

    @FormUrlEncoded
    @POST("savebasicprofile.php")
    fun saveBasicProfileRaw(
        @Field("student_id") studentId: Int,
        @Field("full_name") fullName: String,
        @Field("age") age: String,
        @Field("dob") dob: String,
        @Field("gender") gender: String,
        @Field("state") state: String,
        @Field("district") district: String,
        @Field("address") address: String
    ): Call<ResponseBody>

    @FormUrlEncoded
    @POST("saveacademicdetails.php")
    fun saveAcademicDetails(
        @Field("student_id") studentId: Int,
        @Field("education_level") educationLevel: String,
        @Field("college") college: String,
        @Field("course") course: String,
        @Field("year") year: String,
        @Field("percentage") percentage: String
    ): Call<GenericResponse>

    @FormUrlEncoded
    @POST("saveparentdetails.php")
    fun saveParentDetails(
        @Field("student_id") studentId: Int,
        @Field("parent_job_type") parentJobType: String,
        @Field("occupation") occupation: String
    ): Call<GenericResponse>

    @FormUrlEncoded
    @POST("saveincomedetails.php")
    fun saveIncomeDetails(
        @Field("student_id") studentId: Int,
        @Field("income_range") incomeRange: String
    ): Call<GenericResponse>

    @FormUrlEncoded
    @POST("savecategorydetails.php")
    fun saveCategoryDetails(
        @Field("student_id") studentId: Int,
        @Field("category") category: String
    ): Call<GenericResponse>

    // ==================== SCHOLARSHIP ENDPOINTS ====================
    
    // Get all scholarships with pagination
    @GET("scholarshiplist.php")
    fun getAllScholarships(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Call<ScholarshipResponse>

    // Search scholarships
    @FormUrlEncoded
    @POST("searchscholarship.php")
    fun searchScholarships(
        @Field("query") query: String
    ): Call<ScholarshipResponse>

    // Filter scholarships
    @FormUrlEncoded
    @POST("filterscholarship.php")
    fun filterScholarships(
        @Field("parent_job_type") parentJobType: String?,
        @Field("income_range") incomeRange: String?,
        @Field("category") category: String?,
        @Field("education_level") educationLevel: String?
    ): Call<ScholarshipResponse>

    // Get scholarship details
    @GET("scholarshipdetails.php")
    fun getScholarshipDetails(
        @Query("scholarship_id") scholarshipId: Int
    ): Call<ScholarshipResponse>

    // ==================== ELIGIBILITY ENDPOINTS ====================
    
    // Get eligible scholarships for student
    @GET("eligiblescholarships.php")
    fun getEligibleScholarships(
        @Query("student_id") studentId: Int
    ): Call<EligibilityResponse>

    // Get not eligible scholarships for student
    @GET("noteligiblescholarships.php")
    fun getNotEligibleScholarships(
        @Query("student_id") studentId: Int
    ): Call<EligibilityResponse>

    // ==================== SAVED SCHOLARSHIPS ENDPOINTS ====================
    
    // Get saved scholarships list
    @GET("saveslist.php")
    fun getSavedScholarships(
        @Query("student_id") studentId: Int
    ): Call<ScholarshipResponse>

    // Save a scholarship
    @FormUrlEncoded
    @POST("savescholarship.php")
    fun saveScholarship(
        @Field("student_id") studentId: Int,
        @Field("scholarship_id") scholarshipId: Int
    ): Call<GenericResponse>

    @GET("admin_scholarship_list.php")
    fun getAdminScholarships(
        @Query("status") status: String
    ): Call<AdminScholarshipListResponse>

    @FormUrlEncoded
    @POST("deletescholarship.php")
    fun deleteScholarship(
        @Field("id") id: String
    ): Call<ResponseBody>
    // Unsave a scholarship
    @FormUrlEncoded
    @POST("unsavescholarship.php")
    fun unsaveScholarship(
        @Field("student_id") studentId: Int,
        @Field("scholarship_id") scholarshipId: Int
    ): Call<GenericResponse>

    // ==================== APPLICATION ENDPOINTS ====================
    
    // Apply for scholarship
    @FormUrlEncoded
    @POST("apply.php")
    fun applyForScholarship(
        @Field("student_id") studentId: Int,
        @Field("scholarship_id") scholarshipId: Int
    ): Call<GenericResponse>

    // Get my applications
    @GET("myapplications.php")
    fun getMyApplications(
        @Query("student_id") studentId: Int
    ): Call<ScholarshipResponse>

    // ==================== DASHBOARD ENDPOINTS ====================
    
    // Get home dashboard data
    @GET("homedashboard.php")
    fun getHomeDashboard(
        @Query("student_id") studentId: Int
    ): Call<ScholarshipResponse>

    // Get recommended scholarships
    @GET("recommendedscholarships.php")
    fun getRecommendedScholarships(
        @Query("student_id") studentId: Int
    ): Call<ScholarshipResponse>
}
