
package com.example.vintedwear

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class FavoriteItem(
    val id: Int,
    val productKey: String,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val size: String,
    val condition: String,
    val imagePath: String?
)

class FavoriteDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "VintedWearFavorites.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE favorites (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                product_key TEXT NOT NULL UNIQUE,
                title TEXT NOT NULL,
                price REAL NOT NULL,
                description TEXT NOT NULL,
                category TEXT NOT NULL,
                size TEXT NOT NULL,
                condition TEXT NOT NULL,
                image_path TEXT
            )
        """.trimIndent()

        db.execSQL(createTable)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        // No upgrade needed yet.
    }

    fun addFavorite(
        productKey: String,
        title: String,
        price: Double,
        description: String,
        category: String,
        size: String,
        condition: String,
        imagePath: String? = null
    ): Boolean {
        val values = ContentValues().apply {
            put("product_key", productKey)
            put("title", title)
            put("price", price)
            put("description", description)
            put("category", category)
            put("size", size)
            put("condition", condition)

            if (imagePath == null) {
                putNull("image_path")
            } else {
                put("image_path", imagePath)
            }
        }

        val result = writableDatabase.insertWithOnConflict(
            "favorites",
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )

        return result != -1L
    }

    fun removeFavorite(productKey: String): Boolean {
        val result = writableDatabase.delete(
            "favorites",
            "product_key = ?",
            arrayOf(productKey)
        )

        return result > 0
    }

    fun isFavorite(productKey: String): Boolean {
        val cursor = readableDatabase.rawQuery(
            "SELECT id FROM favorites WHERE product_key = ?",
            arrayOf(productKey)
        )

        val exists = cursor.moveToFirst()
        cursor.close()

        return exists
    }

    fun getAllFavorites(): ArrayList<FavoriteItem> {
        val favorites = ArrayList<FavoriteItem>()

        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM favorites ORDER BY id DESC",
            null
        )

        if (cursor.moveToFirst()) {
            do {
                favorites.add(
                    FavoriteItem(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        productKey = cursor.getString(
                            cursor.getColumnIndexOrThrow("product_key")
                        ),
                        title = cursor.getString(
                            cursor.getColumnIndexOrThrow("title")
                        ),
                        price = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("price")
                        ),
                        description = cursor.getString(
                            cursor.getColumnIndexOrThrow("description")
                        ),
                        category = cursor.getString(
                            cursor.getColumnIndexOrThrow("category")
                        ),
                        size = cursor.getString(
                            cursor.getColumnIndexOrThrow("size")
                        ),
                        condition = cursor.getString(
                            cursor.getColumnIndexOrThrow("condition")
                        ),
                        imagePath = cursor.getString(
                            cursor.getColumnIndexOrThrow("image_path")
                        )
                    )
                )
            } while (cursor.moveToNext())
        }

        cursor.close()
        return favorites
    }
}
