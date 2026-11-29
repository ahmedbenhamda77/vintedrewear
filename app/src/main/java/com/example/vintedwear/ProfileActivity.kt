
package com.example.vintedwear

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val tvProfileBack = findViewById<TextView>(R.id.tvProfileBack)
        val btnProfileFavorites =
            findViewById<Button>(R.id.btnProfileFavorites)
        val btnProfileSell =
            findViewById<Button>(R.id.btnProfileSell)
        val btnProfileLogout =
            findViewById<Button>(R.id.btnProfileLogout)

        tvProfileBack.setOnClickListener {
            finish()
        }

        btnProfileFavorites.setOnClickListener {
            val intent = Intent(this, FavoritesActivity::class.java)
            startActivity(intent)
        }

        btnProfileSell.setOnClickListener {
            val intent = Intent(this, AddProductActivity::class.java)
            startActivity(intent)
        }

        btnProfileLogout.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)

            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
        }
    }
}
