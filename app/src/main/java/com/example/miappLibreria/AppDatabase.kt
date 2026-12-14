package com.example.miappLibreria

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

//Con @Database consigo indicar que esta clase es la base de datos y que utiliza la clase Libro
@Database(
    entities = [Libro::class, LibroOnlineGuardado::class],
    version = 6
)
abstract class AppDatabase : RoomDatabase(){

    //Con abstract fun logro que se pueda acceder a las operacioones dentro de la clase LibroDao
    //para utilizarlas en la base de datos
    abstract fun libroDao(): LibroDao

    abstract fun libroOnlineDao(): LibroOnlineDao

    companion object{

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS libros_online (
                key TEXT NOT NULL,
                titulo TEXT NOT NULL,
                autores TEXT NOT NULL,
                anioPublicacion INTEGER,
                PRIMARY KEY(key)
            )
            """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE libros_online ADD COLUMN descripcion TEXT"
                )
                db.execSQL(
                    "ALTER TABLE libros_online ADD COLUMN portadaId INTEGER"
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE libros_online ADD COLUMN favorito INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        //Guarda una sola instancia de la base de datos para reutilizarla
        @Volatile
        private var INSTANCE: AppDatabase? = null

        //Aquí se obtiene la base de datos o se crea si todavía no existe
        fun obtener(context: Context): AppDatabase{
            return INSTANCE ?: synchronized(this){
                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "biblioteca"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    //versión 6 añade userId: se recrea la BD local (se pierden libros antiguos de prueba)
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instancia
                instancia
            }
        }
    }
}
