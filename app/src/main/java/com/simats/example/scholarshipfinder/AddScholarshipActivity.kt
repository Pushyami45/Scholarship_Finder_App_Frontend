package com.simats.example.scholarshipfinder

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.simats.example.scholarshipfinder.databinding.ActivityAddScholarshipBinding

class AddScholarshipActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddScholarshipBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddScholarshipBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}
