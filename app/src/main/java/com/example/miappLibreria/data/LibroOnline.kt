package com.example.miappLibreria.data

import com.google.gson.annotations.SerializedName

data class LibroOnline(
    val key: String,
    val title: String,
    @SerializedName("author_name")
    val autores: List<String>?,
    @SerializedName("first_publish_year")
    val fechaPublicacion: Int?,
    @SerializedName("cover_i")
    val portadaId: Int?
)