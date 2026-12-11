
package com.example.myapp.ui

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp.R
import com.example.myapp.data.model.Pedido
import com.example.myapp.data.model.DetallePedido
import com.example.myapp.data.model.Producto
import com.example.myapp.viewmodel.ProductoViewModel
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale

class PedidosActivity : AppCompatActivity() {

    private val viewModel: ProductoViewModel by viewModels()

    private lateinit var adapter: PedidosAdapter
    private lateinit var txtTotal: TextView
    private lateinit var txtVacio: TextView
    private lateinit var buscador: EditText

    private val seleccionados = mutableMapOf<Int, Int>()

    private var todosLosProductos: List<Producto> = emptyList()
    private var productosMostrados: List<Producto> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pedidos)

        val recycler = findViewById<RecyclerView>(R.id.recyclerPedidos)
        buscador = findViewById(R.id.edtBuscarPedido)

        val btnBuscar = findViewById<MaterialButton>(R.id.btnBuscarPedido)
        val btnFinalizar = findViewById<MaterialButton>(R.id.btnFinalizarPedido)

        txtTotal = findViewById(R.id.txtTotalPedido)
        txtVacio = findViewById(R.id.txtVacioPedidos)

        adapter = PedidosAdapter { producto, nuevaCantidad ->

            if (nuevaCantidad <= 0) {
                seleccionados.remove(producto.id)
            } else {
                seleccionados[producto.id] = nuevaCantidad
            }

            // ACTUALIZACIÓN INMEDIATA DE LA LISTA
            adapter.actualizar(productosMostrados, seleccionados)

            // ACTUALIZACIÓN INMEDIATA DEL TOTAL
            actualizarTotal()
        }

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        viewModel.productos.observe(this) { productos ->

            todosLosProductos = productos

            // Comprobar que las cantidades seleccionadas
            // no superen las existencias actuales.
            seleccionados.keys.toList().forEach { id ->

                val producto = productos.find { it.id == id }

                if (producto == null || producto.cantidad <= 0) {
                    seleccionados.remove(id)

                } else if ((seleccionados[id] ?: 0) > producto.cantidad) {
                    seleccionados[id] = producto.cantidad
                }
            }

            actualizarLista()
            actualizarTotal()
        }

        buscador.addTextChangedListener(
            SimpleTextWatcher {
                actualizarLista()
            }
        )

        btnBuscar.setOnClickListener {
            actualizarLista()
        }

        btnFinalizar.setOnClickListener {
            finalizarPedido()
        }

        findViewById<MaterialButton>(R.id.btnVolverPedidos)
            .setOnClickListener {
                finish()
            }
    }

    // Actualiza los productos visibles según la búsqueda.
    private fun actualizarLista() {

        val texto = buscador.text.toString().trim()

        productosMostrados = todosLosProductos.filter { producto ->
            producto.nombre.contains(texto, ignoreCase = true)
        }

        adapter.actualizar(productosMostrados, seleccionados)

        txtVacio.visibility =
            if (productosMostrados.isEmpty()) View.VISIBLE else View.GONE

        if (productosMostrados.isEmpty()) {
            txtVacio.text = "No se encontraron productos."
        }
    }

    // Calcula el total de todos los productos seleccionados.
    private fun actualizarTotal() {

        val total = todosLosProductos.sumOf { producto ->
            producto.precio * (seleccionados[producto.id] ?: 0)
        }

        txtTotal.text = "TOTAL: ${
            NumberFormat.getCurrencyInstance(Locale.US).format(total)
        }"
    }

    private fun finalizarPedido() {

        if (seleccionados.isEmpty()) {
            Toast.makeText(
                this,
                "Agrega productos al pedido",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val detalles = seleccionados.mapNotNull { (id, cantidad) ->

            todosLosProductos.find { it.id == id }?.let { producto ->

                DetallePedido(
                    pedidoId = 0,
                    productoId = producto.id,
                    nombreProducto = producto.nombre,
                    cantidad = cantidad,
                    precioUnitario = producto.precio,
                    subtotal = producto.precio * cantidad
                )
            }
        }

        val total = detalles.sumOf { it.subtotal }

        AlertDialog.Builder(this)
            .setTitle("Confirmar pedido")
            .setMessage(
                "Productos: ${detalles.size}\n" +
                "Total: ${
                    NumberFormat.getCurrencyInstance(Locale.US).format(total)
                }\n\n¿Confirmar esta venta?"
            )
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Confirmar") { _, _ ->

                val pedido = Pedido(total = total)

                viewModel.registrarPedido(pedido, detalles) { resultado ->

                    resultado.onSuccess {

                        seleccionados.clear()

                        Toast.makeText(
                            this,
                            "Pedido registrado correctamente",
                            Toast.LENGTH_LONG
                        ).show()

                        finish()

                    }.onFailure { error ->

                        Toast.makeText(
                            this,
                            error.message ?: "Error al registrar el pedido",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
            .show()
    }
}
