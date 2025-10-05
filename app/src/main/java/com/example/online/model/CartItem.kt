package com.example.online.model

data class CartItem(
    var id: String = "",
    var productId: String = "",
    var name: String = "",
    var imageUrl: String = "",
    var price: Double = 0.0,
    var quantity: Int = 1
)
