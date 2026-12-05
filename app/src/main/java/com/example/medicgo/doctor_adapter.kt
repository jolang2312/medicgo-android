package com.example.medicgo

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.medicgo.databinding.ActivityDoctorAdapterBinding

class DoctorAdapter(
    private val doctors: List<Doctor>,
    private val onBookClick: (Doctor) -> Unit,
    private val onSaveClick: (Doctor) -> Unit
) : RecyclerView.Adapter<DoctorAdapter.DoctorViewHolder>() {

    class DoctorViewHolder(val binding: ActivityDoctorAdapterBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DoctorViewHolder {
        val binding = ActivityDoctorAdapterBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DoctorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DoctorViewHolder, position: Int) {
        val doctor = doctors[position]
        holder.binding.apply {
            tvDoctorName.text = doctor.name
            tvSpecialty.text = doctor.specialty
            tvExperience.text = doctor.experience
            tvLocation.text = doctor.location

            btnBookNow.setOnClickListener { onBookClick(doctor) }
            btnBookmark.setOnClickListener { onSaveClick(doctor) }
        }
    }

    override fun getItemCount(): Int = doctors.size
}