package com.example.examen6sem.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.examen6sem.R
import com.example.examen6sem.data.DatabaseHelper
import com.example.examen6sem.data.PreferencesManager
import com.example.examen6sem.databinding.FragmentAsignarPrestamoBinding

class FragmentAsignarPrestamo : Fragment() {

    private var _binding: FragmentAsignarPrestamoBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var prefs: PreferencesManager
    private var libroId: Int = -1

    companion object {
        private const val ARG_LIBRO_ID = "libro_id"

        fun newInstance(libroId: Int) = FragmentAsignarPrestamo().apply {
            arguments = Bundle().apply {
                putInt(ARG_LIBRO_ID, libroId)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        libroId = arguments?.getInt(ARG_LIBRO_ID) ?: -1
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAsignarPrestamoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper(requireContext())
        prefs = PreferencesManager(requireContext())

        setupRecyclerView()
        setupSearch()
    }

    private fun setupRecyclerView() {
        binding.rvUsuariosPrestamo.layoutManager = LinearLayoutManager(requireContext())
        val allUsuarios = dbHelper.getAllUsuarios()
        
        val adapter = UsuarioAdapter(
            allUsuarios,
            onEditClick = {}, // No necesario aquí
            onDeleteClick = {}, // No necesario aquí
            onItemClick = { usuario ->
                realizarPrestamo(usuario.id)
            }
        )
        binding.rvUsuariosPrestamo.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearchUser.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().lowercase()
                val filtered = dbHelper.getAllUsuarios().filter { 
                    it.nombre.lowercase().contains(query) 
                }
                (binding.rvUsuariosPrestamo.adapter as? UsuarioAdapter)?.updateData(filtered)
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun realizarPrestamo(usuarioId: Int) {
        if (libroId != -1) {
            dbHelper.prestarLibro(libroId, usuarioId)
            prefs.incrementarContador()
            Toast.makeText(context, getString(R.string.prestamo_exitoso), Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
