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
import com.example.myapp.data.model.Producto
import com.example.myapp.viewmodel.ProductoViewModel
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    private val viewModel: ProductoViewModel by viewModels()
    private lateinit var adapter: ProductoAdapter
    private lateinit var txtVacio: TextView
    private lateinit var txtResumen: TextView

    private var todosLosProductos: List<Producto> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recycler = findViewById<RecyclerView>(R.id.recyclerProductos)
        val btnAgregar = findViewById<MaterialButton>(R.id.btnAgregar)
        val edtBuscar = findViewById<EditText>(R.id.edtBuscar)

        txtVacio = findViewById(R.id.txtVacio)
        txtResumen = findViewById(R.id.txtResumen)

        findViewById<MaterialButton>(R.id.btnPedidos)
            .setOnClickListener {
                startActivity(Intent(this, PedidosActivity::class.java))
            }

        findViewById<MaterialButton>(R.id.btnHistorial)
            .setOnClickListener {
                startActivity(Intent(this, HistorialActivity::class.java))
            }

        findViewById<MaterialButton>(R.id.btnInventario)
            .setOnClickListener {
                recycler.scrollToPosition(0)
            }

        adapter = ProductoAdapter(
            alEditar = { producto ->
                startActivity(
                    Intent(this, AddEditProductActivity::class.java)
                        .putExtra(
                            AddEditProductActivity.EXTRA_ID,
                            producto.id
                        )
                )
            },
            alEliminar = { producto ->
                confirmarEliminacion(producto)
            }
        )

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        viewModel.productos.observe(this) { lista ->
            todosLosProductos = lista
            filtrar(edtBuscar.text.toString())
        }

        edtBuscar.addTextChangedListener(
            SimpleTextWatcher { filtrar(it) }
        )

        btnAgregar.setOnClickListener {
            startActivity(
                Intent(this, AddEditProductActivity::class.java)
            )
        }
    }

    private fun filtrar(texto: String) {
        val filtrados = todosLosProductos.filter {
            it.nombre.contains(texto.trim(), ignoreCase = true)
        }

        adapter.actualizar(filtrados)

        txtVacio.visibility =
            if (filtrados.isEmpty()) View.VISIBLE else View.GONE

        txtResumen.text =
            "${todosLosProductos.size} productos · " +
            "${todosLosProductos.sumOf { it.cantidad }} unidades"

        txtVacio.text = if (
            todosLosProductos.isNotEmpty() && filtrados.isEmpty()
        ) {
            "No se encontraron productos."
        } else {
            getString(R.string.empty_inventory)
        }
    }

    private fun confirmarEliminacion(producto: Producto) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar producto")
            .setMessage("¿Quieres eliminar «${producto.nombre}»?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.eliminar(producto)
                Toast.makeText(
                    this,
                    "Producto eliminado",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .show()
    }
}
