package com.simats.example.scholarshipfinder

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import com.simats.example.scholarshipfinder.utils.SessionManager
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class BasicProfileActivity : AppCompatActivity() {
    
    private lateinit var sessionManager: SessionManager
    private lateinit var prefs: SharedPreferences
    private var currentStep = 1
    private val totalSteps = 6
    
    // Step 1: Personal Details
    private lateinit var nameEditText: TextInputEditText
    private lateinit var ageEditText: TextInputEditText
    private lateinit var genderAutoComplete: AutoCompleteTextView
    private lateinit var stateAutoComplete: AutoCompleteTextView
    
    // Step 2: Education Details
    private lateinit var educationEditText: AutoCompleteTextView
    private lateinit var marksEditText: TextInputEditText
    private lateinit var boardEditText: TextInputEditText
    
    // Step 3: Family Income
    private lateinit var incomeRadioGroup: RadioGroup
    
    // Step 4: Category & Reservation
    private lateinit var categoryChipGroup: ChipGroup
    
    // Step 5: Disability & Minority
    private lateinit var disabilityRadioGroup: RadioGroup
    private lateinit var minorityRadioGroup: RadioGroup
    
    // Step 6: Review
    private lateinit var reviewContainer: View
    
    // Common views
    private lateinit var stepText: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var nextButton: Button
    private lateinit var backButton: ImageButton
    
    // Step containers
    private lateinit var step1Container: View
    private lateinit var step2Container: View
    private lateinit var step3Container: View
    private lateinit var step4Container: View
    private lateinit var step5Container: View
    private lateinit var step6Container: View
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_basic_profile)
        
        sessionManager = SessionManager(this)
        prefs = getSharedPreferences("ProfileData", MODE_PRIVATE)
        
        // Check if user is logged in
        if (!sessionManager.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        
        initializeViews()
        setupStep1()
        loadSavedData()
        updateStepDisplay()
    }
    
    private fun initializeViews() {
        // Common views
        stepText = findViewById(R.id.stepText)
        progressBar = findViewById(R.id.progressBar)
        nextButton = findViewById(R.id.nextButton)
        backButton = findViewById(R.id.backButton)
        
        // Step containers
        step1Container = findViewById(R.id.step1Container)
        step2Container = findViewById(R.id.step2Container)
        step3Container = findViewById(R.id.step3Container)
        step4Container = findViewById(R.id.step4Container)
        step5Container = findViewById(R.id.step5Container)
        step6Container = findViewById(R.id.step6Container)
        
        // Step 1 views
        nameEditText = findViewById(R.id.nameEditText)
        ageEditText = findViewById(R.id.ageEditText)
        genderAutoComplete = findViewById(R.id.genderAutoComplete)
        stateAutoComplete = findViewById(R.id.stateAutoComplete)
        
        // Step 2 views
        educationEditText = findViewById(R.id.educationEditText)
        marksEditText = findViewById(R.id.marksEditText)
        boardEditText = findViewById(R.id.boardEditText)
        
        // Step 3 views
        incomeRadioGroup = findViewById(R.id.incomeRadioGroup)
        
        // Step 4 views
        categoryChipGroup = findViewById(R.id.categoryChipGroup)
        
        // Step 5 views
        disabilityRadioGroup = findViewById(R.id.disabilityRadioGroup)
        minorityRadioGroup = findViewById(R.id.minorityRadioGroup)
        
        // Step 6 views
        reviewContainer = findViewById(R.id.reviewContainer)
        
        nextButton.setOnClickListener { handleNext() }
        backButton.setOnClickListener { handleBack() }
    }
    
    private fun setupStep1() {
        // Setup gender dropdown
        val genderOptions = resources.getStringArray(R.array.gender_options)
        val genderAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, genderOptions)
        genderAutoComplete.setAdapter(genderAdapter)
        
        // Setup state dropdown
        val stateOptions = resources.getStringArray(R.array.india_states)
        val stateAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, stateOptions)
        stateAutoComplete.setAdapter(stateAdapter)
        
        // Setup education dropdown
        val educationOptions = arrayOf("Class 10", "Class 12", "Undergraduate", "Postgraduate", "PhD", "Diploma", "Other")
        val educationAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, educationOptions)
        educationEditText.setAdapter(educationAdapter)
    }
    
    private fun handleNext() {
        when (currentStep) {
            1 -> {
                if (validateStep1()) {
                    saveStep1Data()
                    currentStep++
                    updateStepDisplay()
                }
            }
            2 -> {
                if (validateStep2()) {
                    saveStep2Data()
                    currentStep++
                    updateStepDisplay()
                }
            }
            3 -> {
                if (validateStep3()) {
                    saveStep3Data()
                    currentStep++
                    updateStepDisplay()
                }
            }
            4 -> {
                if (validateStep4()) {
                    saveStep4Data()
                    currentStep++
                    updateStepDisplay()
                }
            }
            5 -> {
                if (validateStep5()) {
                    saveStep5Data()
                    currentStep++
                    updateStepDisplay()
                }
            }
            6 -> {
                submitAllData()
            }
        }
    }
    
    private fun handleBack() {
        if (currentStep > 1) {
            currentStep--
            updateStepDisplay()
        } else {
            finish()
        }
    }
    
    private fun validateStep1(): Boolean {
        val name = nameEditText.text.toString().trim()
        val age = ageEditText.text.toString().trim()
        val gender = genderAutoComplete.text.toString().trim()
        val state = stateAutoComplete.text.toString().trim()
        
        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter your full name", Toast.LENGTH_SHORT).show()
            return false
        }
        if (age.isEmpty()) {
            Toast.makeText(this, "Please enter your age", Toast.LENGTH_SHORT).show()
            return false
        }
        if (gender.isEmpty()) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show()
            return false
        }
        if (state.isEmpty()) {
            Toast.makeText(this, "Please select state", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }
    
    private fun validateStep2(): Boolean {
        val education = educationEditText.text.toString().trim()
        val marks = marksEditText.text.toString().trim()
        val board = boardEditText.text.toString().trim()
        
        if (education.isEmpty()) {
            Toast.makeText(this, "Please select education level", Toast.LENGTH_SHORT).show()
            return false
        }
        if (marks.isEmpty()) {
            Toast.makeText(this, "Please enter marks/percentage", Toast.LENGTH_SHORT).show()
            return false
        }
        if (board.isEmpty()) {
            Toast.makeText(this, "Please enter board/university", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }
    
    private fun validateStep3(): Boolean {
        if (incomeRadioGroup.checkedRadioButtonId == -1) {
            Toast.makeText(this, "Please select income range", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }
    
    private fun validateStep4(): Boolean {
        if (categoryChipGroup.checkedChipId == -1) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }
    
    private fun validateStep5(): Boolean {
        if (disabilityRadioGroup.checkedRadioButtonId == -1) {
            Toast.makeText(this, "Please select disability status", Toast.LENGTH_SHORT).show()
            return false
        }
        if (minorityRadioGroup.checkedRadioButtonId == -1) {
            Toast.makeText(this, "Please select minority status", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }
    
    private fun saveStep1Data() {
        prefs.edit().apply {
            putString("full_name", nameEditText.text.toString().trim())
            putString("age", ageEditText.text.toString().trim())
            putString("gender", genderAutoComplete.text.toString().trim())
            putString("state", stateAutoComplete.text.toString().trim())
            apply()
        }
    }
    
    private fun saveStep2Data() {
        prefs.edit().apply {
            putString("education_level", educationEditText.text.toString().trim())
            putString("marks", marksEditText.text.toString().trim())
            putString("board", boardEditText.text.toString().trim())
            apply()
        }
    }
    
    private fun saveStep3Data() {
        val incomeRange = when (incomeRadioGroup.checkedRadioButtonId) {
            R.id.below2_5 -> "Below 2.5 LPA"
            R.id.between2_5and5 -> "2.5-5 LPA"
            R.id.between5and8 -> "5-8 LPA"
            R.id.between8and10 -> "8-10 LPA"
            R.id.above10 -> "Above 10 LPA"
            else -> ""
        }
        prefs.edit().putString("income_range", incomeRange).apply()
    }
    
    private fun saveStep4Data() {
        val category = when (categoryChipGroup.checkedChipId) {
            R.id.generalChip -> "General"
            R.id.scChip -> "SC"
            R.id.stChip -> "ST"
            R.id.obcChip -> "OBC"
            R.id.ewsChip -> "Minority"
            else -> ""
        }
        prefs.edit().putString("category", category).apply()
    }
    
    private fun saveStep5Data() {
        val disability = when (disabilityRadioGroup.checkedRadioButtonId) {
            R.id.disabilityYes -> "Yes"
            R.id.disabilityNo -> "No"
            else -> ""
        }
        val minority = when (minorityRadioGroup.checkedRadioButtonId) {
            R.id.minorityYes -> "Yes"
            R.id.minorityNo -> "No"
            else -> ""
        }
        prefs.edit().apply {
            putString("disability", disability)
            putString("minority", minority)
            apply()
        }
    }
    
    private fun loadSavedData() {
        nameEditText.setText(prefs.getString("full_name", ""))
        ageEditText.setText(prefs.getString("age", ""))
        genderAutoComplete.setText(prefs.getString("gender", ""), false)
        stateAutoComplete.setText(prefs.getString("state", ""), false)
        educationEditText.setText(prefs.getString("education_level", ""), false)
        marksEditText.setText(prefs.getString("marks", ""))
        boardEditText.setText(prefs.getString("board", ""))
        
        // Load income
        val incomeRange = prefs.getString("income_range", "")
        when (incomeRange) {
            "Below 2.5 LPA" -> incomeRadioGroup.check(R.id.below2_5)
            "2.5-5 LPA" -> incomeRadioGroup.check(R.id.between2_5and5)
            "5-8 LPA" -> incomeRadioGroup.check(R.id.between5and8)
            "8-10 LPA" -> incomeRadioGroup.check(R.id.between8and10)
            "Above 10 LPA" -> incomeRadioGroup.check(R.id.above10)
        }
        
        // Load category
        val category = prefs.getString("category", "")
        when (category) {
            "General" -> categoryChipGroup.check(R.id.generalChip)
            "SC" -> categoryChipGroup.check(R.id.scChip)
            "ST" -> categoryChipGroup.check(R.id.stChip)
            "OBC" -> categoryChipGroup.check(R.id.obcChip)
            "Minority" -> categoryChipGroup.check(R.id.ewsChip)
        }
        
        // Load disability and minority
        val disability = prefs.getString("disability", "")
        when (disability) {
            "Yes" -> disabilityRadioGroup.check(R.id.disabilityYes)
            "No" -> disabilityRadioGroup.check(R.id.disabilityNo)
        }
        
        val minority = prefs.getString("minority", "")
        when (minority) {
            "Yes" -> minorityRadioGroup.check(R.id.minorityYes)
            "No" -> minorityRadioGroup.check(R.id.minorityNo)
        }
    }
    
    private fun updateStepDisplay() {
        // Update step text and progress
        stepText.text = "Step $currentStep of $totalSteps"
        val progress = (currentStep * 100) / totalSteps
        progressBar.progress = progress
        
        // Show/hide step containers
        step1Container.visibility = if (currentStep == 1) View.VISIBLE else View.GONE
        step2Container.visibility = if (currentStep == 2) View.VISIBLE else View.GONE
        step3Container.visibility = if (currentStep == 3) View.VISIBLE else View.GONE
        step4Container.visibility = if (currentStep == 4) View.VISIBLE else View.GONE
        step5Container.visibility = if (currentStep == 5) View.VISIBLE else View.GONE
        step6Container.visibility = if (currentStep == 6) View.VISIBLE else View.GONE
        
        // Update button text
        nextButton.text = if (currentStep == totalSteps) "Submit" else "Next →"
        
        // Update button constraint based on visible step
        val params = nextButton.layoutParams as androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
        params.topToBottom = when (currentStep) {
            1 -> R.id.step1Container
            2 -> R.id.step2Container
            3 -> R.id.step3Container
            4 -> R.id.step4Container
            5 -> R.id.step5Container
            6 -> R.id.step6Container
            else -> R.id.step1Container
        }
        nextButton.layoutParams = params
        
        // Update review data if on step 6
        if (currentStep == 6) {
            updateReviewData()
        }
    }
    
    private fun updateReviewData() {
        findViewById<TextView>(R.id.reviewName).text = prefs.getString("full_name", "N/A")
        findViewById<TextView>(R.id.reviewAge).text = prefs.getString("age", "N/A")
        findViewById<TextView>(R.id.reviewGender).text = prefs.getString("gender", "N/A")
        findViewById<TextView>(R.id.reviewState).text = prefs.getString("state", "N/A")
        findViewById<TextView>(R.id.reviewEducation).text = prefs.getString("education_level", "N/A")
        findViewById<TextView>(R.id.reviewMarks).text = prefs.getString("marks", "N/A")
        findViewById<TextView>(R.id.reviewBoard).text = prefs.getString("board", "N/A")
        findViewById<TextView>(R.id.reviewIncome).text = prefs.getString("income_range", "N/A")
        findViewById<TextView>(R.id.reviewCategory).text = prefs.getString("category", "N/A")
        findViewById<TextView>(R.id.reviewDisability).text = prefs.getString("disability", "N/A")
        findViewById<TextView>(R.id.reviewMinority).text = prefs.getString("minority", "N/A")
    }
    
    private fun submitAllData() {
        nextButton.isEnabled = false
        nextButton.text = "Submitting..."
        
        val studentId = sessionManager.getStudentId()
        
        // Save basic profile
        saveBasicProfile(studentId)
    }
    
    private fun saveBasicProfile(studentId: Int) {
        val fullName = prefs.getString("full_name", "")
        val age = prefs.getString("age", "")
        val gender = prefs.getString("gender", "")
        val state = prefs.getString("state", "")
        
        // Use HttpURLConnection to send full_name and age
        saveBasicProfileWithHttpURLConnection(studentId, fullName ?: "", age ?: "", gender ?: "", state ?: "")
    }
    
    private fun saveBasicProfileWithHttpURLConnection(
        studentId: Int,
        fullName: String,
        age: String,
        gender: String,
        state: String
    ) {
        Thread {
            try {
                val url = java.net.URL("${com.simats.example.scholarshipfinder.retrofit.ApiClient.BASE_URL}savebasicprofile.php")
                val connection = url.openConnection() as java.net.HttpURLConnection
                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                
                val postData = "student_id=$studentId&full_name=${java.net.URLEncoder.encode(fullName, "UTF-8")}&age=$age&dob=$age&gender=${java.net.URLEncoder.encode(gender, "UTF-8")}&state=${java.net.URLEncoder.encode(state, "UTF-8")}&district=&address="
                
                connection.outputStream.use { os ->
                    os.write(postData.toByteArray())
                }
                
                val responseCode = connection.responseCode
                val response = if (responseCode == 200) {
                    connection.inputStream.bufferedReader().use { it.readText() }
                } else {
                    connection.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
                }
                
                runOnUiThread {
                    nextButton.isEnabled = true
                    nextButton.text = "Submit"
                    
                    try {
                        val json = JSONObject(response)
                        if (json.optString("status") == "success") {
                            saveAcademicDetails(studentId)
                        } else {
                            Toast.makeText(this, json.optString("message", "Error saving data"), Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Log.e("BasicProfile", "Error parsing response", e)
                        Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    nextButton.isEnabled = true
                    nextButton.text = "Submit"
                    Log.e("BasicProfile", "API call failed", e)
                    Toast.makeText(this, "Connection error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }
    
    
    private fun saveAcademicDetails(studentId: Int) {
        val educationLevel = prefs.getString("education_level", "")
        val board = prefs.getString("board", "")
        val marks = prefs.getString("marks", "")
        
        val call = ApiClient.apiService.saveAcademicDetails(
            studentId, educationLevel ?: "", board ?: "", "N/A", "2024", marks ?: ""
        )
        
        call.enqueue(object : Callback<com.simats.example.scholarshipfinder.model.GenericResponse> {
            override fun onResponse(
                call: Call<com.simats.example.scholarshipfinder.model.GenericResponse>,
                response: Response<com.simats.example.scholarshipfinder.model.GenericResponse>
            ) {
                if (response.isSuccessful && response.body()?.status == "success") {
                    saveIncomeDetails(studentId)
                } else {
                    nextButton.isEnabled = true
                    nextButton.text = "Submit"
                    Toast.makeText(this@BasicProfileActivity, "Error saving academic details", Toast.LENGTH_SHORT).show()
                }
            }
            
            override fun onFailure(
                call: Call<com.simats.example.scholarshipfinder.model.GenericResponse>,
                t: Throwable
            ) {
                nextButton.isEnabled = true
                nextButton.text = "Submit"
                Toast.makeText(this@BasicProfileActivity, "Connection error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
    
    private fun saveIncomeDetails(studentId: Int) {
        val incomeRange = prefs.getString("income_range", "")
        
        val call = ApiClient.apiService.saveIncomeDetails(studentId, incomeRange ?: "")
        
        call.enqueue(object : Callback<com.simats.example.scholarshipfinder.model.GenericResponse> {
            override fun onResponse(
                call: Call<com.simats.example.scholarshipfinder.model.GenericResponse>,
                response: Response<com.simats.example.scholarshipfinder.model.GenericResponse>
            ) {
                if (response.isSuccessful && response.body()?.status == "success") {
                    saveCategoryDetails(studentId)
                } else {
                    nextButton.isEnabled = true
                    nextButton.text = "Submit"
                    Toast.makeText(this@BasicProfileActivity, "Error saving income details", Toast.LENGTH_SHORT).show()
                }
            }
            
            override fun onFailure(
                call: Call<com.simats.example.scholarshipfinder.model.GenericResponse>,
                t: Throwable
            ) {
                nextButton.isEnabled = true
                nextButton.text = "Submit"
                Toast.makeText(this@BasicProfileActivity, "Connection error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
    
    private fun saveCategoryDetails(studentId: Int) {
        val category = prefs.getString("category", "")
        
        val call = ApiClient.apiService.saveCategoryDetails(studentId, category ?: "")
        
        call.enqueue(object : Callback<com.simats.example.scholarshipfinder.model.GenericResponse> {
            override fun onResponse(
                call: Call<com.simats.example.scholarshipfinder.model.GenericResponse>,
                response: Response<com.simats.example.scholarshipfinder.model.GenericResponse>
            ) {
                nextButton.isEnabled = true
                nextButton.text = "Submit"
                
                if (response.isSuccessful && response.body()?.status == "success") {
                    sessionManager.setProfileCompleted(true)
                    Toast.makeText(this@BasicProfileActivity, "Profile completed successfully!", Toast.LENGTH_SHORT).show()
                    
                    // Clear saved data
                    prefs.edit().clear().apply()
                    
                    // Navigate to home
                    val intent = Intent(this@BasicProfileActivity, HomeActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@BasicProfileActivity, "Error saving category details", Toast.LENGTH_SHORT).show()
                }
            }
            
            override fun onFailure(
                call: Call<com.simats.example.scholarshipfinder.model.GenericResponse>,
                t: Throwable
            ) {
                nextButton.isEnabled = true
                nextButton.text = "Submit"
                Toast.makeText(this@BasicProfileActivity, "Connection error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}

