
package com.example.myapp.ui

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

class PedidosAdapter(
    private val cambiarCantidad: (Producto, Int) -> Unit
) : RecyclerView.Adapter<PedidosAdapter.PedidoHolder>() {

    private var productos = emptyList<Producto>()
    private var cantidades = emptyMap<Int, Int>()

    class PedidoHolder(view: View) : RecyclerView.ViewHolder(view) {

        val nombre: TextView = view.findViewById(R.id.txtNombrePedido)
        val existencia: TextView = view.findViewById(R.id.txtExistenciaPedido)
        val precio: TextView = view.findViewById(R.id.txtPrecioPedido)
        val cantidad: TextView = view.findViewById(R.id.txtCantidadPedido)
        val subtotal: TextView = view.findViewById(R.id.txtSubtotalPedido)

        val menos: MaterialButton = view.findViewById(R.id.btnMenos)
        val mas: MaterialButton = view.findViewById(R.id.btnMas)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PedidoHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pedido, parent, false)

        return PedidoHolder(view)
    }

    override fun onBindViewHolder(holder: PedidoHolder, position: Int) {

        val producto = productos[position]
        val cantidad = cantidades[producto.id] ?: 0

        val formato = NumberFormat.getCurrencyInstance(Locale.US)

        holder.nombre.text = producto.nombre
        holder.existencia.text = "Disponible: ${producto.cantidad}"
        holder.precio.text = "Precio: ${formato.format(producto.precio)}"

        holder.cantidad.text = cantidad.toString()

        holder.subtotal.text =
            "Subtotal: ${formato.format(producto.precio * cantidad)}"

        // Botón menos
        holder.menos.setOnClickListener {

            val cantidadActual = cantidades[producto.id] ?: 0

            if (cantidadActual > 0) {
                cambiarCantidad(producto, cantidadActual - 1)
            }
        }

        // Botón más
        holder.mas.setOnClickListener {

            val cantidadActual = cantidades[producto.id] ?: 0

            if (cantidadActual < producto.cantidad) {
                cambiarCantidad(producto, cantidadActual + 1)
            }
        }
    }

    override fun getItemCount(): Int = productos.size

    fun actualizar(
        nuevaLista: List<Producto>,
        nuevasCantidades: Map<Int, Int>
    ) {

        productos = nuevaLista
        cantidades = nuevasCantidades.toMap()

        notifyDataSetChanged()
    }
}
