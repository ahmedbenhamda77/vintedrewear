
package com.example.vintedwear

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class AddProductActivity : AppCompatActivity() {

    private lateinit var databaseHelper: ProductDatabaseHelper
    private lateinit var ivProductPhoto: ImageView

    private var selectedImageUri: Uri? = null
    private var selectedImagePath: String? = null

    private val photoPicker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->

            if (uri != null) {
                selectedImageUri = uri
                ivProductPhoto.setImageURI(uri)

                selectedImagePath = saveImagePermanently(uri)

                if (selectedImagePath != null) {
                    Toast.makeText(
                        this,
                        "Photo selected successfully!",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    selectedImageUri = null
                    ivProductPhoto.setImageResource(
                        android.R.drawable.ic_menu_camera
                    )

                    Toast.makeText(
                        this,
                        "Unable to save this photo. Please try another.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_product)

        databaseHelper = ProductDatabaseHelper(this)

        val etTitle = findViewById<EditText>(R.id.etProductTitle)
        val etPrice = findViewById<EditText>(R.id.etProductPrice)
        val etDescription = findViewById<EditText>(R.id.etProductDescription)
        val etCategory = findViewById<EditText>(R.id.etProductCategory)
        val etSize = findViewById<EditText>(R.id.etProductSize)
        val etCondition = findViewById<EditText>(R.id.etProductCondition)

        val btnPublish = findViewById<Button>(R.id.btnPublishProduct)
        val btnChoosePhoto = findViewById<Button>(R.id.btnChoosePhoto)
        val tvBack = findViewById<TextView>(R.id.tvAddProductBack)

        ivProductPhoto = findViewById(R.id.ivProductPhoto)

        tvBack.setOnClickListener {
            finish()
        }

        btnChoosePhoto.setOnClickListener {
            photoPicker.launch("image/*")
        }

        btnPublish.setOnClickListener {

            val title = etTitle.text.toString().trim()
            val priceText = etPrice.text.toString().trim()
            val description = etDescription.text.toString().trim()
            val category = etCategory.text.toString().trim()
            val size = etSize.text.toString().trim()
            val condition = etCondition.text.toString().trim()

            if (
                title.isEmpty() ||
                priceText.isEmpty() ||
                description.isEmpty() ||
                category.isEmpty() ||
                size.isEmpty() ||
                condition.isEmpty()
            ) {
                Toast.makeText(
                    this,
                    "Please complete all fields",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val price = priceText.toDoubleOrNull()

            if (price == null || price <= 0) {
                etPrice.error = "Enter a valid price"
                return@setOnClickListener
            }

            val result = databaseHelper.insertProduct(
                title,
                price,
                description,
                category,
                size,
                condition,
                selectedImagePath
            )

            if (result != -1L) {

                Toast.makeText(
                    this,
                    "Product published successfully!",
                    Toast.LENGTH_LONG
                ).show()

                finish()

            } else {

                Toast.makeText(
                    this,
                    "Failed to publish product",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun saveImagePermanently(uri: Uri): String? {

        return try {

            val productsDirectory = File(filesDir, "product_images")

            if (!productsDirectory.exists()) {
                productsDirectory.mkdirs()
            }

            val imageFile = File(
                productsDirectory,
                "product_${UUID.randomUUID()}.jpg"
            )

            val inputStream = contentResolver.openInputStream(uri)
                ?: return null

            inputStream.use { input ->
                FileOutputStream(imageFile).use { output ->
                    input.copyTo(output)
                }
            }

            imageFile.absolutePath

        } catch (e: Exception) {
            null
        }
    }

    override fun onDestroy() {
        if (::databaseHelper.isInitialized) {
            databaseHelper.close()
        }

        super.onDestroy()
    }
}
