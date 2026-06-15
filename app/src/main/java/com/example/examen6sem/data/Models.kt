package com.example.examen6sem.data

data class Categoria(
    val id: Int = 0,
    val nombre: String
)

data class Usuario(
    val id: Int = 0,
    val nombre: String,
    val correo: String,
    val telefono: String
)

data class Libro(
    val id: Int = 0,
    val titulo: String,
    val autor: String,
    val idCategoria: Int,
    val prestado: Int = 0, // 0: Disponible, 1: Prestado
    val idUsuarioPrestamo: Int? = null
)
