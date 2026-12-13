package com.example.myapp.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.myapp.data.model.Producto
import com.example.myapp.data.model.Pedido
import com.example.myapp.data.model.DetallePedido

@Dao
interface ProductoDao {

    @Insert
    suspend fun insertar(producto: Producto)

    @Update
    suspend fun actualizar(producto: Producto)

    @Delete
    suspend fun eliminar(producto: Producto)

    @Query("SELECT * FROM productos ORDER BY nombre COLLATE NOCASE ASC")
    fun observarTodos(): LiveData<List<Producto>>

    @Query("SELECT * FROM productos WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Producto?

    @Insert
    suspend fun insertarPedido(pedido: Pedido): Long

    @Insert
    suspend fun insertarDetalles(detalles: List<DetallePedido>)

    @Query("SELECT * FROM pedidos ORDER BY fecha DESC")
    fun observarPedidos(): LiveData<List<Pedido>>

    @Query("SELECT * FROM detalles_pedido WHERE pedidoId = :pedidoId")
    suspend fun obtenerDetalles(pedidoId: Int): List<DetallePedido>

    @Query("DELETE FROM pedidos WHERE id = :id")
    suspend fun eliminarPedido(id: Int)

    @Query("DELETE FROM pedidos")
    suspend fun eliminarTodoElHistorial()

    @Transaction
    suspend fun registrarPedido(
        pedido: Pedido,
        detalles: List<DetallePedido>
    ): Long {

        require(detalles.isNotEmpty()) {
            "El pedido está vacío"
        }

        detalles.forEach { detalle ->
            require(detalle.cantidad > 0) {
                "Cantidad inválida"
            }

            val producto = obtenerPorId(detalle.productoId)
                ?: throw IllegalStateException(
                    "El producto ${detalle.nombreProducto} ya no existe"
                )

            require(producto.cantidad >= detalle.cantidad) {
                "Existencias insuficientes de ${producto.nombre}"
            }
        }

        val pedidoId = insertarPedido(pedido)

        detalles.forEach { detalle ->
            val producto = obtenerPorId(detalle.productoId)
                ?: throw IllegalStateException("Producto no encontrado")

            actualizar(
                producto.copy(
                    cantidad = producto.cantidad - detalle.cantidad,
                    precioTotal = (producto.cantidad - detalle.cantidad) *
                        producto.precio
                )
            )
        }

        insertarDetalles(
            detalles.map { it.copy(pedidoId = pedidoId.toInt()) }
        )

        return pedidoId
    }
}
