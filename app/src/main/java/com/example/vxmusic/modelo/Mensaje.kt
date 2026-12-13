package com.example.vxmusic.modelo

data class Mensaje(
    val id: String = "",
    val emisorUid: String = "",
    val receptorUid: String = "",
    val texto: String = "",
    val fecha: Long = 0L
)