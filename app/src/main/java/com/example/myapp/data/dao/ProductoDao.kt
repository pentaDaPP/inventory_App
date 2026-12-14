package com.example.myapp.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.myapp.data.model.DetallePedido
import com.example.myapp.data.model.Movimiento
import com.example.myapp.data.model.Pedido
import com.example.myapp.data.model.Producto
import com.example.myapp.data.model.TipoMovimiento
import kotlin.math.abs

@Dao
interface ProductoDao {

    // ---------------- Productos ----------------

    @Insert
    suspend fun insertar(producto: Producto): Long

    @Update
    suspend fun actualizar(producto: Producto)

    @Query("UPDATE productos SET activo = 0 WHERE id = :id")
    suspend fun desactivar(id: Int)

    @Query("SELECT * FROM productos WHERE activo = 1 ORDER BY nombre COLLATE NOCASE ASC")
    fun observarTodos(): LiveData<List<Producto>>

    @Query("SELECT * FROM productos WHERE activo = 1")
    suspend fun listarActivos(): List<Producto>

    @Query("SELECT * FROM productos")
    suspend fun listarTodos(): List<Producto>

    @Query("SELECT * FROM productos WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Producto?

    // ---------------- Movimientos ----------------

    @Insert
    suspend fun insertarMovimiento(movimiento: Movimiento): Long

    @Insert
    suspend fun insertarMovimientos(movimientos: List<Movimiento>)

    @Query("SELECT * FROM movimientos ORDER BY fecha DESC")
    suspend fun todosLosMovimientos(): List<Movimiento>

    @Query("DELETE FROM movimientos WHERE pedidoId = :pedidoId")
    suspend fun eliminarMovimientosDePedido(pedidoId: Int)

    @Query("DELETE FROM movimientos")
    suspend fun eliminarTodosLosMovimientos()

    // ---------------- Pedidos ----------------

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
    suspend fun eliminarTodosLosPedidos()

    // ---------------- Operaciones con reglas ----------------

    /** Crea el producto y registra su inventario inicial como entrada. */
    @Transaction
    suspend fun crearProducto(producto: Producto): Long {
        val id = insertar(producto).toInt()

        if (producto.cantidad > 0) {
            insertarMovimiento(
                Movimiento(
                    productoId = id,
                    nombreProducto = producto.nombre,
                    tipo = TipoMovimiento.ENTRADA,
                    cantidad = producto.cantidad,
                    referencia = "Inventario inicial"
                )
            )
        }

        return id.toLong()
    }

    /**
     * Actualiza el producto. Si cambia la existencia, la diferencia se
     * registra como entrada (subió) o salida (bajó) de la semana actual.
     */
    @Transaction
    suspend fun guardarProducto(anterior: Producto, nuevo: Producto) {
        actualizar(nuevo)

        val diferencia = nuevo.cantidad - anterior.cantidad

        if (diferencia != 0) {
            insertarMovimiento(
                Movimiento(
                    productoId = nuevo.id,
                    nombreProducto = nuevo.nombre,
                    tipo = if (diferencia > 0) {
                        TipoMovimiento.ENTRADA
                    } else {
                        TipoMovimiento.SALIDA
                    },
                    cantidad = abs(diferencia),
                    referencia = "Ajuste de inventario"
                )
            )
        }
    }

    /** Registra la venta, descuenta existencias y anota las salidas. */
    @Transaction
    suspend fun registrarPedido(
        pedido: Pedido,
        detalles: List<DetallePedido>
    ): Long {

        require(detalles.isNotEmpty()) { "El pedido está vacío" }

        detalles.forEach { detalle ->
            require(detalle.cantidad > 0) { "Cantidad inválida" }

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

        insertarDetalles(detalles.map { it.copy(pedidoId = pedidoId.toInt()) })

        insertarMovimientos(
            detalles.map {
                Movimiento(
                    productoId = it.productoId,
                    nombreProducto = it.nombreProducto,
                    tipo = TipoMovimiento.SALIDA,
                    cantidad = it.cantidad,
                    fecha = pedido.fecha,
                    pedidoId = pedidoId.toInt(),
                    referencia = "Venta #$pedidoId"
                )
            }
        )

        return pedidoId
    }

    /**
     * Elimina una venta y devuelve al inventario las unidades vendidas.
     * También borra sus movimientos para que la semana no la siga contando.
     */
    @Transaction
    suspend fun eliminarPedidoConReposicion(pedidoId: Int) {
        val detalles = obtenerDetalles(pedidoId)

        detalles.forEach { detalle ->
            val producto = obtenerPorId(detalle.productoId) ?: return@forEach

            actualizar(
                producto.copy(
                    cantidad = producto.cantidad + detalle.cantidad,
                    precioTotal = (producto.cantidad + detalle.cantidad) *
                        producto.precio
                )
            )
        }

        eliminarMovimientosDePedido(pedidoId)
        eliminarPedido(pedidoId)
    }

    /**
     * Borra todas las ventas y el registro de movimientos.
     * No devuelve unidades al inventario: es un borrado de historial.
     */
    @Transaction
    suspend fun eliminarHistorial() {
        eliminarTodosLosMovimientos()
        eliminarTodosLosPedidos()
    }
}
