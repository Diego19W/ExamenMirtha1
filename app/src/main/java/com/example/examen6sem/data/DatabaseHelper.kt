package com.example.examen6sem.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "Biblioteca.db"
        private const val DATABASE_VERSION = 1

        // Tabla Categorias
        const val TABLE_CATEGORIAS = "Categorias"
        const val COLUMN_CAT_ID = "id"
        const val COLUMN_CAT_NOMBRE = "nombre"

        // Tabla Usuarios
        const val TABLE_USUARIOS = "Usuarios"
        const val COLUMN_USER_ID = "id"
        const val COLUMN_USER_NOMBRE = "nombre"
        const val COLUMN_USER_CORREO = "correo"
        const val COLUMN_USER_TELEFONO = "telefono"

        // Tabla Libros
        const val TABLE_LIBROS = "Libros"
        const val COLUMN_LIBRO_ID = "id"
        const val COLUMN_LIBRO_TITULO = "titulo"
        const val COLUMN_LIBRO_AUTOR = "autor"
        const val COLUMN_LIBRO_ID_CAT = "id_categoria"
        const val COLUMN_LIBRO_PRESTADO = "prestado"
        const val COLUMN_LIBRO_ID_USER = "id_usuario_prestamo"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createCategorias = "CREATE TABLE $TABLE_CATEGORIAS (" +
                "$COLUMN_CAT_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_CAT_NOMBRE TEXT)"
        
        val createUsuarios = "CREATE TABLE $TABLE_USUARIOS (" +
                "$COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_USER_NOMBRE TEXT, " +
                "$COLUMN_USER_CORREO TEXT, " +
                "$COLUMN_USER_TELEFONO TEXT)"

        val createLibros = "CREATE TABLE $TABLE_LIBROS (" +
                "$COLUMN_LIBRO_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_LIBRO_TITULO TEXT, " +
                "$COLUMN_LIBRO_AUTOR TEXT, " +
                "$COLUMN_LIBRO_ID_CAT INTEGER, " +
                "$COLUMN_LIBRO_PRESTADO INTEGER, " +
                "$COLUMN_LIBRO_ID_USER INTEGER, " +
                "FOREIGN KEY($COLUMN_LIBRO_ID_CAT) REFERENCES $TABLE_CATEGORIAS($COLUMN_CAT_ID), " +
                "FOREIGN KEY($COLUMN_LIBRO_ID_USER) REFERENCES $TABLE_USUARIOS($COLUMN_USER_ID))"

        db.execSQL(createCategorias)
        db.execSQL(createUsuarios)
        db.execSQL(createLibros)

        // Insertar categorías por defecto
        db.execSQL("INSERT INTO $TABLE_CATEGORIAS ($COLUMN_CAT_NOMBRE) VALUES ('Ficción')")
        db.execSQL("INSERT INTO $TABLE_CATEGORIAS ($COLUMN_CAT_NOMBRE) VALUES ('No Ficción')")
        db.execSQL("INSERT INTO $TABLE_CATEGORIAS ($COLUMN_CAT_NOMBRE) VALUES ('Ciencia')")
        db.execSQL("INSERT INTO $TABLE_CATEGORIAS ($COLUMN_CAT_NOMBRE) VALUES ('Historia')")
        db.execSQL("INSERT INTO $TABLE_CATEGORIAS ($COLUMN_CAT_NOMBRE) VALUES ('Tecnología')")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_LIBROS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USUARIOS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CATEGORIAS")
        onCreate(db)
    }

    // CRUD para Usuarios
    fun insertUsuario(usuario: Usuario): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USER_NOMBRE, usuario.nombre)
            put(COLUMN_USER_CORREO, usuario.correo)
            put(COLUMN_USER_TELEFONO, usuario.telefono)
        }
        return db.insert(TABLE_USUARIOS, null, values)
    }

    fun getAllUsuarios(): List<Usuario> {
        val list = mutableListOf<Usuario>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_USUARIOS", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(Usuario(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NOMBRE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_CORREO)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_TELEFONO))
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun updateUsuario(usuario: Usuario): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USER_NOMBRE, usuario.nombre)
            put(COLUMN_USER_CORREO, usuario.correo)
            put(COLUMN_USER_TELEFONO, usuario.telefono)
        }
        return db.update(TABLE_USUARIOS, values, "$COLUMN_USER_ID = ?", arrayOf(usuario.id.toString()))
    }

    fun deleteUsuario(id: Int): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_USUARIOS, "$COLUMN_USER_ID = ?", arrayOf(id.toString()))
    }

    // CRUD para Libros
    fun getAllLibros(): List<Libro> {
        val list = mutableListOf<Libro>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_LIBROS", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(Libro(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_LIBRO_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LIBRO_TITULO)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LIBRO_AUTOR)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_LIBRO_ID_CAT)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_LIBRO_PRESTADO)),
                    if (cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_LIBRO_ID_USER))) null else cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_LIBRO_ID_USER))
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun prestarLibro(idLibro: Int, idUsuario: Int): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_LIBRO_PRESTADO, 1)
            put(COLUMN_LIBRO_ID_USER, idUsuario)
        }
        return db.update(TABLE_LIBROS, values, "$COLUMN_LIBRO_ID = ?", arrayOf(idLibro.toString()))
    }

    fun devolverLibro(idLibro: Int): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_LIBRO_PRESTADO, 0)
            put(COLUMN_LIBRO_ID_USER, null as Int?)
        }
        return db.update(TABLE_LIBROS, values, "$COLUMN_LIBRO_ID = ?", arrayOf(idLibro.toString()))
    }

    // CRUD para Categorias
    fun getAllCategorias(): List<Categoria> {
        val list = mutableListOf<Categoria>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_CATEGORIAS", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(Categoria(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CAT_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CAT_NOMBRE))
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    // CRUD completo para Libros
    fun insertLibro(libro: Libro): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_LIBRO_TITULO, libro.titulo)
            put(COLUMN_LIBRO_AUTOR, libro.autor)
            put(COLUMN_LIBRO_ID_CAT, libro.idCategoria)
            put(COLUMN_LIBRO_PRESTADO, 0)
        }
        return db.insert(TABLE_LIBROS, null, values)
    }

    fun updateLibro(libro: Libro): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_LIBRO_TITULO, libro.titulo)
            put(COLUMN_LIBRO_AUTOR, libro.autor)
            put(COLUMN_LIBRO_ID_CAT, libro.idCategoria)
        }
        return db.update(TABLE_LIBROS, values, "$COLUMN_LIBRO_ID = ?", arrayOf(libro.id.toString()))
    }

    fun deleteLibro(id: Int): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_LIBROS, "$COLUMN_LIBRO_ID = ?", arrayOf(id.toString()))
    }

    fun getUsuarioNombreById(id: Int): String? {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT $COLUMN_USER_NOMBRE FROM $TABLE_USUARIOS WHERE $COLUMN_USER_ID = ?", arrayOf(id.toString()))
        val nombre = if (cursor.moveToFirst()) cursor.getString(0) else null
        cursor.close()
        return nombre
    }

    fun getLibroPrestadoPorUsuario(userId: Int): String? {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COLUMN_LIBRO_TITULO FROM $TABLE_LIBROS WHERE $COLUMN_LIBRO_ID_USER = ? AND $COLUMN_LIBRO_PRESTADO = 1 LIMIT 1",
            arrayOf(userId.toString())
        )
        val titulo = if (cursor.moveToFirst()) cursor.getString(0) else null
        cursor.close()
        return titulo
    }
}
