package com.namma.platform

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class CoachLayoutAdapter(private val coaches: List<String>) : 
    RecyclerView.Adapter<CoachLayoutAdapter.CoachViewHolder>() {

    inner class CoachViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val coachCard: CardView = itemView.findViewById(R.id.coachCard)
        val coachName: TextView = itemView.findViewById(R.id.coachName)
        val coachIcon: ImageView = itemView.findViewById(R.id.coachIcon)

        fun bind(coachType: String) {
            when (coachType) {
                "Engine" -> {
                    coachName.text = "Engine"
                    coachCard.setCardBackgroundColor(Color.parseColor("#2C3E50"))
                    coachIcon.setImageResource(android.R.drawable.ic_media_play)
                }
                "General" -> {
                    coachName.text = "General"
                    coachCard.setCardBackgroundColor(Color.parseColor("#F39C12"))
                    coachIcon.setImageResource(android.R.drawable.ic_dialog_info)
                }
                "Ladies" -> {
                    coachName.text = "Ladies"
                    coachCard.setCardBackgroundColor(Color.parseColor("#E74C3C"))
                    coachIcon.setImageResource(android.R.drawable.ic_menu_info_details)
                }
                in listOf("S1", "S2", "S3", "S4") -> {
                    coachName.text = coachType
                    coachCard.setCardBackgroundColor(Color.parseColor("#16A085"))
                    coachIcon.setImageResource(android.R.drawable.ic_dialog_dialer)
                }
                "B1", "B2" -> {
                    coachName.text = coachType
                    coachCard.setCardBackgroundColor(Color.parseColor("#8E44AD"))
                    coachIcon.setImageResource(android.R.drawable.ic_dialog_email)
                }
                "Pantry" -> {
                    coachName.text = "Pantry"
                    coachCard.setCardBackgroundColor(Color.parseColor("#D35400"))
                    coachIcon.setImageResource(android.R.drawable.ic_menu_set_as)
                }
                else -> {
                    coachName.text = coachType
                    coachCard.setCardBackgroundColor(Color.parseColor("#95A5A6"))
                    coachIcon.setImageResource(android.R.drawable.ic_dialog_map)
                }
            }
            
            coachName.setTextColor(Color.WHITE)
            coachName.textSize = 12f
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CoachViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_coach, parent, false)
        return CoachViewHolder(view)
    }

    override fun onBindViewHolder(holder: CoachViewHolder, position: Int) {
        holder.bind(coaches[position])
    }

    override fun getItemCount() = coaches.size
}
