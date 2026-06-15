package com.example.examen6sem

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.example.examen6sem.data.PreferencesManager
import com.example.examen6sem.ui.FragmentAdministracionUsuarios
import com.example.examen6sem.ui.FragmentAjustes
import com.example.examen6sem.ui.FragmentListaLibros

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        prefs = PreferencesManager(this)

        if (prefs.isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val nav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.nav_bar)
        nav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_libros -> { cambiarFragment(FragmentListaLibros()); true }
                R.id.nav_usuarios -> { cambiarFragment(FragmentAdministracionUsuarios()); true }
                R.id.nav_ajustes -> { cambiarFragment(FragmentAjustes()); true }
                else -> false
            }
        }

        if (savedInstanceState == null) {
            cambiarFragment(FragmentListaLibros())
        }
    }

    fun cambiarFragment(fragment: Fragment, addStack: Boolean = false) {
        val t = supportFragmentManager.beginTransaction().replace(R.id.fragment_container, fragment)
        if (addStack) t.addToBackStack(null)
        t.commit()
    }
}
