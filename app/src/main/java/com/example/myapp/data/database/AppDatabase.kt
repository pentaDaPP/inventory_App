package com.example.myapp.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.myapp.data.dao.ProductoDao
import com.example.myapp.data.model.DetallePedido
import com.example.myapp.data.model.Movimiento
import com.example.myapp.data.model.Pedido
import com.example.myapp.data.model.Producto

@Database(
    entities = [
        Producto::class,
        Pedido::class,
        DetallePedido::class,
        Movimiento::class
    ],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun productoDao(): ProductoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS pedidos (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        fecha INTEGER NOT NULL,
                        total REAL NOT NULL
                    )
                """)

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS detalles_pedido (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        pedidoId INTEGER NOT NULL,
                        productoId INTEGER NOT NULL,
                        nombreProducto TEXT NOT NULL,
                        cantidad INTEGER NOT NULL,
                        precioUnitario REAL NOT NULL,
                        subtotal REAL NOT NULL,
                        FOREIGN KEY(pedidoId) REFERENCES pedidos(id)
                        ON DELETE CASCADE
                    )
                """)

                db.execSQL("""
                    CREATE INDEX IF NOT EXISTS index_detalles_pedido_pedidoId
                    ON detalles_pedido(pedidoId)
                """)
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL("""
                    ALTER TABLE productos
                    ADD COLUMN activo INTEGER NOT NULL DEFAULT 1
                """)

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS movimientos (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        productoId INTEGER NOT NULL,
                        nombreProducto TEXT NOT NULL,
                        tipo TEXT NOT NULL,
                        cantidad INTEGER NOT NULL,
                        fecha INTEGER NOT NULL,
                        pedidoId INTEGER,
                        referencia TEXT
                    )
                """)

                db.execSQL("""
                    CREATE INDEX IF NOT EXISTS index_movimientos_productoId
                    ON movimientos(productoId)
                """)

                db.execSQL("""
                    CREATE INDEX IF NOT EXISTS index_movimientos_fecha
                    ON movimientos(fecha)
                """)

                db.execSQL("""
                    CREATE INDEX IF NOT EXISTS index_movimientos_pedidoId
                    ON movimientos(pedidoId)
                """)

                // Recupera las ventas ya registradas como salidas históricas.
                db.execSQL("""
                    INSERT INTO movimientos
                        (productoId, nombreProducto, tipo, cantidad, fecha, pedidoId, referencia)
                    SELECT d.productoId, d.nombreProducto, 'SALIDA', d.cantidad,
                           p.fecha, p.id, 'Venta #' || p.id
                    FROM detalles_pedido d
                    INNER JOIN pedidos p ON p.id = d.pedidoId
                """)
            }
        }

        fun obtener(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "inventario_local.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
