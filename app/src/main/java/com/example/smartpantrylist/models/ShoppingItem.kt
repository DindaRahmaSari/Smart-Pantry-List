package com.example.smartpantrylist.models

data class ShoppingItem(
    var name: String = "",
    var quantity: Int = 0,
    var expiry: String = "",
    var id: String? = null // ✅ untuk menyimpan key Firebase
)

