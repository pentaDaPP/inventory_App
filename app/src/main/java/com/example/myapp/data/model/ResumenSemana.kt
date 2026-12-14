package com.example.myapp.data.model

/** Una fila del cierre semanal: un producto con lo que entró, se vendió y quedó. */
data class FilaSemana(
    val productoId: Int,
    val nombre: String,
    val entradas: Int,
    val salidas: Int,
    val existencia: Int
)

/** Resumen completo de una semana (lunes a domingo). */
data class ResumenSemana(
    val inicio: Long,
    val fin: Long,
    val numero: Int,
    val filas: List<FilaSemana>,
    val entradas: Int,
    val salidas: Int,
    val existencia: Int
)
