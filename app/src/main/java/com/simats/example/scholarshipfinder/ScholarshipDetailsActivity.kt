package com.simats.example.scholarshipfinder

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.simats.example.scholarshipfinder.databinding.ActivityScholarshipDetailsBinding
import com.simats.example.scholarshipfinder.model.GenericResponse
import com.simats.example.scholarshipfinder.model.ScholarshipItem
import com.simats.example.scholarshipfinder.model.ScholarshipResponse
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import com.simats.example.scholarshipfinder.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ScholarshipDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityScholarshipDetailsBinding
    private lateinit var sessionManager: SessionManager
    private var scholarshipId: Int = -1
    private var applyUrl: String? = null
    private var currentScholarship: ScholarshipItem? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScholarshipDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        // Get scholarship ID from intent
        scholarshipId = intent.getIntExtra("id", -1)

        setupToolbar()
        setupClickListeners()

        // First populate from intent extras (fast display)
        populateFromIntent()

        // Then fetch full details from API if we have an ID
        if (scholarshipId != -1) {
            fetchScholarshipDetails()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun populateFromIntent() {
        binding.scholarshipName.text = intent.getStringExtra("title") ?: "Unknown"
        binding.scholarshipAmount.text = intent.getStringExtra("amount") ?: "N/A"
        binding.scholarshipDeadline.text = intent.getStringExtra("deadline") ?: "N/A"
        binding.scholarshipDescription.text = intent.getStringExtra("description") ?: ""
        binding.scholarshipProvider.text = "Provider: ${intent.getStringExtra("provider") ?: "Unknown"}"
        applyUrl = intent.getStringExtra("apply_url")
    }

    private fun fetchScholarshipDetails() {
        val call = ApiClient.apiService.getScholarshipDetails(scholarshipId)

        call.enqueue(object : Callback<ScholarshipResponse> {
            override fun onResponse(
                call: Call<ScholarshipResponse>,
                response: Response<ScholarshipResponse>
            ) {
                if (response.isSuccessful && response.body()?.status == "success") {
                    val scholarships = response.body()?.data
                    if (!scholarships.isNullOrEmpty()) {
                        val scholarship = scholarships[0]
                        currentScholarship = scholarship
                        updateUI(scholarship)
                    }
                }
            }

            override fun onFailure(call: Call<ScholarshipResponse>, t: Throwable) {
                // Keep the data from intent, just log the error
                Toast.makeText(this@ScholarshipDetailsActivity, "Could not load additional details", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateUI(scholarship: ScholarshipItem) {
        binding.scholarshipName.text = scholarship.name
        binding.scholarshipAmount.text = scholarship.amount ?: "Amount varies"
        binding.scholarshipDeadline.text = scholarship.deadline ?: "N/A"
        binding.scholarshipDescription.text = scholarship.description ?: "No description available"
        binding.scholarshipProvider.text = "Provider: ${scholarship.provider ?: "Unknown"}"

        binding.eligibilityCriteria.text = scholarship.eligibilityCriteria ?: "Please check official website for eligibility criteria."
        binding.documentsRequired.text = scholarship.documentsRequired ?: "Please check official website for required documents."

        applyUrl = scholarship.applyUrl
    }

    private fun setupClickListeners() {
        binding.checkEligibilityCard.setOnClickListener {
            val intent = Intent(this, EligibilityCheckerActivity::class.java).apply {
                putExtra("scholarship_name", currentScholarship?.name ?: binding.scholarshipName.text.toString())
                putExtra("scholarship_provider", currentScholarship?.provider ?: "Unknown")
                putExtra("eligibility_criteria", currentScholarship?.eligibilityCriteria ?: "Please check official website for eligibility criteria.")
            }
            startActivity(intent)
        }

        binding.documentsCard.setOnClickListener {
            val intent = Intent(this, RequiredDocumentsActivity::class.java).apply {
                putExtra("scholarship_name", currentScholarship?.name ?: binding.scholarshipName.text.toString())
                putExtra("scholarship_provider", currentScholarship?.provider ?: "Unknown")
                putExtra("documents_required", currentScholarship?.documentsRequired ?: "Please check official website for required documents.")
            }
            startActivity(intent)
        }

        binding.howToApplyCard.setOnClickListener {
            val intent = Intent(this, HowToApplyActivity::class.java).apply {
                putExtra("scholarship_name", currentScholarship?.name ?: binding.scholarshipName.text.toString())
                putExtra("scholarship_provider", currentScholarship?.provider ?: "Unknown")
                putExtra("application_process", currentScholarship?.applicationProcess ?: "Please visit the official website to learn how to apply.")
            }
            startActivity(intent)
        }

        binding.shareCard.setOnClickListener {
            val shareText = "Check out this scholarship: ${binding.scholarshipName.text}\nAmount: ${binding.scholarshipAmount.text}\nDeadline: ${binding.scholarshipDeadline.text}"
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            startActivity(Intent.createChooser(shareIntent, "Share Scholarship"))
        }

        binding.applyNowButton.setOnClickListener {
            if (!applyUrl.isNullOrEmpty()) {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(applyUrl))
                startActivity(intent)
            } else {
                // Apply via backend
                applyForScholarship()
            }
        }
    }

    private fun applyForScholarship() {
        val studentId = sessionManager.getStudentId()
        if (studentId == -1) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            return
        }

        if (scholarshipId == -1) {
            Toast.makeText(this, "Invalid scholarship", Toast.LENGTH_SHORT).show()
            return
        }

        val call = ApiClient.apiService.applyForScholarship(studentId, scholarshipId)

        call.enqueue(object : Callback<GenericResponse> {
            override fun onResponse(call: Call<GenericResponse>, response: Response<GenericResponse>) {
                if (response.isSuccessful && response.body()?.status == "success") {
                    Toast.makeText(this@ScholarshipDetailsActivity, "Application submitted successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@ScholarshipDetailsActivity, response.body()?.message ?: "Application failed", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                Toast.makeText(this@ScholarshipDetailsActivity, "Connection error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
