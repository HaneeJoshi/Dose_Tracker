package com.hanee.medicinereminder.ui.main

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hanee.medicinereminder.R
import com.hanee.medicinereminder.data.model.Medicine
import com.hanee.medicinereminder.databinding.ItemMedicineBinding

class MedicineAdapter(
    private val medicineList: MutableList<Medicine>,
    private val onDeleteClick: (Medicine, Int) -> Unit
) : RecyclerView.Adapter<MedicineAdapter.MedicineViewHolder>() {

    inner class MedicineViewHolder(
        val binding: ItemMedicineBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MedicineViewHolder {
        val binding = ItemMedicineBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MedicineViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: MedicineViewHolder,
        position: Int
    ) {
        val medicine = medicineList[position]

        // ================= TEXT =================
        holder.binding.tvName.text = medicine.name
        holder.binding.tvTime.text = medicine.times.joinToString(", ")
        holder.binding.tvDose.text = "${medicine.dose} times/day"
        holder.binding.tvTotal.text = "Total: ${medicine.total} tablets"
        holder.binding.tvDays.text = "Days: ${medicine.days.joinToString(", ")}"

        // ================= ICON =================
        when (medicine.type.lowercase()) {
            "tablet" ->
                holder.binding.imgMedicine.setImageResource(R.drawable.ic_pill)

            "capsule" ->
                holder.binding.imgMedicine.setImageResource(R.drawable.ic_capsule)


            "injection" ->
                holder.binding.imgMedicine.setImageResource(R.drawable.ic_injection)

            else ->
                holder.binding.imgMedicine.setImageResource(R.drawable.ic_other)
        }

        // ================= DELETE =================
        holder.binding.btnDelete.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                onDeleteClick(medicine, pos)
            }
        }
    }

    override fun getItemCount(): Int = medicineList.size
}
