package com.example.myapp.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.myapp.data.dao.ProductoDao
import com.example.myapp.data.model.Producto
import com.example.myapp.data.model.Pedido
import com.example.myapp.data.model.DetallePedido

@Database(
    entities = [
        Producto::class,
        Pedido::class,
        DetallePedido::class
    ],
    version = 2,
    exportSchema = false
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

        fun obtener(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "inventario_local.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}