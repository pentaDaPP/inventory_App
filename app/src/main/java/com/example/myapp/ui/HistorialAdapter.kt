package com.example.myapp.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp.R
import com.example.myapp.data.model.Pedido
import com.example.myapp.util.Fechas
import com.example.myapp.util.Formato
import com.google.android.material.button.MaterialButton

class HistorialAdapter(
    private val alVerDetalles: (Pedido) -> Unit,
    private val alEliminar: (Pedido) -> Unit
) : RecyclerView.Adapter<HistorialAdapter.VentaHolder>() {

    private var pedidos: List<Pedido> = emptyList()

    class VentaHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titulo: TextView = view.findViewById(R.id.txtPedido)
        val total: TextView = view.findViewById(R.id.txtTotalVenta)
        val fecha: TextView = view.findViewById(R.id.txtFechaVenta)
        val ver: MaterialButton = view.findViewById(R.id.btnVerProductos)
        val eliminar: ImageButton = view.findViewById(R.id.btnEliminarVenta)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VentaHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_venta, parent, false)
        return VentaHolder(view)
    }

    override fun onBindViewHolder(holder: VentaHolder, position: Int) {
        val pedido = pedidos[position]

        holder.titulo.text = "Venta #${pedido.id}"
        holder.total.text = Formato.dinero(pedido.total)
        holder.fecha.text = Fechas.fechaHora(pedido.fecha)

        holder.ver.setOnClickListener { alVerDetalles(pedido) }
        holder.eliminar.setOnClickListener { alEliminar(pedido) }
        holder.itemView.setOnClickListener { alVerDetalles(pedido) }
    }

    override fun getItemCount(): Int = pedidos.size

    fun actualizar(nuevaLista: List<Pedido>) {
        pedidos = nuevaLista
        notifyDataSetChanged()
    }
}
