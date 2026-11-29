
package com.example.vintedwear

import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class FavoritesActivity : AppCompatActivity() {

    private lateinit var favoriteDatabaseHelper: FavoriteDatabaseHelper
    private lateinit var favoritesContainer: LinearLayout
    private lateinit var tvEmptyFavorites: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorites)

        favoriteDatabaseHelper = FavoriteDatabaseHelper(this)

        favoritesContainer = findViewById(R.id.favoritesContainer)
        tvEmptyFavorites = findViewById(R.id.tvEmptyFavorites)

        val tvFavoritesBack = findViewById<TextView>(R.id.tvFavoritesBack)

        tvFavoritesBack.setOnClickListener {
            finish()
        }

        displayFavorites()
    }

    private fun displayFavorites() {

        favoritesContainer.removeAllViews()

        val favorites = favoriteDatabaseHelper.getAllFavorites()

        if (favorites.isEmpty()) {
            tvEmptyFavorites.visibility = View.VISIBLE
            return
        }

        tvEmptyFavorites.visibility = View.GONE

        for (favorite in favorites) {

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(12), dp(12), dp(12))
                background = roundedBackground(Color.WHITE, 14)
                elevation = dp(3).toFloat()
                isClickable = true
                isFocusable = true
            }

            val cardParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            cardParams.bottomMargin = dp(14)

            val imageView = ImageView(this).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                background = roundedBackground(Color.rgb(245, 245, 245), 10)
            }

            val imageParams = LinearLayout.LayoutParams(
                dp(105),
                dp(115)
            )

            val imagePath = favorite.imagePath

            if (!imagePath.isNullOrEmpty() && File(imagePath).exists()) {
                val bitmap = BitmapFactory.decodeFile(imagePath)

                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap)
                } else {
                    imageView.setImageResource(
                        android.R.drawable.ic_menu_gallery
                    )
                }
            } else {
                imageView.setImageResource(
                    android.R.drawable.ic_menu_gallery
                )
            }

            card.addView(imageView, imageParams)

            val informationLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), 0, 0, 0)
            }

            val informationParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )

            val title = TextView(this).apply {
                text = favorite.title
                textSize = 16f
                setTextColor(Color.BLACK)
                setTypeface(null, Typeface.BOLD)
            }

            val price = TextView(this).apply {
                text = String.format("%.2f TND", favorite.price)
                textSize = 15f
                setTextColor(Color.rgb(108, 43, 217))
                setTypeface(null, Typeface.BOLD)
                setPadding(0, dp(5), 0, dp(5))
            }

            val details = TextView(this).apply {
                text = "${favorite.category} • ${favorite.size}\n${favorite.condition}"
                textSize = 12f
                setTextColor(Color.DKGRAY)
            }

            val removeButton = Button(this).apply {
                text = "Remove"
                textSize = 12f
                setTextColor(Color.WHITE)
                background = roundedBackground(
                    Color.rgb(220, 53, 69),
                    8
                )
                isAllCaps = false
            }

            val removeParams = LinearLayout.LayoutParams(
                dp(105),
                dp(40)
            )

            removeParams.topMargin = dp(8)

            informationLayout.addView(title)
            informationLayout.addView(price)
            informationLayout.addView(details)
            informationLayout.addView(removeButton, removeParams)

            card.addView(informationLayout, informationParams)

            // Open the selected product.
            card.setOnClickListener {
                openProductDetails(favorite)
            }

            // Remove the selected product from Favorites.
            removeButton.setOnClickListener {
                val removed = favoriteDatabaseHelper.removeFavorite(
                    favorite.productKey
                )

                if (removed) {
                    Toast.makeText(
                        this,
                        "Removed from Favorites",
                        Toast.LENGTH_SHORT
                    ).show()

                    displayFavorites()
                } else {
                    Toast.makeText(
                        this,
                        "Could not remove this product",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            favoritesContainer.addView(card, cardParams)
        }
    }

    private fun openProductDetails(favorite: FavoriteItem) {

        val intent = Intent(this, ProductDetailActivity::class.java)

        intent.putExtra("productKey", favorite.productKey)
        intent.putExtra("productName", favorite.title)
        intent.putExtra("productPrice", favorite.price)
        intent.putExtra("productDescription", favorite.description)
        intent.putExtra("productCondition", favorite.condition)
        intent.putExtra("productSize", favorite.size)
        intent.putExtra("productCategory", favorite.category)
        intent.putExtra("productImagePath", favorite.imagePath)

        val productId = if (
            favorite.productKey.startsWith("product_")
        ) {
            favorite.productKey
                .removePrefix("product_")
                .toIntOrNull() ?: -1
        } else {
            -1
        }

        intent.putExtra("productId", productId)

        intent.putExtra(
            "productImage",
            getProductEmoji(favorite.category)
        )

        startActivity(intent)
    }

    private fun getProductEmoji(category: String): String {

        return when (category.lowercase()) {
            "women" -> "👗"
            "men" -> "👕"
            "shoes" -> "👟"
            "accessories" -> "👜"
            else -> "🛍️"
        }
    }

    private fun roundedBackground(
        color: Int,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onResume() {
        super.onResume()

        if (::favoriteDatabaseHelper.isInitialized) {
            displayFavorites()
        }
    }

    override fun onDestroy() {
        super.onDestroy()

        if (::favoriteDatabaseHelper.isInitialized) {
            favoriteDatabaseHelper.close()
        }
    }
}
