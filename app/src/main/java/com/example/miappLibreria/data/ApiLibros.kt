package com.example.miappLibreria.data

import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Path

interface ApiLibros {

    @GET("search.json")
    suspend fun buscarLibros(
        @Query("title") titulo: String,
        @Query("limit") limite: Int = 20
    ): RespuestaLibros

    @GET("works/{id}.json")
    suspend fun obtenerDetalle(
        @Path("id") id: String
    ): DetalleLibroOnline
}