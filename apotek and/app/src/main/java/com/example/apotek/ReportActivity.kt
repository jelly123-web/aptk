package com.example.apotek

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class ReportActivity : AppCompatActivity() {
    private lateinit var medicineRepository: MedicineRepository
    private lateinit var orderRepository: OrderRepository
    private lateinit var reportTotalMedicine: TextView
    private lateinit var reportTotalStock: TextView
    private lateinit var reportLowStock: TextView
    private lateinit var reportTotalOrders: TextView
    private lateinit var reportLowStockRecyclerView: RecyclerView
    private lateinit var reportBackButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_report)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.reportRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        medicineRepository = MedicineRepository(this)
        orderRepository = OrderRepository(this)

        bindViews()
        setupRecyclerView()
        setupActions()
        loadReport()
    }

    private fun bindViews() {
        reportTotalMedicine = findViewById(R.id.reportTotalMedicine)
        reportTotalStock = findViewById(R.id.reportTotalStock)
        reportLowStock = findViewById(R.id.reportLowStock)
        reportTotalOrders = findViewById(R.id.reportTotalOrders)
        reportLowStockRecyclerView = findViewById(R.id.reportLowStockRecyclerView)
        reportBackButton = findViewById(R.id.reportBackButton)
    }

    private fun setupRecyclerView() {
        reportLowStockRecyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun setupActions() {
        reportBackButton.setOnClickListener { finish() }
    }

    private fun loadReport() {
        val medicines = medicineRepository.getMedicines()
        val lowStockMedicines = medicines.filter { it.stock <= 10 }
        val orders = orderRepository.getOrders()

        reportTotalMedicine.text = medicines.size.toString()
        reportTotalStock.text = medicineRepository.getTotalStock().toString()
        reportLowStock.text = lowStockMedicines.size.toString()
        reportTotalOrders.text = orders.size.toString()

        // We can reuse MedicineAdapter with dummy callbacks since edit/delete won't be used here
        reportLowStockRecyclerView.adapter = MedicineAdapter(
            medicines = lowStockMedicines,
            userRole = SessionManager.ROLE_PETUGAS, // Just to hide edit/delete
            onEditClicked = {},
            onDeleteClicked = {},
            onOrderClicked = {}
        )
    }
}
