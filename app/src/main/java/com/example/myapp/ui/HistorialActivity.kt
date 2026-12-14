package com.example.myapp.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp.R
import com.example.myapp.data.model.Pedido
import com.example.myapp.util.Formato
import com.example.myapp.viewmodel.ProductoViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class HistorialActivity : AppCompatActivity() {

    private val viewModel: ProductoViewModel by viewModels()

    private lateinit var adapter: HistorialAdapter
    private lateinit var txtVacio: TextView
    private lateinit var txtResumen: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historial)

        val recycler = findViewById<RecyclerView>(R.id.recyclerHistorial)
        txtVacio = findViewById(R.id.txtVacioHistorial)
        txtResumen = findViewById(R.id.txtResumenHistorial)

        findViewById<MaterialButton>(R.id.btnBorrarHistorial)
            .setOnClickListener { confirmarBorrarTodo() }

        Navegacion.configurar(
            this,
            findViewById<BottomNavigationView>(R.id.navPrincipal),
            R.id.nav_historial
        )

        adapter = HistorialAdapter(
            alVerDetalles = { pedido -> mostrarDetalles(pedido) },
            alEliminar = { pedido -> confirmarEliminar(pedido) }
        )

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        viewModel.pedidos.observe(this) { pedidos ->
            adapter.actualizar(pedidos)

            txtVacio.visibility = if (pedidos.isEmpty()) View.VISIBLE else View.GONE

            val total = pedidos.sumOf { it.total }
            txtResumen.text = if (pedidos.isEmpty()) {
                "Sin ventas registradas"
            } else {
                "${pedidos.size} ventas · ${Formato.dinero(total)}"
            }

            findViewById<MaterialButton>(R.id.btnBorrarHistorial)
                .visibility = if (pedidos.isEmpty()) View.GONE else View.VISIBLE
        }
    }

    private fun mostrarDetalles(pedido: Pedido) {
        lifecycleScope.launch {
            try {
                val detalles = viewModel.obtenerDetalles(pedido.id)

                val mensaje = if (detalles.isEmpty()) {
                    "No hay productos registrados en esta venta."
                } else {
                    detalles.joinToString("\n\n") {
                        "${it.nombreProducto}\n" +
                            "${it.cantidad} × ${Formato.dinero(it.precioUnitario)} = " +
                            Formato.dinero(it.subtotal)
                    } + "\n\nTotal: ${Formato.dinero(pedido.total)}"
                }

                AlertDialog.Builder(this@HistorialActivity)
                    .setTitle("Venta #${pedido.id}")
                    .setMessage(mensaje)
                    .setPositiveButton("Cerrar", null)
                    .show()
            } catch (e: Exception) {
                Toast.makeText(
                    this@HistorialActivity,
                    "No se pudieron cargar los detalles",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun confirmarEliminar(pedido: Pedido) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar venta")
            .setMessage(
                "¿Eliminar la venta #${pedido.id}?\n\n" +
                    "Las unidades vendidas volverán al inventario."
            )
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.eliminarPedido(pedido.id)
                Toast.makeText(this, "Venta eliminada", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun confirmarBorrarTodo() {
        AlertDialog.Builder(this)
            .setTitle("Borrar historial")
            .setMessage(
                "¿Quieres eliminar todas las ventas registradas?\n\n" +
                    "Esta acción no devolverá productos al inventario."
            )
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Borrar todo") { _, _ ->
                viewModel.eliminarHistorial()
                Toast.makeText(this, "Historial borrado", Toast.LENGTH_SHORT).show()
            }
            .show()
    }
}
