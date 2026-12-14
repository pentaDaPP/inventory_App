package com.example.myapp.data.repository

import com.example.myapp.data.dao.ProductoDao
import com.example.myapp.data.model.DetallePedido
import com.example.myapp.data.model.FilaSemana
import com.example.myapp.data.model.Movimiento
import com.example.myapp.data.model.Pedido
import com.example.myapp.data.model.Producto
import com.example.myapp.data.model.ResumenSemana
import com.example.myapp.data.model.TipoMovimiento
import com.example.myapp.util.Fechas

class ProductoRepository(private val dao: ProductoDao) {

    val productos = dao.observarTodos()
    val pedidos = dao.observarPedidos()

    suspend fun crear(producto: Producto) = dao.crearProducto(producto)

    suspend fun guardar(anterior: Producto, nuevo: Producto) =
        dao.guardarProducto(anterior, nuevo)

    suspend fun eliminar(producto: Producto) = dao.desactivar(producto.id)

    suspend fun registrarPedido(
        pedido: Pedido,
        detalles: List<DetallePedido>
    ): Long = dao.registrarPedido(pedido, detalles)

    suspend fun obtenerDetalles(id: Int) = dao.obtenerDetalles(id)

    suspend fun eliminarPedido(id: Int) = dao.eliminarPedidoConReposicion(id)

    suspend fun eliminarHistorial() = dao.eliminarHistorial()

    // ---------------- Cierre semanal ----------------

    /** Devuelve las últimas [cantidad] semanas, de la actual hacia atrás. */
    suspend fun resumenes(cantidad: Int): List<ResumenSemana> {
        val productos = dao.listarTodos()
        val movimientos = dao.todosLosMovimientos()
        val semanaActual = Fechas.inicioSemana(System.currentTimeMillis())

        return (0 until cantidad).map { atras ->
            construir(
                inicio = Fechas.sumarDias(semanaActual, -7 * atras),
                productos = productos,
                movimientos = movimientos
            )
        }
    }

    suspend fun resumenSemana(inicio: Long): ResumenSemana = construir(
        inicio = Fechas.inicioSemana(inicio),
        productos = dao.listarTodos(),
        movimientos = dao.todosLosMovimientos()
    )

    private fun construir(
        inicio: Long,
        productos: List<Producto>,
        movimientos: List<Movimiento>
    ): ResumenSemana {

        val fin = Fechas.sumarDias(inicio, 7)
        val esSemanaActual =
            inicio == Fechas.inicioSemana(System.currentTimeMillis())

        val nombres = LinkedHashMap<Int, String>()
        val entradas = HashMap<Int, Int>()
        val salidas = HashMap<Int, Int>()

        movimientos.forEach { movimiento ->
            if (movimiento.fecha in inicio until fin) {
                nombres.putIfAbsent(movimiento.productoId, movimiento.nombreProducto)

                when (movimiento.tipo) {
                    TipoMovimiento.ENTRADA ->
                        entradas[movimiento.productoId] =
                            (entradas[movimiento.productoId] ?: 0) + movimiento.cantidad

                    TipoMovimiento.SALIDA ->
                        salidas[movimiento.productoId] =
                            (salidas[movimiento.productoId] ?: 0) + movimiento.cantidad
                }
            }
        }

        // Todos los productos activos aparecen, aunque no hayan tenido movimiento.
        productos.filter { it.activo == 1 }.forEach { producto ->
            nombres.putIfAbsent(producto.id, producto.nombre)
        }

        val filas = nombres.map { (productoId, nombre) ->
            val producto = productos.firstOrNull { it.id == productoId }

            // Existencia al cerrar la semana = existencia actual menos
            // lo que se movió después de esa semana.
            val netoPosterior = movimientos.asSequence()
                .filter { it.productoId == productoId && it.fecha >= fin }
                .sumOf { movimiento ->
                    if (movimiento.tipo == TipoMovimiento.ENTRADA) {
                        movimiento.cantidad
                    } else {
                        -movimiento.cantidad
                    }
                }

            val existencia = ((producto?.cantidad ?: 0) - netoPosterior)
                .coerceAtLeast(0)

            FilaSemana(
                productoId = productoId,
                nombre = nombre,
                entradas = entradas[productoId] ?: 0,
                salidas = salidas[productoId] ?: 0,
                existencia = existencia
            )
        }
            .filter { fila ->
                // En semanas pasadas solo interesan los productos que
                // tuvieron movimiento o que aún tenían existencias.
                esSemanaActual ||
                    fila.entradas > 0 ||
                    fila.salidas > 0 ||
                    fila.existencia > 0
            }
            .sortedBy { it.nombre.lowercase() }

        return ResumenSemana(
            inicio = inicio,
            fin = fin,
            numero = Fechas.numeroSemana(inicio),
            filas = filas,
            entradas = filas.sumOf { it.entradas },
            salidas = filas.sumOf { it.salidas },
            existencia = filas.sumOf { it.existencia }
        )
    }
}
