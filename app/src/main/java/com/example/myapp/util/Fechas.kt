package com.example.myapp.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Utilidades de fecha. La semana va de lunes a domingo. */
object Fechas {

    private val locale = Locale("es", "VE")

    fun inicioDia(ms: Long): Long =
        Calendar.getInstance().apply {
            timeInMillis = ms
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    fun inicioSemana(ms: Long): Long {
        val c = Calendar.getInstance()
        c.timeInMillis = inicioDia(ms)
        val dia = c.get(Calendar.DAY_OF_WEEK)
        val atras = if (dia == Calendar.SUNDAY) 6 else dia - Calendar.MONDAY
        c.add(Calendar.DAY_OF_MONTH, -atras)
        return c.timeInMillis
    }

    fun sumarDias(ms: Long, dias: Int): Long =
        Calendar.getInstance().apply {
            timeInMillis = ms
            add(Calendar.DAY_OF_MONTH, dias)
        }.timeInMillis

    fun numeroSemana(inicio: Long): Int =
        Calendar.getInstance(locale).apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
            timeInMillis = inicio
        }.get(Calendar.WEEK_OF_YEAR)

    fun rangoSemana(inicio: Long): String {
        val fin = sumarDias(inicio, 6)
        val c1 = Calendar.getInstance().apply { timeInMillis = inicio }
        val c2 = Calendar.getInstance().apply { timeInMillis = fin }

        val dia1 = c1.get(Calendar.DAY_OF_MONTH)
        val dia2 = c2.get(Calendar.DAY_OF_MONTH)
        val mes1 = mes(c1)
        val mes2 = mes(c2)
        val anio1 = c1.get(Calendar.YEAR)
        val anio2 = c2.get(Calendar.YEAR)

        return when {
            anio1 != anio2 -> "$dia1 $mes1 $anio1 – $dia2 $mes2 $anio2"
            mes1 != mes2 -> "$dia1 $mes1 – $dia2 $mes2 $anio2"
            else -> "$dia1 – $dia2 $mes2 $anio2"
        }
    }

    fun fechaLarga(ms: Long): String =
        SimpleDateFormat("EEEE, d 'de' MMMM", locale)
            .format(Date(ms))
            .replaceFirstChar { it.uppercase(locale) }

    fun fechaHora(ms: Long): String =
        SimpleDateFormat("d MMM yyyy · HH:mm", locale).format(Date(ms))

    private fun mes(c: Calendar): String =
        SimpleDateFormat("MMM", locale).format(c.time).replace(".", "").trim()
}
