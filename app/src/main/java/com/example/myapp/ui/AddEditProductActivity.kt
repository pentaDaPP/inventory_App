package com.example.myapp.ui

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.myapp.R
import com.example.myapp.data.model.Producto
import com.example.myapp.viewmodel.ProductoViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class AddEditProductActivity : AppCompatActivity() {
    private val viewModel: ProductoViewModel by viewModels()

    companion object {
        const val EXTRA_ID = "producto_id"
    }

    private var productoActual: Producto? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_product)

        val titulo = findViewById<TextView>(R.id.txtTitulo)
        val nombre = findViewById<TextInputEditText>(R.id.edtNombre)
        val cantidad = findViewById<TextInputEditText>(R.id.edtCantidad)
        val precio = findViewById<TextInputEditText>(R.id.edtPrecio)
        val guardar = findViewById<MaterialButton>(R.id.btnGuardar)
        val id = intent.getIntExtra(EXTRA_ID, -1)

        findViewById<android.view.View>(R.id.btnVolverProducto)
            .setOnClickListener { finish() }

        if (id != -1) {
            titulo.text = "Editar producto"
            guardar.text = getString(R.string.update)
            viewModel.productos.observe(this) { lista ->
                val producto = lista.firstOrNull { it.id == id } ?: return@observe
                productoActual = producto
                nombre.setText(producto.nombre)
                cantidad.setText(producto.cantidad.toString())
                precio.setText(producto.precio.toString())
            }
        }

        guardar.setOnClickListener {
            val nombreTexto = nombre.text?.toString()?.trim().orEmpty()
            val cantidadNumero = cantidad.text?.toString()?.toIntOrNull()
            val precioNumero = precio.text?.toString()?.replace(',', '.')?.toDoubleOrNull()

            when {
                nombreTexto.isBlank() -> nombre.error = "Escribe un nombre"
                cantidadNumero == null || cantidadNumero < 0 ->
                    cantidad.error = "Usa una cantidad válida"

                precioNumero == null || precioNumero < 0 ->
                    precio.error = "Usa un precio válido"

                else -> {
                    val anterior = productoActual
                    val producto = Producto(
                        id = anterior?.id ?: 0,
                        nombre = nombreTexto,
                        cantidad = cantidadNumero,
                        precio = precioNumero,
                        precioTotal = cantidadNumero * precioNumero,
                        activo = anterior?.activo ?: 1
                    )

                    if (anterior == null) {
                        viewModel.crear(producto)
                    } else {
                        viewModel.guardar(anterior, producto)
                    }

                    Toast.makeText(
                        this,
                        if (anterior == null) "Producto guardado" else "Producto actualizado",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                }
            }
        }
    }
}
