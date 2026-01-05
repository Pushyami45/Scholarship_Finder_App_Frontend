package com.simats.example.scholarshipfinder

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.simats.example.scholarshipfinder.databinding.ActivityAdminSearchBinding

class AdminSearchActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminSearchBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminSearchBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}