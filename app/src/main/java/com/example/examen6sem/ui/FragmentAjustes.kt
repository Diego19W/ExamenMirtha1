package com.example.examen6sem.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.example.examen6sem.R
import com.example.examen6sem.data.DatabaseHelper
import com.example.examen6sem.data.PreferencesManager
import com.example.examen6sem.databinding.FragmentAjustesBinding

class FragmentAjustes : Fragment() {

    private var _binding: FragmentAjustesBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: PreferencesManager
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAjustesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = PreferencesManager(requireContext())
        dbHelper = DatabaseHelper(requireContext())

        binding.switchDarkMode.isChecked = prefs.isDarkMode
        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            prefs.isDarkMode = isChecked
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
            requireActivity().recreate()
        }

        if (prefs.vistaLibros == PreferencesManager.VISTA_GRID) {
            binding.radioGrid.isChecked = true
        } else {
            binding.radioList.isChecked = true
        }
        binding.radioGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.radioList -> {
                    prefs.vistaLibros = PreferencesManager.VISTA_LISTA
                }
                R.id.radioGrid -> {
                    prefs.vistaLibros = PreferencesManager.VISTA_GRID
                }
            }
        }

        binding.tvContador.text = getString(R.string.libros_prestados, prefs.contadorPrestados)
        binding.tvTotalLibros.text = getString(R.string.total_libros, dbHelper.getAllLibros().size)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
