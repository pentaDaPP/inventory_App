package com.example.myapp.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp.R
import com.example.myapp.data.model.Producto
import com.example.myapp.util.Formato

class ProductoAdapter(
    private val alEditar: (Producto) -> Unit,
    private val alEliminar: (Producto) -> Unit
) : RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder>() {

    private var lista: List<Producto> = emptyList()

    class ProductoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val inicial: TextView = view.findViewById(R.id.txtInicial)
        val nombre: TextView = view.findViewById(R.id.txtNombre)
        val precio: TextView = view.findViewById(R.id.txtPrecio)
        val chip: TextView = view.findViewById(R.id.txtChipStock)
        val editar: ImageButton = view.findViewById(R.id.btnEditar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto, parent, false)
        return ProductoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
        val producto = lista[position]

        holder.inicial.text = iniciales(producto.nombre)
        holder.nombre.text = producto.nombre
        holder.precio.text = "${Formato.dinero(producto.precio)} · " +
            "Total ${Formato.dinero(producto.precioTotal)}"

        val contexto = holder.itemView.context

        when {
            producto.cantidad <= 0 -> {
                holder.chip.text = contexto.getString(R.string.agotado)
                holder.chip.setTextColor(ContextCompat.getColor(contexto, R.color.stock_out))
                holder.chip.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(contexto, R.color.chip_out_bg)
                )
            }

            producto.cantidad <= 5 -> {
                holder.chip.text = "${producto.cantidad} u."
                holder.chip.setTextColor(ContextCompat.getColor(contexto, R.color.stock_low))
                holder.chip.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(contexto, R.color.chip_low_bg)
                )
            }

            else -> {
                holder.chip.text = "${producto.cantidad} u."
                holder.chip.setTextColor(ContextCompat.getColor(contexto, R.color.stock_ok))
                holder.chip.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(contexto, R.color.chip_ok_bg)
                )
            }
        }

        holder.editar.setOnClickListener { alEditar(producto) }
        holder.itemView.setOnClickListener { alEditar(producto) }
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

    private fun iniciales(nombre: String): String {
        val unidades = setOf("kg", "g", "l", "ml", "u", "un", "und", "lb", "oz")

        return nombre.trim().split(" ")
            .filter { palabra ->
                palabra.any { it.isLetter() } &&
                    palabra.lowercase() !in unidades
            }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "?" }
    }
}
