package com.example.dapurku

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    "DapurKu.db",
    null,
    3
) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE resep (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nama_resep TEXT NOT NULL,
                kategori TEXT NOT NULL,
                bahan TEXT NOT NULL,
                langkah TEXT NOT NULL,
                waktu TEXT NOT NULL,
                foto_uri TEXT,
                favorit INTEGER DEFAULT 0
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        if (oldVersion < 2 && !kolomAda(db, "foto_uri")) {
            db.execSQL("ALTER TABLE resep ADD COLUMN foto_uri TEXT")
        }

        if (oldVersion < 3 && !kolomAda(db, "favorit")) {
            db.execSQL(
                "ALTER TABLE resep ADD COLUMN favorit INTEGER DEFAULT 0"
            )
        }
    }

    private fun kolomAda(db: SQLiteDatabase, namaKolom: String): Boolean {
        val cursor = db.rawQuery("PRAGMA table_info(resep)", null)

        cursor.use {
            val indexNama = it.getColumnIndexOrThrow("name")

            while (it.moveToNext()) {
                if (it.getString(indexNama) == namaKolom) {
                    return true
                }
            }
        }

        return false
    }

    fun tambahResep(
        nama: String,
        kategori: String,
        bahan: String,
        langkah: String,
        waktu: String,
        fotoUri: String?
    ): Boolean {
        val values = ContentValues().apply {
            put("nama_resep", nama)
            put("kategori", kategori)
            put("bahan", bahan)
            put("langkah", langkah)
            put("waktu", waktu)
            put("foto_uri", fotoUri)
            put("favorit", 0)
        }

        val result = writableDatabase.insert("resep", null, values)

        return result != -1L
    }

    fun tampilResep(): ArrayList<HashMap<String, String>> {
        val daftarResep = ArrayList<HashMap<String, String>>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM resep ORDER BY id DESC",
            null
        )

        cursor.use {
            while (it.moveToNext()) {
                val resep = HashMap<String, String>()

                resep["id"] = it.getString(
                    it.getColumnIndexOrThrow("id")
                )

                resep["nama_resep"] = it.getString(
                    it.getColumnIndexOrThrow("nama_resep")
                )

                resep["kategori"] = it.getString(
                    it.getColumnIndexOrThrow("kategori")
                )

                resep["bahan"] = it.getString(
                    it.getColumnIndexOrThrow("bahan")
                )

                resep["langkah"] = it.getString(
                    it.getColumnIndexOrThrow("langkah")
                )

                resep["waktu"] = it.getString(
                    it.getColumnIndexOrThrow("waktu")
                )

                resep["foto_uri"] = it.getString(
                    it.getColumnIndexOrThrow("foto_uri")
                ) ?: ""

                resep["favorit"] = it.getInt(
                    it.getColumnIndexOrThrow("favorit")
                ).toString()

                daftarResep.add(resep)
            }
        }

        return daftarResep
    }

    fun hapusResep(id: Int): Boolean {
        val result = writableDatabase.delete(
            "resep",
            "id = ?",
            arrayOf(id.toString())
        )

        return result > 0
    }

    fun editResep(
        id: Int,
        nama: String,
        kategori: String,
        bahan: String,
        langkah: String,
        waktu: String,
        fotoUri: String?
    ): Boolean {
        val values = ContentValues().apply {
            put("nama_resep", nama)
            put("kategori", kategori)
            put("bahan", bahan)
            put("langkah", langkah)
            put("waktu", waktu)
            put("foto_uri", fotoUri)
        }

        val result = writableDatabase.update(
            "resep",
            values,
            "id = ?",
            arrayOf(id.toString())
        )

        return result > 0
    }

    fun ubahFavorit(id: Int, favorit: Boolean): Boolean {
        val values = ContentValues().apply {
            put("favorit", if (favorit) 1 else 0)
        }

        val result = writableDatabase.update(
            "resep",
            values,
            "id = ?",
            arrayOf(id.toString())
        )

        return result > 0
    }
}
