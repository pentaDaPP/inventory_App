package com.example.myapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.data.database.AppDatabase
import com.example.myapp.data.model.*
import com.example.myapp.data.repository.ProductoRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProductoViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = ProductoRepository(
        AppDatabase.obtener(application).productoDao()
    )

    val productos = repository.productos
    val pedidos = repository.pedidos

    fun insertar(producto: Producto) = viewModelScope.launch {
        repository.insertar(producto)
    }

    fun actualizar(producto: Producto) = viewModelScope.launch {
        repository.actualizar(producto)
    }

    fun eliminar(producto: Producto) = viewModelScope.launch {
        repository.eliminar(producto)
    }

    fun registrarPedido(
        pedido: Pedido,
        detalles: List<DetallePedido>,
        resultado: (Result<Long>) -> Unit
    ) {
        viewModelScope.launch {
            val resultadoVenta = withContext(Dispatchers.IO) {
                runCatching {
                    repository.registrarPedido(pedido, detalles)
                }
            }
            resultado(resultadoVenta)
        }
    }

    fun eliminarPedido(id: Int) = viewModelScope.launch {
        repository.eliminarPedido(id)
    }

    fun eliminarHistorial() = viewModelScope.launch {
        repository.eliminarHistorial()
    }

    suspend fun obtenerDetalles(id: Int) =
        withContext(Dispatchers.IO) {
            repository.obtenerDetalles(id)
        }
}
