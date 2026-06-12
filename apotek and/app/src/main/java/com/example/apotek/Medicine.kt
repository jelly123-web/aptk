package com.example.apotek

data class Medicine(
    val id: Int,
    val name: String,
    val category: String,
    val stock: Int,
    val price: Int,
    val description: String
)
