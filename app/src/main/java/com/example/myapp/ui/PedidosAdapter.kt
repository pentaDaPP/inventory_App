package com.example.myapp.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp.R
import com.example.myapp.data.model.Producto
import com.example.myapp.util.Formato

class PedidosAdapter(
    private val cambiarCantidad: (Producto, Int) -> Unit
) : RecyclerView.Adapter<PedidosAdapter.PedidoHolder>() {

    private var productos = emptyList<Producto>()
    private var cantidades = emptyMap<Int, Int>()

    class PedidoHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nombre: TextView = view.findViewById(R.id.txtNombrePedido)
        val detalle: TextView = view.findViewById(R.id.txtDetallePedido)
        val subtotal: TextView = view.findViewById(R.id.txtSubtotalPedido)
        val agotado: TextView = view.findViewById(R.id.txtAgotado)
        val grupo: View = view.findViewById(R.id.grupoStepper)
        val cantidad: TextView = view.findViewById(R.id.txtCantidadPedido)
        val menos: TextView = view.findViewById(R.id.btnMenos)
        val mas: TextView = view.findViewById(R.id.btnMas)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PedidoHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pedido, parent, false)
        return PedidoHolder(view)
    }

    override fun onBindViewHolder(holder: PedidoHolder, position: Int) {
        val producto = productos[position]
        val cantidad = cantidades[producto.id] ?: 0

        holder.nombre.text = producto.nombre
        holder.detalle.text = "${Formato.dinero(producto.precio)} · " +
            "Disponible ${producto.cantidad}"

        holder.cantidad.text = cantidad.toString()
        holder.subtotal.text = "Subtotal ${Formato.dinero(producto.precio * cantidad)}"
        holder.subtotal.visibility = if (cantidad > 0) View.VISIBLE else View.GONE

        val sinStock = producto.cantidad <= 0
        holder.agotado.visibility = if (sinStock) View.VISIBLE else View.GONE
        holder.grupo.visibility = if (sinStock) View.GONE else View.VISIBLE

        holder.mas.alpha = if (cantidad >= producto.cantidad) 0.35f else 1f

        holder.menos.setOnClickListener {
            if (cantidad > 0) cambiarCantidad(producto, cantidad - 1)
        }

        holder.mas.setOnClickListener {
            if (cantidad < producto.cantidad) cambiarCantidad(producto, cantidad + 1)
        }
    }

    override fun getItemCount(): Int = productos.size

    fun actualizar(nuevaLista: List<Producto>, nuevasCantidades: Map<Int, Int>) {
        productos = nuevaLista
        cantidades = nuevasCantidades.toMap()
        notifyDataSetChanged()
    }
}
