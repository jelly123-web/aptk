package com.example.apotek

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class MedicineAdapter(
    private var medicines: List<Medicine>,
    private val userRole: String,
    private val onEditClicked: (Medicine) -> Unit,
    private val onDeleteClicked: (Medicine) -> Unit,
    private val onOrderClicked: (Medicine) -> Unit
) : RecyclerView.Adapter<MedicineAdapter.MedicineViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedicineViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_medicine, parent, false)
        return MedicineViewHolder(view)
    }

    override fun getItemCount(): Int = medicines.size

    override fun onBindViewHolder(holder: MedicineViewHolder, position: Int) {
        holder.bind(medicines[position])
    }

    fun updateData(newMedicines: List<Medicine>) {
        medicines = newMedicines
        notifyDataSetChanged()
    }

    inner class MedicineViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameTextView: TextView = itemView.findViewById(R.id.nameTextView)
        private val categoryTextView: TextView = itemView.findViewById(R.id.categoryTextView)
        private val stockTextView: TextView = itemView.findViewById(R.id.stockTextView)
        private val priceTextView: TextView = itemView.findViewById(R.id.priceTextView)
        private val descriptionTextView: TextView = itemView.findViewById(R.id.descriptionTextView)
        private val editButton: ImageButton = itemView.findViewById(R.id.editButton)
        private val deleteButton: ImageButton = itemView.findViewById(R.id.deleteButton)
        private val orderButton: android.widget.Button = itemView.findViewById(R.id.orderButton)

        fun bind(medicine: Medicine) {
            nameTextView.text = medicine.name
            categoryTextView.text = medicine.category
            stockTextView.text = "Stok: ${medicine.stock}"
            priceTextView.text = NumberFormat.getCurrencyInstance(Locale("in", "ID")).format(medicine.price)
            descriptionTextView.text = medicine.description

            // Atur visibilitas tombol berdasarkan role
            when (userRole) {
                SessionManager.ROLE_ADMIN -> {
                    editButton.visibility = View.VISIBLE
                    deleteButton.visibility = View.VISIBLE
                    orderButton.visibility = View.GONE
                    editButton.setOnClickListener { onEditClicked(medicine) }
                    deleteButton.setOnClickListener { onDeleteClicked(medicine) }
                }
                SessionManager.ROLE_PETUGAS -> {
                    editButton.visibility = View.VISIBLE
                    deleteButton.visibility = View.GONE
                    orderButton.visibility = View.GONE
                    editButton.setOnClickListener { onEditClicked(medicine) }
                }
                else -> { // Pelanggan
                    editButton.visibility = View.GONE
                    deleteButton.visibility = View.GONE
                    orderButton.visibility = View.VISIBLE
                    orderButton.setOnClickListener { onOrderClicked(medicine) }
                    // Disable order button if no stock
                    orderButton.isEnabled = medicine.stock > 0
                }
            }
        }
    }
}
