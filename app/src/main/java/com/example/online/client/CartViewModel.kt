package com.example.online.client

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.online.model.CartItem


class CartViewModel : ViewModel() {
    val cartItems = MutableLiveData<MutableList<CartItem>>(mutableListOf())

    fun addToCart(item: CartItem) {
        val list = cartItems.value ?: mutableListOf()

        val existing = list.find { it.productId == item.productId }

        if (existing != null) {
            existing.quantity += item.quantity
        } else {
            list.add(item)
        }

        cartItems.value = list
    }
}
