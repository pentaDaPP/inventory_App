package com.example.myapp.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductoTest {

    @Test
    fun elPrecioTotalSeCalculaConCantidadYPrecio() {
        val producto = Producto(
            nombre = "Café 500 g",
            cantidad = 4,
            precio = 12500.0
        )

        assertEquals(50000.0, producto.precioTotal, 0.001)
    }

    @Test
    fun unProductoSinExistenciasTienePrecioTotalCero() {
        val producto = Producto(
            nombre = "Producto agotado",
            cantidad = 0,
            precio = 9999.0
        )

        assertEquals(0.0, producto.precioTotal, 0.001)
    }

    @Test
    fun elPrecioTotalSePuedeRecalcularAlCopiar() {
        val original = Producto(
            id = 1,
            nombre = "Arroz 1 kg",
            cantidad = 10,
            precio = 4500.0
        )

        val actualizado = original.copy(
            cantidad = 7,
            precioTotal = 7 * original.precio
        )

        assertEquals(7, actualizado.cantidad)
        assertEquals(31500.0, actualizado.precioTotal, 0.001)
    }

    @Test
    fun unPedidoNuevoUsaLaFechaActual() {
        val antes = System.currentTimeMillis()
        val pedido = Pedido(total = 1000.0)
        val despues = System.currentTimeMillis()

        assertTrue(pedido.fecha in antes..despues)
        assertEquals(1000.0, pedido.total, 0.001)
    }
}
