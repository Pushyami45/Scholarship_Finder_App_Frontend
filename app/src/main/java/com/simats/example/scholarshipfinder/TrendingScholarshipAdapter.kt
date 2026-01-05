package com.simats.example.scholarshipfinder

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class TrendingScholarshipAdapter(private val scholarships: List<TrendingScholarship>) : RecyclerView.Adapter<TrendingScholarshipAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val rank: TextView = view.findViewById(R.id.scholarshipRank)
        val name: TextView = view.findViewById(R.id.scholarshipName)
        val ministry: TextView = view.findViewById(R.id.scholarshipMinistry)
        val description: TextView = view.findViewById(R.id.scholarshipDescription)
        val amount: TextView = view.findViewById(R.id.scholarshipAmount)
        val deadline: TextView = view.findViewById(R.id.scholarshipDeadline)
        val chipGroup: ChipGroup = view.findViewById(R.id.chipGroup)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.trending_scholarship_list_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val scholarship = scholarships[position]
        holder.rank.text = "#${scholarship.rank}"
        holder.name.text = scholarship.name
        holder.ministry.text = scholarship.ministry
        holder.description.text = scholarship.description
        holder.amount.text = scholarship.amount
        holder.deadline.text = "Deadline: ${scholarship.deadline}"

        holder.chipGroup.removeAllViews()

        if (scholarship.isTrending) {
            val chip = Chip(holder.itemView.context)
            chip.text = "Trending"
            chip.setChipIconResource(R.drawable.ic_trending_orange)
            chip.setChipBackgroundColorResource(R.color.trending_chip_background)
            holder.chipGroup.addView(chip)
        }

        if (scholarship.isPopular) {
            val chip = Chip(holder.itemView.context)
            chip.text = "Popular"
            chip.setChipIconResource(R.drawable.ic_popular)
            chip.setChipBackgroundColorResource(R.color.popular_chip_background)
            holder.chipGroup.addView(chip)
        }

        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = android.content.Intent(context, ScholarshipDetailsActivity::class.java).apply {
                putExtra("title", scholarship.name)
                putExtra("amount", scholarship.amount)
                putExtra("provider", scholarship.ministry)
                putExtra("deadline", scholarship.deadline)
                putExtra("description", scholarship.description)
                // putExtra("id", scholarship.id) // Assuming id exists if needed
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount() = scholarships.size
}
