package com.example.examen6sem.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.examen6sem.R
import com.example.examen6sem.data.DatabaseHelper
import com.example.examen6sem.data.Usuario
import com.example.examen6sem.databinding.FragmentAdministracionUsuariosBinding

class FragmentAdministracionUsuarios : Fragment() {

    private var _b: FragmentAdministracionUsuariosBinding? = null
    private val b get() = _b!!
    private lateinit var db: DatabaseHelper
    private lateinit var adap: UsuarioAdapter
    private var todosLosUsers = listOf<Usuario>()
    private var prestamosMap = mapOf<Int, String>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentAdministracionUsuariosBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext())
        configurarLista()

        b.btnAdd.setOnClickListener {
            mostrarDialogoUser()
        }

        b.txtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filtrar(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filtrar(query: String) {
        if (query.isBlank()) {
            adap.updateData(todosLosUsers)
        } else {
            adap.updateData(todosLosUsers.filter {
                it.nombre.lowercase().contains(query.lowercase())
            })
        }
    }

    private fun configurarLista() {
        b.lista.layoutManager = LinearLayoutManager(requireContext())
        adap = UsuarioAdapter(
            emptyList(),
            onEditClick = { user -> mostrarDialogoUser(user) },
            onDeleteClick = { user ->
                val libroPrestado = prestamosMap[user.id]
                if (libroPrestado != null) {
                    Toast.makeText(context, getString(R.string.no_eliminar_con_prestamo, libroPrestado), Toast.LENGTH_LONG).show()
                    return@UsuarioAdapter
                }
                AlertDialog.Builder(requireContext())
                    .setTitle(R.string.eliminar_usuario)
                    .setMessage(getString(R.string.eliminar_msg, user.nombre))
                    .setPositiveButton(R.string.eliminar) { _, _ -> db.deleteUsuario(user.id); cargarUsers() }
                    .setNegativeButton(R.string.cancelar, null)
                    .show()
            },
            prestamosMap = prestamosMap
        )
        b.lista.adapter = adap
        cargarUsers()
    }

    private fun cargarUsers() {
        todosLosUsers = db.getAllUsuarios()
        prestamosMap = todosLosUsers.associate { user ->
            user.id to (db.getLibroPrestadoPorUsuario(user.id) ?: "")
        }
        adap.setPrestamosMap(prestamosMap)
        adap.updateData(todosLosUsers)
    }

    private fun mostrarDialogoUser(user: Usuario? = null) {
        val builder = AlertDialog.Builder(requireContext())
        val view = layoutInflater.inflate(R.layout.dialog_usuario, null)
        val etNom = view.findViewById<EditText>(R.id.etNombre)
        val etCorreo = view.findViewById<EditText>(R.id.etCorreo)
        val etTel = view.findViewById<EditText>(R.id.etTelefono)

        user?.let {
            etNom.setText(it.nombre)
            etCorreo.setText(it.correo)
            etTel.setText(it.telefono)
        }

        builder.setView(view)
            .setTitle(if (user == null) getString(R.string.agregar_usuario) else getString(R.string.editar_usuario))
            .setPositiveButton(R.string.guardar) { _, _ ->
                val n = etNom.text.toString().trim()
                val c = etCorreo.text.toString().trim()
                val t = etTel.text.toString().trim()
                if (n.isEmpty() || c.isEmpty() || t.isEmpty()) {
                    Toast.makeText(context, getString(R.string.llenar_campos), Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (!c.contains("@")) {
                    Toast.makeText(context, getString(R.string.correo_invalido), Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (t.length < 8) {
                    Toast.makeText(context, getString(R.string.telefono_corto), Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (user == null) {
                    db.insertUsuario(Usuario(nombre = n, correo = c, telefono = t))
                } else {
                    db.updateUsuario(user.copy(nombre = n, correo = c, telefono = t))
                }
                cargarUsers()
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
