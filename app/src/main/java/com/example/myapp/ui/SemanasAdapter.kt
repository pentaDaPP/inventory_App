package com.example.myapp.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp.R
import com.example.myapp.data.model.ResumenSemana
import com.example.myapp.util.Fechas
import com.example.myapp.util.Formato

class SemanasAdapter(
    private val alTocar: (ResumenSemana) -> Unit
) : RecyclerView.Adapter<SemanasAdapter.SemanaHolder>() {

    private var semanas: List<ResumenSemana> = emptyList()

    class SemanaHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tarjeta: View = view
        val titulo: TextView = view.findViewById(R.id.txtSemana)
        val rango: TextView = view.findViewById(R.id.txtRango)
        val actual: TextView = view.findViewById(R.id.txtActual)
        val entradas: TextView = view.findViewById(R.id.txtEntradasSemana)
        val salidas: TextView = view.findViewById(R.id.txtSalidasSemana)
        val existencia: TextView = view.findViewById(R.id.txtExistenciaSemana)
        val flecha: ImageView = view.findViewById(R.id.imgFlecha)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SemanaHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_semana, parent, false)
        return SemanaHolder(view)
    }

    override fun onBindViewHolder(holder: SemanaHolder, position: Int) {
        val semana = semanas[position]
        val esActual = semana.inicio == Fechas.inicioSemana(System.currentTimeMillis())

        holder.tarjeta.setBackgroundResource(
            if (esActual) R.drawable.bg_card_actual else R.drawable.bg_card
        )

        holder.titulo.text = "Semana ${semana.numero}"
        holder.rango.text = Fechas.rangoSemana(semana.inicio)
        holder.actual.visibility = if (esActual) View.VISIBLE else View.GONE

        holder.entradas.text = "+${Formato.unidades(semana.entradas)}"
        holder.salidas.text = "−${Formato.unidades(semana.salidas)}"
        holder.existencia.text = Formato.unidades(semana.existencia)

        holder.tarjeta.setOnClickListener { alTocar(semana) }
    }

    override fun getItemCount(): Int = semanas.size

    fun actualizar(nuevaLista: List<ResumenSemana>) {
        semanas = nuevaLista
        notifyDataSetChanged()
    }
}
