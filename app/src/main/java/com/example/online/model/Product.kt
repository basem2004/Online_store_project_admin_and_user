package com.example.online.model

data class Product(
    var id :String = "",
    var name: String = "",
    var description: String = "",
    var imageUrl: String = "",
    var price: Double = 0.0,
    var rating: Float = 0.0f,
    var ordersCount: Int = 0
)
