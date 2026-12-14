package com.example.miappLibreria

import com.google.firebase.Timestamp

data class Mensaje(
    val id: String = "",
    val autorUid: String = "",
    val texto: String = "",
    val fecha: Timestamp? = null
)