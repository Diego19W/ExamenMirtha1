package com.example.examen6sem.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.examen6sem.MainActivity
import com.example.examen6sem.R
import com.example.examen6sem.data.DatabaseHelper
import com.example.examen6sem.data.Libro
import com.example.examen6sem.data.PreferencesManager
import com.example.examen6sem.databinding.FragmentListaLibrosBinding

class FragmentListaLibros : Fragment() {

    private var _b: FragmentListaLibrosBinding? = null
    private val b get() = _b!!
    private lateinit var db: DatabaseHelper
    private lateinit var prefs: PreferencesManager
    private lateinit var adap: LibroAdapter
    private var todosLosLibros = listOf<Libro>()
    private var ascendente = true
    private var catSeleccionada = -1
    private var cats = listOf<com.example.examen6sem.data.Categoria>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentListaLibrosBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext())
        prefs = PreferencesManager(requireContext())

        configurarLista()
        configurarFiltros()
        cargarLibros()

        b.btnAdd.setOnClickListener { mostrarDialogoLibro() }
    }

    private fun configurarFiltros() {
        cats = db.getAllCategorias()
        val nomCats = mutableListOf("Todas")
        nomCats.addAll(cats.map { it.nombre })
        val adapCat = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, nomCats)
        adapCat.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        b.spinnerCat.adapter = adapCat

        b.spinnerCat.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: android.widget.AdapterView<*>?, v: View?, pos: Int, id: Long) {
                catSeleccionada = if (pos == 0) -1 else cats[pos - 1].id
                aplicarFiltros()
            }
            override fun onNothingSelected(p: android.widget.AdapterView<*>?) {}
        }

        b.radioEstado.setOnCheckedChangeListener { _, _ -> aplicarFiltros() }

        b.txtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                aplicarFiltros()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        b.btnOrden.setOnClickListener {
            ascendente = !ascendente
            b.btnOrden.text = if (ascendente) getString(R.string.orden_asc) else getString(R.string.orden_desc)
            aplicarFiltros()
        }
    }

    private fun aplicarFiltros() {
        var lista = todosLosLibros

        // filtro por texto
        val query = b.txtSearch.text.toString().lowercase()
        if (query.isNotBlank()) {
            lista = lista.filter { it.titulo.lowercase().contains(query) }
        }

        // filtro por categoria
        if (catSeleccionada != -1) {
            lista = lista.filter { it.idCategoria == catSeleccionada }
        }

        // filtro por estado
        when (b.radioEstado.checkedRadioButtonId) {
            R.id.radioPrestados -> lista = lista.filter { it.prestado == 1 }
            R.id.radioDisponibles -> lista = lista.filter { it.prestado == 0 }
        }

        // orden
        lista = if (ascendente) lista.sortedBy { it.id } else lista.sortedByDescending { it.id }

        adap.updateData(lista)
    }

    private fun cuantasColumnas(): Int {
        val isGrid = prefs.vistaLibros == PreferencesManager.VISTA_GRID
        if (!isGrid) return 1
        val metrics = resources.displayMetrics
        val ancho = metrics.widthPixels / metrics.density
        return if (ancho >= 600) 3 else 2
    }

    private fun configurarLista() {
        val span = cuantasColumnas()
        b.lista.layoutManager = GridLayoutManager(requireContext(), span)
        adap = LibroAdapter(
            emptyList(),
            onPrestarClick = { libro ->
                (activity as? MainActivity)?.cambiarFragment(FragmentAsignarPrestamo.newInstance(libro.id), true)
            },
            onDevolverClick = { libro ->
                db.devolverLibro(libro.id)
                prefs.decrementarContador()
                cargarLibros()
            },
            onEditClick = { libro -> mostrarDialogoLibro(libro) },
            onDeleteClick = { libro ->
                AlertDialog.Builder(requireContext())
                    .setTitle(R.string.eliminar_libro)
                    .setMessage(getString(R.string.eliminar_msg, libro.titulo))
                    .setPositiveButton(R.string.eliminar) { _, _ -> db.deleteLibro(libro.id); cargarLibros() }
                    .setNegativeButton(R.string.cancelar, null)
                    .show()
            },
            usuarioNombreProvider = { userId ->
                if (userId != null) db.getUsuarioNombreById(userId) else null
            }
        )
        b.lista.adapter = adap
    }

    private fun mostrarDialogoLibro(libro: Libro? = null) {
        val builder = AlertDialog.Builder(requireContext())
        val view = layoutInflater.inflate(R.layout.dialog_libro, null)
        val etTitulo = view.findViewById<EditText>(R.id.etTitulo)
        val etAutor = view.findViewById<EditText>(R.id.etAutor)
        val spinCat = view.findViewById<Spinner>(R.id.spinnerCategoria)

        val cats2 = db.getAllCategorias()
        val nomCats2 = cats2.map { it.nombre }
        val adapCat2 = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, nomCats2)
        adapCat2.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinCat.adapter = adapCat2

        var catId2 = cats2.firstOrNull()?.id ?: 0

        libro?.let {
            etTitulo.setText(it.titulo)
            etAutor.setText(it.autor)
            val idx = cats2.indexOfFirst { c -> c.id == it.idCategoria }
            if (idx >= 0) spinCat.setSelection(idx)
            catId2 = it.idCategoria
        }

        spinCat.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: android.widget.AdapterView<*>?, v: View?, pos: Int, id: Long) {
                catId2 = cats2[pos].id
            }
            override fun onNothingSelected(p: android.widget.AdapterView<*>?) {}
        }

        builder.setView(view)
            .setTitle(if (libro == null) getString(R.string.agregar_libro) else getString(R.string.editar_libro))
            .setPositiveButton(R.string.guardar) { _, _ ->
                val t = etTitulo.text.toString().trim()
                val a = etAutor.text.toString().trim()
                if (t.isEmpty() || a.isEmpty()) {
                    Toast.makeText(context, getString(R.string.llenar_campos), Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (libro == null) {
                    db.insertLibro(Libro(titulo = t, autor = a, idCategoria = catId2))
                } else {
                    db.updateLibro(libro.copy(titulo = t, autor = a, idCategoria = catId2))
                }
                cargarLibros()
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    private fun cargarLibros() {
        todosLosLibros = db.getAllLibros()
        aplicarFiltros()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
