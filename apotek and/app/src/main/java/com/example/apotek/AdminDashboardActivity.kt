package com.example.apotek

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AdminDashboardActivity : AppCompatActivity() {
    private lateinit var sessionManager: SessionManager
    private lateinit var medicineRepository: MedicineRepository
    private lateinit var orderRepository: OrderRepository
    private lateinit var medicineAdapter: MedicineAdapter

    private lateinit var welcomeTextView: TextView
    private lateinit var dashboardTitleTextView: TextView
    private lateinit var totalMedicineTextView: TextView
    private lateinit var totalStockTextView: TextView
    private lateinit var lowStockTextView: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var addButton: Button
    private lateinit var stockButton: Button
    private lateinit var reportButton: Button
    private lateinit var viewOrdersButton: Button
    private lateinit var logoutButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_admin_dashboard)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.dashboardRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        sessionManager = SessionManager(this)
        medicineRepository = MedicineRepository(this)
        orderRepository = OrderRepository(this)

        bindViews()
        setupRecyclerView()
        setupActions()
        loadDashboard()
    }

    override fun onResume() {
        super.onResume()
        loadDashboard()
    }

    private fun bindViews() {
        welcomeTextView = findViewById(R.id.welcomeTextView)
        dashboardTitleTextView = findViewById(R.id.dashboardTitleTextView)
        totalMedicineTextView = findViewById(R.id.totalMedicineTextView)
        totalStockTextView = findViewById(R.id.totalStockTextView)
        lowStockTextView = findViewById(R.id.lowStockTextView)
        recyclerView = findViewById(R.id.medicineRecyclerView)
        addButton = findViewById(R.id.addMedicineButton)
        stockButton = findViewById(R.id.manageStockButton)
        reportButton = findViewById(R.id.reportButton)
        viewOrdersButton = findViewById(R.id.viewOrdersButton)
        logoutButton = findViewById(R.id.logoutButton)
    }

    private fun setupRecyclerView() {
        medicineAdapter = MedicineAdapter(
            medicines = emptyList(),
            userRole = sessionManager.getRole(),
            onEditClicked = { medicine ->
                val intent = Intent(this, AddEditMedicineActivity::class.java)
                intent.putExtra(AddEditMedicineActivity.EXTRA_MEDICINE_ID, medicine.id)
                intent.putExtra(AddEditMedicineActivity.EXTRA_IS_ADMIN, sessionManager.isAdmin())
                intent.putExtra(AddEditMedicineActivity.EXTRA_IS_PETUGAS, sessionManager.getRole() == SessionManager.ROLE_PETUGAS)
                startActivity(intent)
            },
            onDeleteClicked = { medicine -> showDeleteDialog(medicine) },
            onOrderClicked = { medicine -> showOrderDialog(medicine) }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = medicineAdapter
    }

    private fun setupActions() {
        if (sessionManager.isAdmin()) {
            addButton.visibility = View.VISIBLE
            addButton.setOnClickListener {
                val intent = Intent(this, AddEditMedicineActivity::class.java)
                intent.putExtra(AddEditMedicineActivity.EXTRA_IS_ADMIN, true)
                startActivity(intent)
            }
        } else {
            addButton.visibility = View.GONE
        }

        if (sessionManager.getRole() == SessionManager.ROLE_PELANGGAN) {
            // Pelanggan hanya bisa lihat dan pesan obat
            addButton.visibility = View.GONE
            stockButton.visibility = View.GONE
            reportButton.visibility = View.GONE
            viewOrdersButton.visibility = View.GONE
        } else {
            stockButton.visibility = View.VISIBLE
            reportButton.visibility = View.VISIBLE
            viewOrdersButton.visibility = View.VISIBLE
            stockButton.setOnClickListener {
                Toast.makeText(this, "Admin bisa update stok dari tombol edit pada data obat.", Toast.LENGTH_LONG).show()
            }
            reportButton.setOnClickListener {
                val intent = Intent(this, ReportActivity::class.java)
                startActivity(intent)
            }
            viewOrdersButton.setOnClickListener {
                val intent = Intent(this, OrdersListActivity::class.java)
                startActivity(intent)
            }
        }

        logoutButton.setOnClickListener {
            sessionManager.logout()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    private fun showOrderDialog(medicine: Medicine) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_order, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        val medicineNameTextView = dialogView.findViewById<TextView>(R.id.medicineNameTextView)
        val medicinePriceTextView = dialogView.findViewById<TextView>(R.id.medicinePriceTextView)
        val stockInfoTextView = dialogView.findViewById<TextView>(R.id.stockInfoTextView)
        val quantityEditText = dialogView.findViewById<android.widget.EditText>(R.id.quantityEditText)
        val totalPriceTextView = dialogView.findViewById<TextView>(R.id.totalPriceTextView)
        val cancelButton = dialogView.findViewById<Button>(R.id.cancelButton)
        val confirmOrderButton = dialogView.findViewById<Button>(R.id.confirmOrderButton)

        medicineNameTextView.text = medicine.name
        medicinePriceTextView.text = java.text.NumberFormat.getCurrencyInstance(java.util.Locale("in", "ID")).format(medicine.price)
        stockInfoTextView.text = "Stok tersedia: ${medicine.stock}"

        // Update total price when quantity changes
        quantityEditText.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val quantity = s.toString().toIntOrNull() ?: 0
                val total = quantity * medicine.price
                totalPriceTextView.text = "Total: ${java.text.NumberFormat.getCurrencyInstance(java.util.Locale("in", "ID")).format(total)}"
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        cancelButton.setOnClickListener { dialog.dismiss() }

        confirmOrderButton.setOnClickListener {
            val quantity = quantityEditText.text.toString().toIntOrNull()
            if (quantity == null || quantity <= 0) {
                Toast.makeText(this, "Masukkan jumlah pesanan yang valid!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (quantity > medicine.stock) {
                Toast.makeText(this, "Stok tidak mencukupi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Simpan pesanan
            orderRepository.addOrder(
                medicineId = medicine.id,
                medicineName = medicine.name,
                quantity = quantity,
                totalPrice = quantity * medicine.price,
                customerName = sessionManager.getUserName(),
                customerUsername = sessionManager.getUserName()
            )

            Toast.makeText(this, "Pesanan berhasil dikirim!", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
            loadDashboard()
        }

        dialog.show()
    }

    private fun loadDashboard() {
        val medicines = medicineRepository.getMedicines()
        val role = sessionManager.getRole()

        val roleLabel = when (role) {
            SessionManager.ROLE_ADMIN -> getString(R.string.role_admin)
            SessionManager.ROLE_PETUGAS -> getString(R.string.role_petugas)
            SessionManager.ROLE_PELANGGAN -> getString(R.string.role_pelanggan)
            else -> getString(R.string.role_petugas)
        }

        val dashboardTitle = when (role) {
            SessionManager.ROLE_ADMIN -> getString(R.string.dashboard_title_admin)
            SessionManager.ROLE_PETUGAS -> getString(R.string.dashboard_title_petugas)
            SessionManager.ROLE_PELANGGAN -> getString(R.string.dashboard_title_pelanggan)
            else -> getString(R.string.dashboard_title_petugas)
        }

        welcomeTextView.text = getString(R.string.dashboard_welcome_format, sessionManager.getUserName(), roleLabel)
        dashboardTitleTextView.text = dashboardTitle
        totalMedicineTextView.text = medicines.size.toString()
        totalStockTextView.text = medicineRepository.getTotalStock().toString()
        lowStockTextView.text = medicineRepository.getLowStockCount().toString()
        medicineAdapter.updateData(medicines)
    }

    private fun showDeleteDialog(medicine: Medicine) {
        AlertDialog.Builder(this)
            .setTitle("Hapus data obat")
            .setMessage("Yakin ingin menghapus ${medicine.name}?")
            .setPositiveButton("Hapus") { _, _ ->
                medicineRepository.deleteMedicine(medicine.id)
                loadDashboard()
                Toast.makeText(this, "Data obat dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
