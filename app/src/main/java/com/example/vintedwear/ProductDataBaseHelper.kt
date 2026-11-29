
package com.example.vintedwear

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class ProductItem(
    val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val size: String,
    val condition: String,
    val imagePath: String?
)

class ProductDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "VintedWearProducts.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE products (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                price REAL NOT NULL,
                description TEXT NOT NULL,
                category TEXT NOT NULL,
                size TEXT NOT NULL,
                condition TEXT NOT NULL,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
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
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE products ADD COLUMN image_path TEXT")
        }
    }

    fun insertProduct(
        title: String,
        price: Double,
        description: String,
        category: String,
        size: String,
        condition: String,
        imagePath: String? = null
    ): Long {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("title", title)
            put("price", price)
            put("description", description)
            put("category", category)
            put("size", size)
            put("condition", condition)
            put("image_path", imagePath)
        }

        return try {
            db.insert("products", null, values)
        } finally {
            db.close()
        }
    }

    fun getAllProducts(): ArrayList<ProductItem> {

        val products = ArrayList<ProductItem>()
        val db = readableDatabase

        val cursor = db.query(
            "products",
            arrayOf(
                "id",
                "title",
                "price",
                "description",
                "category",
                "size",
                "condition",
                "image_path"
            ),
            null,
            null,
            null,
            null,
            "id DESC"
        )

        try {
            while (cursor.moveToNext()) {

                val product = ProductItem(
                    id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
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

                products.add(product)
            }
        } finally {
            cursor.close()
            db.close()
        }

        return products
    }
}
