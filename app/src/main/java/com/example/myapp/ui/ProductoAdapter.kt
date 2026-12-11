package com.example.myapp.ui

import android.icu.number.Precision
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp.R
import com.example.myapp.data.model.Producto
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale

class ProductoAdapter(
    private val alEditar: (Producto) -> Unit,
    private val alEliminar: (Producto) -> Unit
) : RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder>() {

    private var lista: List<Producto> = emptyList()

    class ProductoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nombre: TextView = view.findViewById(R.id.txtNombre)
        val cantidad: TextView = view.findViewById(R.id.txtCantidad)
        val precio: TextView = view.findViewById(R.id.txtPrecio)
        val precioTotal: TextView = view.findViewById(R.id.txtPrecioTotal)
        val editar: MaterialButton = view.findViewById(R.id.btnEditar)
        
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto, parent, false)
        return ProductoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
        val producto = lista[position]
        val total= producto.precioTotal 
        holder.nombre.text = producto.nombre
        holder.cantidad.text = "Existencia: ${producto.cantidad}"
        holder.precio.text = "Precio: ${NumberFormat.getCurrencyInstance(Locale.US).format(producto.precio)}"
        holder.precioTotal.text = "Total : %.2f" .format(total)
        
        
        holder.editar.setOnClickListener { alEditar(producto) }
        holder.itemView.setOnLongClickListener {
            alEliminar(producto)
            true
        }
    }

    override fun getItemCount(): Int = lista.size

    fun actualizar(nuevaLista: List<Producto>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }
}
