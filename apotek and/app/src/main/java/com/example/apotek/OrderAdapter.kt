package com.example.apotek

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class OrderAdapter(
    private var orders: List<Order>,
    private val onConfirmClicked: (Order) -> Unit
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun getItemCount(): Int = orders.size

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(orders[position])
    }

    fun updateData(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }

    inner class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val medicineNameTextView: TextView = itemView.findViewById(R.id.orderMedicineName)
        private val statusTextView: TextView = itemView.findViewById(R.id.orderStatus)
        private val customerNameTextView: TextView = itemView.findViewById(R.id.orderCustomerName)
        private val quantityTextView: TextView = itemView.findViewById(R.id.orderQuantity)
        private val totalPriceTextView: TextView = itemView.findViewById(R.id.orderTotalPrice)
        private val dateTextView: TextView = itemView.findViewById(R.id.orderDate)
        private val confirmButton: Button = itemView.findViewById(R.id.confirmOrderButton)

        fun bind(order: Order) {
            medicineNameTextView.text = order.medicineName
            customerNameTextView.text = "Pelanggan: ${order.customerName}"
            quantityTextView.text = "Jumlah: ${order.quantity}"
            totalPriceTextView.text = NumberFormat.getCurrencyInstance(Locale("in", "ID")).format(order.totalPrice)
            dateTextView.text = order.orderDate

            when (order.status) {
                "pending" -> {
                    statusTextView.text = "Menunggu Konfirmasi"
                    statusTextView.setTextColor(android.graphics.Color.parseColor("#FF9800"))
                    confirmButton.visibility = View.VISIBLE
                    confirmButton.setOnClickListener { onConfirmClicked(order) }
                }
                "confirmed" -> {
                    statusTextView.text = "Dikonfirmasi"
                    statusTextView.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
                    confirmButton.visibility = View.GONE
                }
            }
        }
    }
}
