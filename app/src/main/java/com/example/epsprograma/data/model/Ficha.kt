package com.example.epsprograma.data.model

data class Ficha(
    val nombre_inspector: String,
    val id_inspector: Int,
    val DNI_inspector: String,
    val firma_inspector: String,
    val id_eps: Int,
    val esCorrecto: Boolean
)