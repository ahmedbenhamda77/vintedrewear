
package com.example.vintedwear

import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var favoriteDatabaseHelper: FavoriteDatabaseHelper

    private lateinit var tvProductName: TextView
    private lateinit var tvProductPrice: TextView
    private lateinit var tvProductDescription: TextView
    private lateinit var tvProductCondition: TextView
    private lateinit var tvProductSize: TextView
    private lateinit var tvProductImage: TextView
    private lateinit var btnAddFavorite: Button
    private lateinit var btnBuy: Button

    private var productName = ""
    private var productPrice = 0.0
    private var productDescription = ""
    private var productCondition = ""
    private var productSize = ""
    private var productImage = "👕"
    private var productImagePath: String? = null

    private var productKey = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_details)

        favoriteDatabaseHelper = FavoriteDatabaseHelper(this)

        initializeViews()
        readProductInformation()
        displayProductInformation()
        setupFavoriteButton()
        setupBuyButton()

        findViewById<TextView>(R.id.tvBack).setOnClickListener {
            finish()
        }
    }

    private fun initializeViews() {
        tvProductName = findViewById(R.id.tvProductName)
        tvProductPrice = findViewById(R.id.tvProductPrice)
        tvProductDescription = findViewById(R.id.tvProductDescription)
        tvProductCondition = findViewById(R.id.tvProductCondition)
        tvProductSize = findViewById(R.id.tvProductSize)
        tvProductImage = findViewById(R.id.tvProductImage)

        btnAddFavorite = findViewById(R.id.btnAddFavorite)
        btnBuy = findViewById(R.id.btnBuy)
    }

    private fun readProductInformation() {

        productName = intent.getStringExtra("productName") ?: "Product"

        productPrice = intent.getDoubleExtra("productPrice", 0.0)

        productDescription =
            intent.getStringExtra("productDescription") ?: "No description available."

        productCondition =
            intent.getStringExtra("productCondition") ?: "Not specified"

        productSize =
            intent.getStringExtra("productSize") ?: "Not specified"

        productImage =
            intent.getStringExtra("productImage") ?: "👕"

        productImagePath =
            intent.getStringExtra("productImagePath")

        val receivedKey = intent.getStringExtra("productKey")

        productKey = receivedKey ?: when (productName) {
            "Classic White T-Shirt" -> "featured_1"
            "Vintage Jacket" -> "featured_2"
            "Casual Sneakers" -> "featured_3"
            "Vintage Handbag" -> "featured_4"
            else -> ""
        }

        if (productKey.isEmpty()) {
            val productId = intent.getIntExtra("productId", -1)

            if (productId != -1) {
                productKey = "product_$productId"
            }
        }
    }

    private fun displayProductInformation() {

        tvProductName.text = productName
        tvProductPrice.text = "$productPrice TND"
        tvProductDescription.text = productDescription
        tvProductCondition.text = "Condition: $productCondition"
        tvProductSize.text = "Size: $productSize"

        displayProductPhoto()
    }

    private fun displayProductPhoto() {

        val imageFile = productImagePath?.let { File(it) }

        if (imageFile != null && imageFile.exists()) {

            val bitmap = BitmapFactory.decodeFile(imageFile.absolutePath)

            if (bitmap != null) {

                val parent = tvProductImage.parent

                if (parent is ViewGroup) {

                    val imageView = ImageView(this).apply {
                        id = R.id.tvProductImage
                        layoutParams = tvProductImage.layoutParams
                        scaleType = ImageView.ScaleType.CENTER_CROP
                        setImageBitmap(bitmap)
                    }

                    val index = parent.indexOfChild(tvProductImage)

                    parent.removeView(tvProductImage)
                    parent.addView(imageView, index)

                } else {
                    tvProductImage.text = productImage
                }

            } else {
                tvProductImage.text = productImage
            }

        } else {
            tvProductImage.text = productImage
        }
    }

    // ---------------- FAVORITES ----------------

    private fun setupFavoriteButton() {

        updateFavoriteButton()

        btnAddFavorite.setOnClickListener {

            if (productKey.isEmpty()) {
                Toast.makeText(
                    this,
                    "This product cannot be saved yet.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (favoriteDatabaseHelper.isFavorite(productKey)) {

                favoriteDatabaseHelper.removeFavorite(productKey)

                Toast.makeText(
                    this,
                    "Removed from favorites",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                val saved = favoriteDatabaseHelper.addFavorite(
                    productKey = productKey,
                    title = productName,
                    price = productPrice,
                    description = productDescription,
                    category = getCategoryFromKey(),
                    size = productSize,
                    condition = productCondition,
                    imagePath = productImagePath
                )

                if (saved) {
                    Toast.makeText(
                        this,
                        "Added to favorites",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            updateFavoriteButton()
        }
    }

    private fun updateFavoriteButton() {

        val isFavorite = productKey.isNotEmpty() &&
                favoriteDatabaseHelper.isFavorite(productKey)

        btnAddFavorite.text =
            if (isFavorite) "♥ Remove from Favorites"
            else "♡ Add to Favorites"
    }

    private fun getCategoryFromKey(): String {

        return when {
            productKey == "featured_1" -> "Men"
            productKey == "featured_2" -> "Women"
            productKey == "featured_3" -> "Shoes"
            productKey == "featured_4" -> "Accessories"
            else -> intent.getStringExtra("productCategory") ?: "Other"
        }
    }

    // ---------------- BUY BUTTON ----------------

    private fun setupBuyButton() {

        btnBuy.setOnClickListener {

            if (productName.isBlank() || productPrice <= 0.0) {
                Toast.makeText(
                    this,
                    "Product information is incomplete.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            Toast.makeText(
                this,
                "Purchase feature will be available soon.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onDestroy() {
        favoriteDatabaseHelper.close()
        super.onDestroy()
    }
}
