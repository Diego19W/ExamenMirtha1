package com.example.examen6sem.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.examen6sem.R
import com.example.examen6sem.data.Libro
import com.example.examen6sem.R.string as str

class LibroAdapter(
    private var libros: List<Libro>,
    private val onPrestarClick: (Libro) -> Unit,
    private val onDevolverClick: (Libro) -> Unit,
    private val onEditClick: (Libro) -> Unit = {},
    private val onDeleteClick: (Libro) -> Unit = {},
    private val usuarioNombreProvider: (Int?) -> String? = { null }
) : RecyclerView.Adapter<LibroAdapter.LibroViewHolder>() {

    class LibroViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitulo: TextView = view.findViewById(R.id.tvTitulo)
        val tvAutor: TextView = view.findViewById(R.id.tvAutor)
        val tvEstado: TextView = view.findViewById(R.id.tvEstado)
        val btnAccion: Button = view.findViewById(R.id.btnAccion)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEditLibro)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDeleteLibro)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LibroViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_libro, parent, false)
        return LibroViewHolder(view)
    }

    override fun onBindViewHolder(holder: LibroViewHolder, position: Int) {
        val ctx = holder.itemView.context
        val libro = libros[position]
        holder.tvTitulo.text = libro.titulo
        holder.tvAutor.text = libro.autor

        if (libro.prestado == 1) {
            val userName = usuarioNombreProvider(libro.idUsuarioPrestamo) ?: "ID: ${libro.idUsuarioPrestamo}"
            holder.tvEstado.text = ctx.getString(str.prestado) + " - $userName"
            holder.btnAccion.text = ctx.getString(str.devolver)
            holder.btnAccion.setOnClickListener { onDevolverClick(libro) }
        } else {
            holder.tvEstado.text = ctx.getString(str.disponible)
            holder.btnAccion.text = ctx.getString(str.prestar)
            holder.btnAccion.setOnClickListener { onPrestarClick(libro) }
        }

        holder.btnEdit.setOnClickListener { onEditClick(libro) }
        holder.btnDelete.setOnClickListener { onDeleteClick(libro) }
    }

    override fun getItemCount() = libros.size

    fun updateData(newLibros: List<Libro>) {
        libros = newLibros
        notifyDataSetChanged()
    }
}
