package com.example.myapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp.R
import com.example.myapp.data.model.ResumenSemana
import com.example.myapp.util.Fechas
import com.example.myapp.viewmodel.ProductoViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch

class SemanasActivity : AppCompatActivity() {

    private val viewModel: ProductoViewModel by viewModels()
    private lateinit var adapter: SemanasAdapter
    private lateinit var txtSubtitulo: TextView

    private val cantidadSemanas = 12

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_semanas)

        txtSubtitulo = findViewById(R.id.txtSubtituloSemanas)

        Navegacion.configurar(
            this,
            findViewById<BottomNavigationView>(R.id.navPrincipal),
            R.id.nav_semanas
        )

        adapter = SemanasAdapter { semana ->
            startActivity(
                Intent(this, SemanaDetalleActivity::class.java)
                    .putExtra(SemanaDetalleActivity.EXTRA_INICIO, semana.inicio)
            )
        }

        val recycler = findViewById<RecyclerView>(R.id.recyclerSemanas)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        cargar()
    }

    private fun cargar() {
        lifecycleScope.launch {
            val todas = viewModel.resumenes(cantidadSemanas)
            val actual = Fechas.inicioSemana(System.currentTimeMillis())

            val semanas = todas.filter {
                it.inicio == actual || it.entradas > 0 || it.salidas > 0
            }

            adapter.actualizar(semanas)

            txtSubtitulo.text = when {
                semanas.size <= 1 && semanas.firstOrNull()?.let {
                    it.entradas == 0 && it.salidas == 0
                } == true ->
                    "Aún no hay movimientos registrados"

                semanas.size == 1 ->
                    "Semana en curso · ${Fechas.rangoSemana(actual)}"

                else ->
                    "${semanas.size} semanas con movimientos · " +
                        "actual ${Fechas.rangoSemana(actual)}"
            }
        }
    }
}
