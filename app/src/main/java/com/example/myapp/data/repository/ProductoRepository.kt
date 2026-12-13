package com.example.myapp.data.repository

import com.example.myapp.data.dao.ProductoDao
import com.example.myapp.data.model.Producto
import com.example.myapp.data.model.Pedido
import com.example.myapp.data.model.DetallePedido

class ProductoRepository(private val dao: ProductoDao) {

    val productos = dao.observarTodos()
    val pedidos = dao.observarPedidos()

    suspend fun insertar(producto: Producto) =
        dao.insertar(producto)

    suspend fun actualizar(producto: Producto) =
        dao.actualizar(producto)

    suspend fun eliminar(producto: Producto) =
        dao.eliminar(producto)

    suspend fun registrarPedido(
        pedido: Pedido,
        detalles: List<DetallePedido>
    ): Long = dao.registrarPedido(pedido, detalles)

    suspend fun obtenerDetalles(id: Int) =
        dao.obtenerDetalles(id)

    suspend fun eliminarPedido(id: Int) =
        dao.eliminarPedido(id)

    suspend fun eliminarHistorial() =
        dao.eliminarTodoElHistorial()
}
