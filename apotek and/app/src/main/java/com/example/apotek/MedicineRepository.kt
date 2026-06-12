package com.example.apotek

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class MedicineRepository(context: Context) {
    private val preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun getMedicines(): MutableList<Medicine> {
        seedIfNeeded()
        val rawJson = preferences.getString(KEY_MEDICINES, "[]").orEmpty()
        val medicines = mutableListOf<Medicine>()
        val jsonArray = JSONArray(rawJson)

        for (index in 0 until jsonArray.length()) {
            val item = jsonArray.getJSONObject(index)
            medicines.add(
                Medicine(
                    id = item.getInt("id"),
                    name = item.getString("name"),
                    category = item.getString("category"),
                    stock = item.getInt("stock"),
                    price = item.getInt("price"),
                    description = item.getString("description")
                )
            )
        }

        return medicines
    }

    fun getMedicineById(id: Int): Medicine? {
        return getMedicines().firstOrNull { it.id == id }
    }

    fun addMedicine(name: String, category: String, stock: Int, price: Int, description: String) {
        val medicines = getMedicines()
        val nextId = (medicines.maxOfOrNull { it.id } ?: 0) + 1
        medicines.add(Medicine(nextId, name, category, stock, price, description))
        saveMedicines(medicines)
    }

    fun updateMedicine(
        id: Int,
        name: String,
        category: String,
        stock: Int,
        price: Int,
        description: String
    ) {
        val updatedMedicines = getMedicines().map { medicine ->
            if (medicine.id == id) {
                medicine.copy(
                    name = name,
                    category = category,
                    stock = stock,
                    price = price,
                    description = description
                )
            } else {
                medicine
            }
        }
        saveMedicines(updatedMedicines)
    }

    fun deleteMedicine(id: Int) {
        val medicines = getMedicines().filterNot { it.id == id }
        saveMedicines(medicines)
    }

    fun getTotalStock(): Int = getMedicines().sumOf { it.stock }

    fun getLowStockCount(): Int = getMedicines().count { it.stock <= 10 }

    private fun saveMedicines(medicines: List<Medicine>) {
        val jsonArray = JSONArray()

        medicines.forEach { medicine ->
            jsonArray.put(
                JSONObject().apply {
                    put("id", medicine.id)
                    put("name", medicine.name)
                    put("category", medicine.category)
                    put("stock", medicine.stock)
                    put("price", medicine.price)
                    put("description", medicine.description)
                }
            )
        }

        preferences.edit().putString(KEY_MEDICINES, jsonArray.toString()).apply()
    }

    private fun seedIfNeeded() {
        if (preferences.contains(KEY_MEDICINES)) return

        saveMedicines(
            listOf(
                Medicine(1, "Paracetamol", "Tablet", 50, 8000, "Obat penurun demam dan nyeri."),
                Medicine(2, "Amoxicillin", "Kapsul", 18, 15000, "Antibiotik resep dokter."),
                Medicine(3, "Vitamin C", "Suplemen", 72, 12000, "Membantu menjaga daya tahan tubuh."),
                Medicine(4, "OBH Combi", "Sirup", 9, 22000, "Sirup batuk dan flu.")
            )
        )
    }

    companion object {
        private const val PREF_NAME = "apotek_data"
        private const val KEY_MEDICINES = "medicines"
    }
}
