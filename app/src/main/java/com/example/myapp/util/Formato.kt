package com.example.myapp.util

import java.text.NumberFormat
import java.util.Locale

/** Formato de dinero y cantidades al estilo venezolano: $ 1.234,56 */
object Formato {

    private val locale = Locale("es", "VE")

    private val decimales = NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    private val enteros = NumberFormat.getIntegerInstance(locale)

    fun dinero(valor: Double): String = "$ " + decimales.format(valor)

    fun unidades(valor: Int): String = enteros.format(valor)
}
