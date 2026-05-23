package com.namma.platform

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class TrainAdapter(
    private val trains: List<TrainInfo>,
    private val onSpeakClick: (TrainInfo) -> Unit
) : RecyclerView.Adapter<TrainAdapter.TrainViewHolder>() {

    inner class TrainViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val trainCard: CardView = itemView.findViewById(R.id.trainCard)
        val trainName: TextView = itemView.findViewById(R.id.trainName)
        val platformBadge: TextView = itemView.findViewById(R.id.platformBadge)
        val timeText: TextView = itemView.findViewById(R.id.timeText)
        val speakButton: Button = itemView.findViewById(R.id.speakButton)
        val coachRecycler: RecyclerView = itemView.findViewById(R.id.coachRecycler)

        fun bind(train: TrainInfo) {
            trainName.text = train.name
            platformBadge.text = "Platform ${train.platform}"
            timeText.text = "Arrival: ${train.time}"
            
            // Set platform badge color based on platform number
            val platformColor = when {
                train.platform.toIntOrNull()?.let { it % 2 == 0 } == true -> "#3498DB"
                else -> "#E74C3C"
            }
            platformBadge.setBackgroundColor(Color.parseColor(platformColor))
            
            // Setup coach layout
            val coachLayoutManager = LinearLayoutManager(
                itemView.context,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            coachRecycler.layoutManager = coachLayoutManager
            coachRecycler.adapter = CoachLayoutAdapter(train.coaches)
            
            // Speak button
            speakButton.setOnClickListener {
                onSpeakClick(train)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrainViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_train, parent, false)
        return TrainViewHolder(view)
    }

    override fun onBindViewHolder(holder: TrainViewHolder, position: Int) {
        holder.bind(trains[position])
    }

    override fun getItemCount() = trains.size
}
