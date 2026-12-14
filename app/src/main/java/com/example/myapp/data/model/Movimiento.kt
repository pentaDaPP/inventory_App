package com.example.myapp.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object TipoMovimiento {
    const val ENTRADA = "ENTRADA"
    const val SALIDA = "SALIDA"
}

/**
 * Cada cambio de existencias queda registrado aquí.
 *
 * - ENTRADA: mercancía que llega a la tienda, inventario inicial o ajuste al alza.
 * - SALIDA: venta o ajuste a la baja.
 *
 * Se guarda el nombre del producto como texto para que el historial semanal
 * siga siendo legible aunque el producto se elimine después.
 */
@Entity(
    tableName = "movimientos",
    indices = [
        Index(value = ["productoId"]),
        Index(value = ["fecha"]),
        Index(value = ["pedidoId"])
    ]
)
data class Movimiento(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val productoId: Int,
    val nombreProducto: String,
    val tipo: String,
    val cantidad: Int,
    val fecha: Long = System.currentTimeMillis(),
    val pedidoId: Int? = null,
    val referencia: String? = null
)
