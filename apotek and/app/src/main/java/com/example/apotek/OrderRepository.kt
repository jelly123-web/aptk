package com.example.apotek

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderRepository(context: Context) {
    private val preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun getOrders(): MutableList<Order> {
        val rawJson = preferences.getString(KEY_ORDERS, "[]").orEmpty()
        val orders = mutableListOf<Order>()
        val jsonArray = JSONArray(rawJson)

        for (index in 0 until jsonArray.length()) {
            val item = jsonArray.getJSONObject(index)
            orders.add(
                Order(
                    id = item.getInt("id"),
                    medicineId = item.getInt("medicineId"),
                    medicineName = item.getString("medicineName"),
                    quantity = item.getInt("quantity"),
                    totalPrice = item.getInt("totalPrice"),
                    customerName = item.getString("customerName"),
                    customerUsername = item.getString("customerUsername"),
                    orderDate = item.getString("orderDate"),
                    status = item.getString("status")
                )
            )
        }

        return orders
    }

    fun addOrder(
        medicineId: Int,
        medicineName: String,
        quantity: Int,
        totalPrice: Int,
        customerName: String,
        customerUsername: String
    ) {
        val orders = getOrders()
        val nextId = (orders.maxOfOrNull { it.id } ?: 0) + 1
        val currentDate = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

        orders.add(
            Order(
                id = nextId,
                medicineId = medicineId,
                medicineName = medicineName,
                quantity = quantity,
                totalPrice = totalPrice,
                customerName = customerName,
                customerUsername = customerUsername,
                orderDate = currentDate,
                status = "pending"
            )
        )

        saveOrders(orders)
    }

    fun confirmOrder(orderId: Int) {
        val updatedOrders = getOrders().map { order ->
            if (order.id == orderId) {
                order.copy(status = "confirmed")
            } else {
                order
            }
        }
        saveOrders(updatedOrders)
    }

    fun deleteOrder(orderId: Int) {
        val orders = getOrders().filterNot { it.id == orderId }
        saveOrders(orders)
    }

    private fun saveOrders(orders: List<Order>) {
        val jsonArray = JSONArray()

        orders.forEach { order ->
            jsonArray.put(
                JSONObject().apply {
                    put("id", order.id)
                    put("medicineId", order.medicineId)
                    put("medicineName", order.medicineName)
                    put("quantity", order.quantity)
                    put("totalPrice", order.totalPrice)
                    put("customerName", order.customerName)
                    put("customerUsername", order.customerUsername)
                    put("orderDate", order.orderDate)
                    put("status", order.status)
                }
            )
        }

        preferences.edit().putString(KEY_ORDERS, jsonArray.toString()).apply()
    }

    companion object {
        private const val PREF_NAME = "apotek_orders"
        private const val KEY_ORDERS = "orders"
    }
}
