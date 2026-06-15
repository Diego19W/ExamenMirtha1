package com.example.examen6sem.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.examen6sem.R
import com.example.examen6sem.data.Usuario
import com.example.examen6sem.R.string as str

class UsuarioAdapter(
    private var users: List<Usuario>,
    private val onEditClick: (Usuario) -> Unit,
    private val onDeleteClick: (Usuario) -> Unit,
    private val onItemClick: ((Usuario) -> Unit)? = null,
    private var prestamosMap: Map<Int, String> = emptyMap()
) : RecyclerView.Adapter<UsuarioAdapter.UserHolder>() {

    class UserHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNom: TextView = view.findViewById(R.id.tvNombre)
        val tvCorreo: TextView = view.findViewById(R.id.tvCorreo)
        val tvPrestamo: TextView = view.findViewById(R.id.tvPrestamo)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_usuario, parent, false)
        return UserHolder(v)
    }

    override fun onBindViewHolder(h: UserHolder, pos: Int) {
        val ctx = h.itemView.context
        val u = users[pos]
        h.tvNom.text = u.nombre
        h.tvCorreo.text = u.correo

        val libroPrestado = prestamosMap[u.id]
        if (!libroPrestado.isNullOrEmpty()) {
            h.tvPrestamo.text = ctx.getString(str.tiene_libro, libroPrestado)
            h.tvPrestamo.setTextColor(Color.RED)
        } else {
            h.tvPrestamo.text = ctx.getString(str.sin_prestamos)
            h.tvPrestamo.setTextColor(Color.GRAY)
        }

        h.btnEdit.setOnClickListener { onEditClick(u) }
        h.btnDelete.setOnClickListener { onDeleteClick(u) }
        h.itemView.setOnClickListener { onItemClick?.invoke(u) }
    }

    override fun getItemCount() = users.size

    fun updateData(newUsers: List<Usuario>) {
        users = newUsers
        notifyDataSetChanged()
    }

    fun setPrestamosMap(map: Map<Int, String>) {
        prestamosMap = map
    }
}
