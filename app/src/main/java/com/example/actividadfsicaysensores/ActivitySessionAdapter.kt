package com.example.actividadfsicaysensores

import android.icu.text.SimpleDateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.actividadfsicaysensores.model.ActivitySession
import java.util.Locale

class ActivitySessionAdapter (private val activities: MutableList<ActivitySession> = mutableListOf()) : RecyclerView.Adapter<ActivitySessionAdapter.VH>() {

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val etActivityName: TextView = itemView.findViewById(R.id.tvActivityName)
        val etActivityDuration: TextView = itemView.findViewById(R.id.tvActivityDuration)
        val tvActivityDate: TextView = itemView.findViewById(R.id.tvActivityDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.activity_session, parent, false)

        return VH(view)
    }

    override fun onBindViewHolder(holder:VH, position: Int) {
        val activity = activities[position]

        holder.etActivityName.text = activity.name
        holder.etActivityDuration.text = "${activity.duration} minutos"
        holder.tvActivityDate.text = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(activity.dateTime)
    }

    override fun getItemCount(): Int = activities.size

    fun addActivity(activity: ActivitySession) {
        activities.add(activity)
        notifyDataSetChanged()
    }
}