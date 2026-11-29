
package com.example.vintedwear

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.widget.TextView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnGetStarted =
            findViewById<Button>(R.id.btnGetStarted)

        btnGetStarted.setOnClickListener {

            Toast.makeText(
                this,
                "Button clicked!",
                Toast.LENGTH_SHORT
            ).show()

            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

    }

}
