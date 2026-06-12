package com.example.apotek

data class Order(
    val id: Int,
    val medicineId: Int,
    val medicineName: String,
    val quantity: Int,
    val totalPrice: Int,
    val customerName: String,
    val customerUsername: String,
    val orderDate: String,
    val status: String // "pending" or "confirmed"
)
