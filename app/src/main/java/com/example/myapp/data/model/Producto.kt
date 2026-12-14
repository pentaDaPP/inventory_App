package com.example.myapp.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "productos")
data class Producto(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val cantidad: Int,
    val precio: Double,
    val precioTotal: Double = cantidad * precio,
    @ColumnInfo(defaultValue = "1")
    val activo: Int = 1
)
