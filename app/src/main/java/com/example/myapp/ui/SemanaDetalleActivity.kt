package com.example.myapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp.R
import com.example.myapp.data.model.ResumenSemana
import com.example.myapp.util.Fechas
import com.example.myapp.util.Formato
import com.example.myapp.viewmodel.ProductoViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch

class SemanaDetalleActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_INICIO = "semana_inicio"
    }

    private val viewModel: ProductoViewModel by viewModels()

    private lateinit var adapter: FilasSemanaAdapter
    private lateinit var txtTitulo: TextView
    private lateinit var txtRango: TextView
    private lateinit var txtKpiEntradas: TextView
    private lateinit var txtKpiSalidas: TextView
    private lateinit var txtKpiExistencia: TextView
    private lateinit var txtTotalProductos: TextView
    private lateinit var txtTotalEntradas: TextView
    private lateinit var txtTotalSalidas: TextView
    private lateinit var txtTotalExistencia: TextView

    private var resumen: ResumenSemana? = null
    private var inicio: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_semana_detalle)

        inicio = intent.getLongExtra(
            EXTRA_INICIO,
            Fechas.inicioSemana(System.currentTimeMillis())
        )

        txtTitulo = findViewById(R.id.txtTituloSemana)
        txtRango = findViewById(R.id.txtRangoSemana)
        txtKpiEntradas = findViewById(R.id.txtKpiEntradas)
        txtKpiSalidas = findViewById(R.id.txtKpiSalidas)
        txtKpiExistencia = findViewById(R.id.txtKpiExistencia)
        txtTotalProductos = findViewById(R.id.txtTotalProductos)
        txtTotalEntradas = findViewById(R.id.txtTotalEntradas)
        txtTotalSalidas = findViewById(R.id.txtTotalSalidas)
        txtTotalExistencia = findViewById(R.id.txtTotalExistencia)

        findViewById<android.view.View>(R.id.btnVolverSemana)
            .setOnClickListener { finish() }

        findViewById<android.view.View>(R.id.btnCompartirSemana)
            .setOnClickListener { compartir() }

        Navegacion.configurar(
            this,
            findViewById<BottomNavigationView>(R.id.navPrincipal),
            R.id.nav_semanas
        )

        adapter = FilasSemanaAdapter()

        val recycler = findViewById<RecyclerView>(R.id.recyclerFilas)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        lifecycleScope.launch {
            val datos = viewModel.resumenSemana(inicio)
            resumen = datos
            pintar(datos)
        }
    }

    private fun pintar(datos: ResumenSemana) {
        val esActual = datos.inicio == Fechas.inicioSemana(System.currentTimeMillis())

        txtTitulo.text = "Semana ${datos.numero}"
        txtRango.text = "${Fechas.rangoSemana(datos.inicio)}" +
            if (esActual) " · semana actual" else ""

        txtKpiEntradas.text = "+${Formato.unidades(datos.entradas)}"
        txtKpiSalidas.text = "−${Formato.unidades(datos.salidas)}"
        txtKpiExistencia.text = Formato.unidades(datos.existencia)

        txtTotalProductos.text = "Total · ${datos.filas.size} productos"
        txtTotalEntradas.text = "+${Formato.unidades(datos.entradas)}"
        txtTotalSalidas.text = "−${Formato.unidades(datos.salidas)}"
        txtTotalExistencia.text = Formato.unidades(datos.existencia)

        adapter.actualizar(datos.filas)

        val vacio = findViewById<TextView>(R.id.txtVacioFilas)
        vacio.visibility = if (datos.filas.isEmpty()) View.VISIBLE else View.GONE
        vacio.text = if (esActual) {
            "Esta semana todavía no tiene entradas ni ventas."
        } else {
            "Sin movimientos ni existencias en esta semana."
        }
    }

    private fun compartir() {
        val datos = resumen
        if (datos == null) {
            Toast.makeText(this, "Espera un momento…", Toast.LENGTH_SHORT).show()
            return
        }

        val detalle = datos.filas
            .filter { it.entradas > 0 || it.salidas > 0 }
            .joinToString("\n") {
                "${it.nombre}: +${it.entradas} / −${it.salidas} / quedan ${it.existencia}"
            }

        val texto = buildString {
            appendLine("Cierre ${txtTitulo.text} (${Fechas.rangoSemana(datos.inicio)})")
            appendLine()
            appendLine("Entró: +${datos.entradas}")
            appendLine("Vendió: −${datos.salidas}")
            appendLine("Quedó: ${datos.existencia}")
            if (detalle.isNotBlank()) {
                appendLine()
                append(detalle)
            }
        }

        startActivity(
            Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, texto)
                },
                "Compartir cierre semanal"
            )
        )
    }
}
