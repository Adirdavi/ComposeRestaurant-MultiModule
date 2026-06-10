package com.classy.common.model

data class OrderItem(
    val menuItem: MenuItem,
    val quantity: Int
)

data class Order(
    val id: String,
    val items: List<OrderItem>,
    val customerName: String,
    val status: OrderStatus,
    val totalPrice: Double,
    val timestamp: Long,
    val notes: String = "",
    val rating: Int = 0
)
