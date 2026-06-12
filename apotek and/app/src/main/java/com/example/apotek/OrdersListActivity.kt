package com.example.apotek

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class OrdersListActivity : AppCompatActivity() {
    private lateinit var orderRepository: OrderRepository
    private lateinit var medicineRepository: MedicineRepository
    private lateinit var orderAdapter: OrderAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var backButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_orders_list)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.ordersRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        orderRepository = OrderRepository(this)
        medicineRepository = MedicineRepository(this)

        bindViews()
        setupRecyclerView()
        setupActions()
        loadOrders()
    }

    private fun bindViews() {
        recyclerView = findViewById(R.id.ordersRecyclerView)
        backButton = findViewById(R.id.backButton)
    }

    private fun setupRecyclerView() {
        orderAdapter = OrderAdapter(
            orders = emptyList(),
            onConfirmClicked = { order -> showConfirmDialog(order) }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = orderAdapter
    }

    private fun setupActions() {
        backButton.setOnClickListener { finish() }
    }

    private fun loadOrders() {
        val orders = orderRepository.getOrders()
        orderAdapter.updateData(orders)
    }

    private fun showConfirmDialog(order: Order) {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Pesanan")
            .setMessage("Yakin ingin mengkonfirmasi pesanan ${order.medicineName} (${order.quantity} pcs) dari ${order.customerName}?")
            .setPositiveButton("Konfirmasi") { _, _ ->
                // Konfirmasi pesanan dan kurangi stok
                val medicine = medicineRepository.getMedicineById(order.medicineId)
                if (medicine != null && medicine.stock >= order.quantity) {
                    medicineRepository.updateMedicine(
                        id = medicine.id,
                        name = medicine.name,
                        category = medicine.category,
                        stock = medicine.stock - order.quantity,
                        price = medicine.price,
                        description = medicine.description
                    )
                    orderRepository.confirmOrder(order.id)
                    Toast.makeText(this, "Pesanan berhasil dikonfirmasi!", Toast.LENGTH_SHORT).show()
                    loadOrders()
                } else {
                    Toast.makeText(this, "Stok tidak mencukupi!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
