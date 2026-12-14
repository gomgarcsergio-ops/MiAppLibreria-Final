package com.example.miappLibreria

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface LibroOnlineDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(libro: LibroOnlineGuardado)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(libros: List<LibroOnlineGuardado>)

    @Query("SELECT * FROM libros_online WHERE userId = :userId ORDER BY titulo ASC")
    suspend fun obtenerTodos(userId: String): List<LibroOnlineGuardado>

    @Query("SELECT * FROM libros_online WHERE userId = :userId AND titulo LIKE '%' || :titulo || '%' ORDER BY titulo ASC")
    suspend fun buscarPorTitulo(userId: String, titulo: String): List<LibroOnlineGuardado>

    @Query("SELECT * FROM libros_online WHERE userId = :userId AND `key` = :key LIMIT 1")
    suspend fun obtenerPorKey(userId: String, key: String): LibroOnlineGuardado?

    @Query("UPDATE libros_online SET favorito = :favorito WHERE userId = :userId AND `key` = :key")
    suspend fun cambiarFavorito(userId: String, key: String, favorito: Boolean)

    @Query("SELECT * FROM libros_online WHERE userId = :userId AND favorito = 1 ORDER BY titulo ASC")
    suspend fun obtenerFavoritos(userId: String): List<LibroOnlineGuardado>
}
