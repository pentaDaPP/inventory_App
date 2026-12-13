package com.example.myapp.ui

import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.example.myapp.R
import com.example.myapp.data.model.Pedido
import com.example.myapp.viewmodel.ProductoViewModel
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.text.NumberFormat

class HistorialActivity : AppCompatActivity() {

    private val viewModel: ProductoViewModel by viewModels()
    private lateinit var contenedor: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historial)

        contenedor = findViewById(R.id.contenedorHistorial)

        findViewById<MaterialButton>(R.id.btnVolverHistorial)
            .setOnClickListener { finish() }

        findViewById<MaterialButton>(R.id.btnBorrarHistorial)
            .setOnClickListener { confirmarBorrarTodo() }

        viewModel.pedidos.observe(this) { pedidos ->
            mostrarPedidos(pedidos)
        }
    }

    private fun mostrarPedidos(pedidos: List<Pedido>) {
        contenedor.removeAllViews()

        if (pedidos.isEmpty()) {
            val texto = TextView(this).apply {
                text = "Todavía no hay ventas registradas."
                textSize = 16f
                gravity = Gravity.CENTER
                setPadding(16, 40, 16, 40)
            }

            contenedor.addView(texto)
            return
        }

        pedidos.forEach { pedido ->

            // Tarjeta de cada venta
            val tarjeta = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 16, 16, 16)

                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(android.graphics.Color.WHITE)
                    cornerRadius = 16f
                    setStroke(1, android.graphics.Color.LTGRAY)
                }
            }

            // Fecha y hora
            val fecha = SimpleDateFormat(
                "dd/MM/yyyy HH:mm",
                Locale.getDefault()
            ).format(Date(pedido.fecha))

            // Número del pedido
            val titulo = TextView(this).apply {
                text = "Pedido #${pedido.id}"
                textSize = 19f
                setTypeface(null, android.graphics.Typeface.BOLD)
            }

            // Información de la venta
            val informacion = TextView(this).apply {
                text = "Fecha: $fecha\nTotal: ${
                    NumberFormat.getCurrencyInstance(Locale.US)
                        .format(pedido.total)
                }"
                textSize = 16f
                setPadding(0, 8, 0, 8)
            }

            // Botón para ver los productos
            val btnDetalles = MaterialButton(this).apply {
                text = "Ver productos"

                setOnClickListener {
                    mostrarDetalles(pedido)
                }
            }

            // Botón para eliminar una venta
            val btnEliminar = MaterialButton(this).apply {
                text = "Eliminar pedido"

                setOnClickListener {
                    confirmarEliminar(pedido)
                }
            }

            tarjeta.addView(titulo)
            tarjeta.addView(informacion)
            tarjeta.addView(btnDetalles)
            tarjeta.addView(btnEliminar)

            val parametros = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 16
            }

            contenedor.addView(tarjeta, parametros)
        }
    }

    // Mostrar los productos de una venta
    private fun mostrarDetalles(pedido: Pedido) {
        lifecycleScope.launch {
            try {
                val detalles = viewModel.obtenerDetalles(pedido.id)

                val mensaje = if (detalles.isEmpty()) {
                    "No hay productos registrados en esta venta."
                } else {
                    val formato = NumberFormat.getCurrencyInstance(Locale.US)
                    detalles.joinToString("\n\n") {
                        "${it.nombreProducto}\n" +
                        "${it.cantidad} x ${formato.format(it.precioUnitario)} = ${formato.format(it.subtotal)}"
                    }
                }

                AlertDialog.Builder(this@HistorialActivity)
                    .setTitle("Pedido #${pedido.id}")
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

    // Confirmar eliminación individual
    private fun confirmarEliminar(pedido: Pedido) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar venta")
            .setMessage(
                "¿Eliminar el pedido #${pedido.id} del historial?"
            )
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.eliminarPedido(pedido.id)
            }
            .show()
    }

    // Confirmar eliminación de todo el historial
    private fun confirmarBorrarTodo() {
        AlertDialog.Builder(this)
            .setTitle("Borrar historial")
            .setMessage(
                "¿Quieres eliminar todas las ventas registradas? " +
                "Esta acción no devolverá productos al inventario."
            )
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Borrar todo") { _, _ ->
                viewModel.eliminarHistorial()
            }
            .show()
    }
}
