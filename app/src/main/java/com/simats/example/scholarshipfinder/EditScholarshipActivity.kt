package com.simats.example.scholarshipfinder

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.simats.example.scholarshipfinder.databinding.ActivityEditScholarshipBinding
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditScholarshipActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditScholarshipBinding
    private var scholarshipId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditScholarshipBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get data from intent
        scholarshipId = intent.getStringExtra("SCHOLARSHIP_ID") ?: ""
        val name = intent.getStringExtra("SCHOLARSHIP_NAME")
        val provider = intent.getStringExtra("SCHOLARSHIP_PROVIDER")
        val amount = intent.getStringExtra("SCHOLARSHIP_AMOUNT")
        val deadline = intent.getStringExtra("SCHOLARSHIP_DEADLINE")
        val description = intent.getStringExtra("SCHOLARSHIP_DESCRIPTION")

        // Populate fields
        binding.nameEditText.setText(name)
        binding.providerEditText.setText(provider)
        binding.amountEditText.setText(amount)
        binding.deadlineEditText.setText(deadline)
        binding.descriptionEditText.setText(description)

        binding.updateButton.setOnClickListener {
            updateScholarship()
        }
    }

    private fun updateScholarship() {
        val name = binding.nameEditText.text.toString()
        val provider = binding.providerEditText.text.toString()
        val amount = binding.amountEditText.text.toString()
        val deadline = binding.deadlineEditText.text.toString()
        val description = binding.descriptionEditText.text.toString()

        // You need to add 'updateScholarship' to ApiService
        // For now, let's assume it exists or use generic post
        Toast.makeText(this, "Update functionality to be connected to backend", Toast.LENGTH_SHORT).show()
        
        // finish() // Uncomment to close after update
    }
}
