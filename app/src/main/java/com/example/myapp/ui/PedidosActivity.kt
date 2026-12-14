package com.example.myapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp.R
import com.example.myapp.data.model.DetallePedido
import com.example.myapp.data.model.Pedido
import com.example.myapp.data.model.Producto
import com.example.myapp.util.Fechas
import com.example.myapp.util.Formato
import com.example.myapp.viewmodel.ProductoViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton

class PedidosActivity : AppCompatActivity() {

    private val viewModel: ProductoViewModel by viewModels()

    private lateinit var adapter: PedidosAdapter
    private lateinit var txtTotal: TextView
    private lateinit var txtResumen: TextView
    private lateinit var txtUnidades: TextView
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

        val btnFinalizar = findViewById<MaterialButton>(R.id.btnFinalizarPedido)

        txtTotal = findViewById(R.id.txtTotalPedido)
        txtResumen = findViewById(R.id.txtResumenPedido)
        txtUnidades = findViewById(R.id.txtUnidadesPedido)
        txtVacio = findViewById(R.id.txtVacioPedidos)

        findViewById<TextView>(R.id.txtFechaPedido).text =
            Fechas.fechaHora(System.currentTimeMillis())

        Navegacion.configurar(
            this,
            findViewById<BottomNavigationView>(R.id.navPrincipal),
            R.id.nav_pedidos
        )

        adapter = PedidosAdapter { producto, nuevaCantidad ->
            if (nuevaCantidad <= 0) {
                seleccionados.remove(producto.id)
            } else {
                seleccionados[producto.id] = nuevaCantidad
            }

            adapter.actualizar(productosMostrados, seleccionados)
            actualizarTotal()
        }

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        viewModel.productos.observe(this) { productos ->
            todosLosProductos = productos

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

        buscador.addTextChangedListener(SimpleTextWatcher { actualizarLista() })

        btnFinalizar.setOnClickListener { finalizarPedido() }
    }

    private fun actualizarLista() {
        val texto = buscador.text.toString().trim()

        productosMostrados = todosLosProductos.filter {
            it.nombre.contains(texto, ignoreCase = true)
        }

        adapter.actualizar(productosMostrados, seleccionados)

        txtVacio.visibility =
            if (productosMostrados.isEmpty()) View.VISIBLE else View.GONE

        txtVacio.text = if (todosLosProductos.isEmpty()) {
            "No hay productos en el inventario."
        } else {
            "No se encontraron productos."
        }
    }

    private fun actualizarTotal() {
        val total = todosLosProductos.sumOf { producto ->
            producto.precio * (seleccionados[producto.id] ?: 0)
        }

        val unidades = seleccionados.values.sum()

        txtTotal.text = Formato.dinero(total)
        txtResumen.text = "${seleccionados.size} productos"
        txtUnidades.text = "$unidades unidades"
    }

    private fun finalizarPedido() {
        if (seleccionados.isEmpty()) {
            Toast.makeText(this, "Agrega productos al pedido", Toast.LENGTH_SHORT).show()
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
                    "Total: ${Formato.dinero(total)}\n\n¿Confirmar esta venta?"
            )
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Confirmar") { _, _ ->
                val pedido = Pedido(total = total)

                viewModel.registrarPedido(pedido, detalles) { resultado ->
                    resultado.onSuccess {
                        seleccionados.clear()
                        Toast.makeText(
                            this,
                            "Venta registrada correctamente",
                            Toast.LENGTH_LONG
                        ).show()
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    }.onFailure { error ->
                        Toast.makeText(
                            this,
                            error.message ?: "Error al registrar la venta",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
            .show()
    }
}
