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
import com.example.myapp.util.Fechas
import com.example.myapp.util.Formato
import com.example.myapp.viewmodel.ProductoViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton

class MainActivity : AppCompatActivity() {

    private val viewModel: ProductoViewModel by viewModels()
    private lateinit var adapter: ProductoAdapter
    private lateinit var txtVacio: TextView
    private lateinit var estadoVacio: View
    private lateinit var recycler: RecyclerView

    private lateinit var txtProductos: TextView
    private lateinit var txtUnidades: TextView
    private lateinit var txtValor: TextView

    private var todosLosProductos: List<Producto> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recycler = findViewById(R.id.recyclerProductos)
        val edtBuscar = findViewById<EditText>(R.id.edtBuscar)
        val fabAgregar = findViewById<ExtendedFloatingActionButton>(R.id.fabAgregar)

        txtVacio = findViewById(R.id.txtVacio)
        estadoVacio = findViewById(R.id.estadoVacio)
        txtProductos = findViewById(R.id.txtProductos)
        txtUnidades = findViewById(R.id.txtUnidades)
        txtValor = findViewById(R.id.txtValor)

        findViewById<TextView>(R.id.txtSubtitulo).text =
            Fechas.fechaLarga(System.currentTimeMillis())

        findViewById<View>(R.id.btnInformacion).setOnClickListener {
            mostrarInformacion()
        }

        Navegacion.configurar(
            this,
            findViewById<BottomNavigationView>(R.id.navPrincipal),
            R.id.nav_inventario
        )

        adapter = ProductoAdapter(
            alEditar = { producto ->
                startActivity(
                    Intent(this, AddEditProductActivity::class.java)
                        .putExtra(AddEditProductActivity.EXTRA_ID, producto.id)
                )
            },
            alEliminar = { producto -> confirmarEliminacion(producto) }
        )

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        viewModel.productos.observe(this) { lista ->
            todosLosProductos = lista
            filtrar(edtBuscar.text.toString())
        }

        edtBuscar.addTextChangedListener(SimpleTextWatcher { filtrar(it) })

        fabAgregar.setOnClickListener {
            startActivity(Intent(this, AddEditProductActivity::class.java))
        }
    }

    private fun filtrar(texto: String) {
        val filtrados = todosLosProductos.filter {
            it.nombre.contains(texto.trim(), ignoreCase = true)
        }

        adapter.actualizar(filtrados)

        txtVacio.visibility = if (filtrados.isEmpty()) View.VISIBLE else View.GONE
        estadoVacio.visibility = if (filtrados.isEmpty()) View.VISIBLE else View.GONE

        txtVacio.text = if (
            todosLosProductos.isNotEmpty() && filtrados.isEmpty()
        ) {
            "No se encontraron productos."
        } else {
            getString(R.string.empty_inventory)
        }

        txtProductos.text = Formato.unidades(todosLosProductos.size)
        txtUnidades.text = Formato.unidades(todosLosProductos.sumOf { it.cantidad })
        txtValor.text = Formato.dinero(todosLosProductos.sumOf { it.precioTotal })
    }

    private fun mostrarInformacion() {
        val unidades = todosLosProductos.sumOf { it.cantidad }
        val valor = todosLosProductos.sumOf { it.precioTotal }
        val agotados = todosLosProductos.count { it.cantidad <= 0 }
        val bajos = todosLosProductos.count { it.cantidad in 1..5 }

        AlertDialog.Builder(this)
            .setTitle("Resumen del inventario")
            .setMessage(
                "Productos: ${todosLosProductos.size}\n" +
                    "Unidades en existencia: $unidades\n" +
                    "Valor del inventario: ${Formato.dinero(valor)}\n\n" +
                    "Agotados: $agotados\n" +
                    "Por agotarse (5 o menos): $bajos\n\n" +
                    "Toca un producto para editarlo. Mantén pulsado para eliminarlo."
            )
            .setPositiveButton("Cerrar", null)
            .show()
    }

    private fun confirmarEliminacion(producto: Producto) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar producto")
            .setMessage("¿Quieres eliminar «${producto.nombre}»?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.eliminar(producto)
                Toast.makeText(this, "Producto eliminado", Toast.LENGTH_SHORT).show()
            }
            .show()
    }
}
