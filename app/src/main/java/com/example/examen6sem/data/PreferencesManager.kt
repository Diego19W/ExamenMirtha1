package com.example.examen6sem.data

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("BibliotecaPrefs", Context.MODE_PRIVATE)

    companion object {
        const val PREF_TEMA_OSCURO = "preferencia_tema_oscuro"
        const val PREF_VISTA_LIBROS = "preferencia_vista_libros"
        const val CONTADOR_LIBROS_PRESTADOS = "contador_libros_prestados"
        
        const val VISTA_LISTA = "LISTA"
        const val VISTA_GRID = "GRID"
    }

    var isDarkMode: Boolean
        get() = prefs.getBoolean(PREF_TEMA_OSCURO, false)
        set(value) = prefs.edit().putBoolean(PREF_TEMA_OSCURO, value).apply()

    var vistaLibros: String
        get() = prefs.getString(PREF_VISTA_LIBROS, VISTA_GRID) ?: VISTA_GRID
        set(value) = prefs.edit().putString(PREF_VISTA_LIBROS, value).apply()

    var contadorPrestados: Int
        get() = prefs.getInt(CONTADOR_LIBROS_PRESTADOS, 0)
        set(value) = prefs.edit().putInt(CONTADOR_LIBROS_PRESTADOS, value).apply()

    fun incrementarContador() {
        contadorPrestados += 1
    }

    fun decrementarContador() {
        if (contadorPrestados > 0) {
            contadorPrestados -= 1
        }
    }
}
