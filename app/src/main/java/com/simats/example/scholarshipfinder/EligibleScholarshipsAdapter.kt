package com.simats.example.scholarshipfinder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.simats.example.scholarshipfinder.databinding.ItemEligibleScholarshipBinding
import com.simats.example.scholarshipfinder.model.Scholarship

class EligibleScholarshipsAdapter(private val scholarships: List<Scholarship>) :
    RecyclerView.Adapter<EligibleScholarshipsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEligibleScholarshipBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val scholarship = scholarships[position]
        holder.bind(scholarship)
    }

    override fun getItemCount() = scholarships.size

    inner class ViewHolder(private val binding: ItemEligibleScholarshipBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(scholarship: Scholarship) {
            binding.scholarshipName.text = scholarship.name
            binding.scholarshipProvider.text = scholarship.organization
            binding.scholarshipDescription.text = scholarship.description
            binding.scholarshipAmount.text = scholarship.amount
            binding.scholarshipDeadline.text = scholarship.deadline
        }
    }
}
