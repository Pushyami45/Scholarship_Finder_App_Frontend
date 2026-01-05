package com.simats.example.scholarshipfinder

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.simats.example.scholarshipfinder.databinding.ActivityHowToApplyBinding

class HowToApplyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHowToApplyBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHowToApplyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        displayScholarshipData()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun displayScholarshipData() {
        val name = intent.getStringExtra("scholarship_name") ?: "Scholarship"
        val provider = intent.getStringExtra("scholarship_provider") ?: "Provider"
        val applicationProcess = intent.getStringExtra("application_process") ?: "Please visit the official website to learn how to apply."

        binding.scholarshipName.text = name
        binding.scholarshipProvider.text = provider
        binding.applicationProcess.text = applicationProcess
    }
}
