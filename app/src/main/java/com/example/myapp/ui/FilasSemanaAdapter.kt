package com.example.myapp.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp.R
import com.example.myapp.data.model.FilaSemana
import com.example.myapp.util.Formato
import com.google.android.material.color.MaterialColors

class FilasSemanaAdapter :
    RecyclerView.Adapter<FilasSemanaAdapter.FilaHolder>() {

    private var filas: List<FilaSemana> = emptyList()

    class FilaHolder(view: View) : RecyclerView.ViewHolder(view) {
        val producto: TextView = view.findViewById(R.id.txtProductoFila)
        val entro: TextView = view.findViewById(R.id.txtEntroFila)
        val vendio: TextView = view.findViewById(R.id.txtVendioFila)
        val existencia: TextView = view.findViewById(R.id.txtExistenciaFila)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilaHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_fila_semana, parent, false)
        return FilaHolder(view)
    }

    override fun onBindViewHolder(holder: FilaHolder, position: Int) {
        val fila = filas[position]
        val contexto = holder.itemView.context

        val mutado = MaterialColors.getColor(
            holder.itemView,
            com.google.android.material.R.attr.colorOnSurfaceVariant
        )

        holder.producto.text = fila.nombre

        holder.entro.text =
            if (fila.entradas > 0) "+${Formato.unidades(fila.entradas)}" else "—"
        holder.entro.setTextColor(
            if (fila.entradas > 0) ContextCompat.getColor(contexto, R.color.stock_ok)
            else mutado
        )

        holder.vendio.text =
            if (fila.salidas > 0) "−${Formato.unidades(fila.salidas)}" else "—"
        holder.vendio.setTextColor(
            if (fila.salidas > 0) ContextCompat.getColor(contexto, R.color.stock_out)
            else mutado
        )

        holder.existencia.text = Formato.unidades(fila.existencia)
        holder.existencia.setTextColor(
            when {
                fila.existencia <= 0 -> ContextCompat.getColor(contexto, R.color.stock_out)
                fila.existencia <= 5 -> ContextCompat.getColor(contexto, R.color.stock_low)
                else -> ContextCompat.getColor(contexto, R.color.stock_ok)
            }
        )
    }

    override fun getItemCount(): Int = filas.size

    fun actualizar(nuevaLista: List<FilaSemana>) {
        filas = nuevaLista
        notifyDataSetChanged()
    }
}
