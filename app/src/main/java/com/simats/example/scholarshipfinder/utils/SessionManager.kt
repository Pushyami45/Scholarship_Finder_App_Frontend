package com.simats.example.scholarshipfinder.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    
    companion object {
        private const val PREF_NAME = "ScholarshipFinderSession"
        private const val KEY_STUDENT_ID = "student_id"
        private const val KEY_STUDENT_NAME = "student_name"
        private const val KEY_STUDENT_EMAIL = "student_email"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_PROFILE_COMPLETED = "profile_completed"
        private const val KEY_REMEMBERED_EMAIL = "remembered_email"
        private const val KEY_USER_TYPE = "user_type"
    }
    
    // Save student session after login/registration
    fun saveStudentSession(studentId: Int, name: String, email: String, profileCompleted: Boolean = false, userType: String = "Student") {
        prefs.edit().apply {
            putInt(KEY_STUDENT_ID, studentId)
            putString(KEY_STUDENT_NAME, name)
            putString(KEY_STUDENT_EMAIL, email)
            putBoolean(KEY_IS_LOGGED_IN, true)
            putBoolean(KEY_PROFILE_COMPLETED, profileCompleted)
            putString(KEY_USER_TYPE, userType)
            apply()
        }
    }
    
    // Get student ID
    fun getStudentId(): Int {
        return prefs.getInt(KEY_STUDENT_ID, -1)
    }
    
    // Get student name
    fun getStudentName(): String {
        return prefs.getString(KEY_STUDENT_NAME, "") ?: ""
    }
    
    // Get student email
    fun getStudentEmail(): String {
        return prefs.getString(KEY_STUDENT_EMAIL, "") ?: ""
    }

    // Get user type
    fun getUserType(): String {
        return prefs.getString(KEY_USER_TYPE, "Student") ?: "Student"
    }
    
    // Check if logged in
    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false) && getStudentId() != -1
    }
    
    // Check if profile is completed
    fun isProfileCompleted(): Boolean {
        return prefs.getBoolean(KEY_PROFILE_COMPLETED, false)
    }
    
    // Update profile completion status
    fun setProfileCompleted(completed: Boolean) {
        prefs.edit().putBoolean(KEY_PROFILE_COMPLETED, completed).apply()
    }
    
    // Clear session (logout)
    fun clearSession() {
        // Preserve remembered email when logging out
        val rememberedEmail = getSavedEmail()
        prefs.edit().clear().apply()
        if (rememberedEmail.isNotEmpty()) {
            saveRememberMe(rememberedEmail)
        }
    }

    // ==================== Remember Me Functions ====================
    
    // Save email for "Remember Me" feature
    fun saveRememberMe(email: String) {
        prefs.edit().putString(KEY_REMEMBERED_EMAIL, email).apply()
    }
    
    // Get saved email for "Remember Me"
    fun getSavedEmail(): String {
        return prefs.getString(KEY_REMEMBERED_EMAIL, "") ?: ""
    }
    
    // Clear remembered email
    fun clearRememberedEmail() {
        prefs.edit().remove(KEY_REMEMBERED_EMAIL).apply()
    }
}
