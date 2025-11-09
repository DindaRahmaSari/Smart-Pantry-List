package com.example.smartpantrylist.models


data class PantryItem(
    var id: String? = null,
    var name: String = "",
    var quantity: Int = 0,
    var expiry: String = ""
)
