package com.example.miappLibreria.data

import com.google.gson.JsonElement

data class DetalleLibroOnline(
    val description: JsonElement?,
    val subjects: List<String>?,
    val covers: List<Int>?
)