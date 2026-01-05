package com.simats.example.scholarshipfinder

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class NotEligibleScholarshipsAdapter(private val scholarships: List<NotEligibleScholarship>) : RecyclerView.Adapter<NotEligibleScholarshipsAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.scholarshipName)
        val provider: TextView = view.findViewById(R.id.scholarshipProvider)
        val amount: TextView = view.findViewById(R.id.scholarshipAmount)
        val reason: TextView = view.findViewById(R.id.eligibilityReason)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.not_eligible_scholarship_list_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val scholarship = scholarships[position]
        holder.name.text = scholarship.name
        holder.provider.text = scholarship.provider
        holder.amount.text = scholarship.amount
        
        val reasonList = scholarship.reasons?.joinToString("\n• ")
        val displayReason = if (!reasonList.isNullOrEmpty()) "• $reasonList" else "Criteria mismatch"
        holder.reason.text = displayReason
    }

    override fun getItemCount() = scholarships.size
}
