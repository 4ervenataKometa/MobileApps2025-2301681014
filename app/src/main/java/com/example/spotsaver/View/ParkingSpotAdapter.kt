package com.example.spotsaver.View

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.spotsaver.Model.ParkingSpot

class ParkingSpotAdapter(
    private val onDeleteClick: (ParkingSpot) -> Unit,
    private val onSpotClick: (ParkingSpot) -> Unit
) : RecyclerView.Adapter<ParkingSpotAdapter.SpotViewHolder>() {

    private var spots = emptyList<ParkingSpot>()

    class SpotViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(android.R.id.text1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SpotViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false)
        return SpotViewHolder(view)
    }

    override fun onBindViewHolder(holder: SpotViewHolder, position: Int) {
        val currentSpot = spots[position]
        holder.tvTitle.text = "${currentSpot.title} (${currentSpot.latitude}, ${currentSpot.longitude})"

        // Клик за преглед на картата
        holder.itemView.setOnClickListener {
            onSpotClick(currentSpot)
        }

        // Дълго задържане за изтриване
        holder.itemView.setOnLongClickListener {
            onDeleteClick(currentSpot)
            true
        }
    }

    override fun getItemCount(): Int = spots.size

    fun setSpots(newSpots: List<ParkingSpot>) {
        this.spots = newSpots
        notifyDataSetChanged()
    }
}
