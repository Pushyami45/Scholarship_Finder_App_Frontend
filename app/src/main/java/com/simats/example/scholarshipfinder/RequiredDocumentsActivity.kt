package com.simats.example.scholarshipfinder

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.simats.example.scholarshipfinder.databinding.ActivityRequiredDocumentsBinding

class RequiredDocumentsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRequiredDocumentsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRequiredDocumentsBinding.inflate(layoutInflater)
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
        val documents = intent.getStringExtra("documents_required") ?: "Please check the official website for required documents."

        binding.scholarshipName.text = name
        binding.scholarshipProvider.text = provider
        binding.documentsText.text = documents
    }
}
