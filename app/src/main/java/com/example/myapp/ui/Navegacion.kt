package com.example.myapp.ui

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import com.example.myapp.R
import com.google.android.material.bottomnavigation.BottomNavigationView

/** Conecta la barra inferior con las cuatro pantallas principales. */
object Navegacion {

    fun configurar(
        activity: AppCompatActivity,
        nav: BottomNavigationView,
        actual: Int
    ) {
        nav.selectedItemId = actual

        nav.setOnItemSelectedListener { item ->
            if (item.itemId == actual) return@setOnItemSelectedListener true

            val destino = when (item.itemId) {
                R.id.nav_pedidos -> PedidosActivity::class.java
                R.id.nav_semanas -> SemanasActivity::class.java
                R.id.nav_historial -> HistorialActivity::class.java
                else -> MainActivity::class.java
            }

            activity.startActivity(Intent(activity, destino))
            activity.overridePendingTransition(0, 0)
            activity.finish()
            true
        }
    }
}
