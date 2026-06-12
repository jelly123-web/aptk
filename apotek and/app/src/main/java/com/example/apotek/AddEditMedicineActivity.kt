package com.example.apotek

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AddEditMedicineActivity : AppCompatActivity() {
    private lateinit var medicineRepository: MedicineRepository

    private lateinit var titleTextView: TextView
    private lateinit var nameEditText: EditText
    private lateinit var categoryEditText: EditText
    private lateinit var stockEditText: EditText
    private lateinit var priceEditText: EditText
    private lateinit var descriptionEditText: EditText
    private lateinit var saveButton: Button
    private lateinit var cancelButton: Button

    private var medicineId: Int = INVALID_ID
    private var isAdmin: Boolean = false
    private var isPetugas: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_edit_medicine)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.formRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        medicineRepository = MedicineRepository(this)
        medicineId = intent.getIntExtra(EXTRA_MEDICINE_ID, INVALID_ID)
        isAdmin = intent.getBooleanExtra(EXTRA_IS_ADMIN, false)
        isPetugas = intent.getBooleanExtra(EXTRA_IS_PETUGAS, false)

        bindViews()
        populateDataIfNeeded()
        setupVisibilityByRole()

        saveButton.setOnClickListener { saveMedicine() }
        cancelButton.setOnClickListener { finish() }
    }

    private fun setupVisibilityByRole() {
        when {
            isAdmin -> {
                // Admin bisa edit semua
                nameEditText.isEnabled = true
                categoryEditText.isEnabled = true
                priceEditText.isEnabled = true
                descriptionEditText.isEnabled = true
                stockEditText.isEnabled = true
            }
            isPetugas -> {
                // Petugas hanya bisa edit stok
                nameEditText.isEnabled = false
                categoryEditText.isEnabled = false
                priceEditText.isEnabled = false
                descriptionEditText.isEnabled = false
                stockEditText.isEnabled = true
            }
            else -> {
                // Peminjam tidak bisa edit apa-apa
                nameEditText.isEnabled = false
                categoryEditText.isEnabled = false
                priceEditText.isEnabled = false
                descriptionEditText.isEnabled = false
                stockEditText.isEnabled = false
                saveButton.isEnabled = false
            }
        }
    }

    private fun bindViews() {
        titleTextView = findViewById(R.id.formTitleTextView)
        nameEditText = findViewById(R.id.nameEditText)
        categoryEditText = findViewById(R.id.categoryEditText)
        stockEditText = findViewById(R.id.stockEditText)
        priceEditText = findViewById(R.id.priceEditText)
        descriptionEditText = findViewById(R.id.descriptionEditText)
        saveButton = findViewById(R.id.saveMedicineButton)
        cancelButton = findViewById(R.id.cancelButton)
    }

    private fun populateDataIfNeeded() {
        if (medicineId == INVALID_ID) {
            titleTextView.text = getString(R.string.add_medicine_title)
            return
        }

        titleTextView.text = getString(R.string.edit_medicine_title)
        val medicine = medicineRepository.getMedicineById(medicineId) ?: return

        nameEditText.setText(medicine.name)
        categoryEditText.setText(medicine.category)
        stockEditText.setText(medicine.stock.toString())
        priceEditText.setText(medicine.price.toString())
        descriptionEditText.setText(medicine.description)
    }

    private fun saveMedicine() {
        val name = nameEditText.text.toString().trim()
        val category = categoryEditText.text.toString().trim()
        val stockText = stockEditText.text.toString().trim()
        val priceText = priceEditText.text.toString().trim()
        val description = descriptionEditText.text.toString().trim()

        if (name.isEmpty()) {
            nameEditText.error = "Nama obat wajib diisi"
            nameEditText.requestFocus()
            return
        }

        if (category.isEmpty()) {
            categoryEditText.error = "Kategori wajib diisi"
            categoryEditText.requestFocus()
            return
        }

        val stock = stockText.toIntOrNull()
        if (stock == null) {
            stockEditText.error = "Stok harus berupa angka"
            stockEditText.requestFocus()
            return
        }

        val price = priceText.toIntOrNull()
        if (price == null) {
            priceEditText.error = "Harga harus berupa angka"
            priceEditText.requestFocus()
            return
        }

        if (description.isEmpty()) {
            descriptionEditText.error = "Deskripsi wajib diisi"
            descriptionEditText.requestFocus()
            return
        }

        if (medicineId == INVALID_ID) {
            medicineRepository.addMedicine(name, category, stock, price, description)
            Toast.makeText(this, "Data obat berhasil ditambahkan", Toast.LENGTH_SHORT).show()
        } else {
            medicineRepository.updateMedicine(medicineId, name, category, stock, price, description)
            Toast.makeText(this, "Data obat berhasil diperbarui", Toast.LENGTH_SHORT).show()
        }

        finish()
    }

    companion object {
        const val EXTRA_MEDICINE_ID = "extra_medicine_id"
        const val EXTRA_IS_ADMIN = "extra_is_admin"
        const val EXTRA_IS_PETUGAS = "extra_is_petugas"
        private const val INVALID_ID = -1
    }
}
