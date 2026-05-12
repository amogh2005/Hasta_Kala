package com.example.hastakala.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sales")
data class SaleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val item: String, // Changed from product to item as per spec
    val color: String,
    val price: Double,
    val date: Long = System.currentTimeMillis()
)