
package com.example.vintedwear

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "VintedWear.db", null, 1) {

    companion object {
        private const val ITERATIONS = 120000
        private const val KEY_LENGTH = 256
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                email TEXT NOT NULL UNIQUE COLLATE NOCASE,
                password_hash TEXT NOT NULL,
                salt TEXT NOT NULL
            )
        """.trimIndent()

        db.execSQL(createTable)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        // Keep existing user accounts.
    }

    private fun generateSalt(): ByteArray {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        return salt
    }

    private fun hashPassword(
        password: String,
        salt: ByteArray
    ): ByteArray {

        val spec = PBEKeySpec(
            password.toCharArray(),
            salt,
            ITERATIONS,
            KEY_LENGTH
        )

        return try {
            SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA1")
                .generateSecret(spec)
                .encoded
        } finally {
            spec.clearPassword()
        }
    }

    fun registerUser(
        name: String,
        email: String,
        password: String
    ): Boolean {

        val db = writableDatabase
        val salt = generateSalt()
        val passwordHash = hashPassword(password, salt)

        val values = ContentValues().apply {
            put("name", name)
            put("email", email)
            put(
                "password_hash",
                Base64.encodeToString(passwordHash, Base64.NO_WRAP)
            )
            put(
                "salt",
                Base64.encodeToString(salt, Base64.NO_WRAP)
            )
        }

        return try {
            db.insertOrThrow("users", null, values)
            true
        } catch (e: SQLiteConstraintException) {
            false
        } finally {
            db.close()
        }
    }

    fun checkUser(
        email: String,
        password: String
    ): Boolean {

        val db = readableDatabase

        val cursor = db.query(
            "users",
            arrayOf("password_hash", "salt"),
            "email = ?",
            arrayOf(email),
            null,
            null,
            null
        )

        return try {
            if (cursor.moveToFirst()) {

                val storedHash = Base64.decode(
                    cursor.getString(
                        cursor.getColumnIndexOrThrow("password_hash")
                    ),
                    Base64.NO_WRAP
                )

                val salt = Base64.decode(
                    cursor.getString(
                        cursor.getColumnIndexOrThrow("salt")
                    ),
                    Base64.NO_WRAP
                )

                val enteredHash = hashPassword(password, salt)

                MessageDigest.isEqual(storedHash, enteredHash)

            } else {
                false
            }
        } finally {
            cursor.close()
            db.close()
        }
    }
}
