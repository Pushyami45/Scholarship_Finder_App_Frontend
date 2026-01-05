package com.simats.example.scholarshipfinder

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.simats.example.scholarshipfinder.databinding.ActivityEligibilityCheckerBinding

class EligibilityCheckerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEligibilityCheckerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEligibilityCheckerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        displayScholarshipData()
        setupBottomNavigation()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun displayScholarshipData() {
        val name = intent.getStringExtra("scholarship_name") ?: "Scholarship"
        val provider = intent.getStringExtra("scholarship_provider") ?: "Provider"
        val eligibilityCriteria = intent.getStringExtra("eligibility_criteria") ?: "Please check the official website for eligibility criteria."

        binding.scholarshipName.text = name
        binding.scholarshipProvider.text = provider
        binding.eligibilityCriteria.text = eligibilityCriteria
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    true
                }
                R.id.navigation_search -> {
                    startActivity(Intent(this, SearchActivity::class.java))
                    true
                }
                R.id.navigation_saved -> {
                    startActivity(Intent(this, SavedScholarshipsActivity::class.java))
                    true
                }
                R.id.navigation_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }
}
