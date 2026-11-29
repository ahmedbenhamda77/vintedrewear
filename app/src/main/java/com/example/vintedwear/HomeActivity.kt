
package com.example.vintedwear

import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class HomeActivity : AppCompatActivity() {

    private lateinit var productDatabaseHelper: ProductDatabaseHelper
    private lateinit var favoriteDatabaseHelper: FavoriteDatabaseHelper

    private lateinit var publishedProductsContainer: LinearLayout
    private lateinit var searchEditText: EditText

    private var selectedCategory = "All"

    private val featuredNames = arrayOf(
        "Classic White T-Shirt",
        "Vintage Jacket",
        "Casual Sneakers",
        "Vintage Handbag"
    )

    private val featuredPrices = doubleArrayOf(
        25.0, 65.0, 90.0, 45.0
    )

    private val featuredCategories = arrayOf(
        "Men", "Women", "Shoes", "Accessories"
    )

    private val featuredSizes = arrayOf(
        "M", "L", "42", "One size"
    )

    private val featuredConditions = arrayOf(
        "Very good", "Good", "Very good", "Excellent"
    )

    private val featuredDescriptions = arrayOf(
        "Classic white T-shirt in excellent condition.",
        "Vintage jacket with a timeless style.",
        "Comfortable casual sneakers.",
        "Elegant vintage handbag."
    )

    private val featuredEmojis = arrayOf(
        "👕", "🧥", "👟", "👜"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        productDatabaseHelper = ProductDatabaseHelper(this)
        favoriteDatabaseHelper = FavoriteDatabaseHelper(this)

        publishedProductsContainer =
            findViewById(R.id.publishedProductsContainer)

        searchEditText = findViewById(R.id.etSearch)

        setupFavorites()
        setupFeaturedProducts()
        setupNavigation()
        setupSearch()
        setupCategoryButtons()

        refreshProducts()
    }

    // ------------------------------------
    // FEATURED PRODUCTS AND FAVORITES
    // ------------------------------------

    private fun setupFavorites() {

        val favoriteIds = arrayOf(
            R.id.fav1,
            R.id.fav2,
            R.id.fav3,
            R.id.fav4
        )

        for (i in featuredNames.indices) {

            val favoriteButton =
                findViewById<TextView>(favoriteIds[i])

            val productKey = "featured_${i + 1}"

            updateFavoriteIcon(favoriteButton, productKey)

            favoriteButton.setOnClickListener {

                toggleFavorite(
                    productKey,
                    featuredNames[i],
                    featuredPrices[i],
                    featuredDescriptions[i],
                    featuredCategories[i],
                    featuredSizes[i],
                    featuredConditions[i],
                    null
                )

                updateFavoriteIcon(favoriteButton, productKey)
            }
        }
    }

    private fun setupFeaturedProducts() {

        val cardIds = arrayOf(
            R.id.product1Card,
            R.id.product2Card,
            R.id.product3Card,
            R.id.product4Card
        )

        for (i in featuredNames.indices) {

            findViewById<View>(cardIds[i]).setOnClickListener {

                openProduct(
                    name = featuredNames[i],
                    price = featuredPrices[i],
                    image = featuredEmojis[i],
                    description = featuredDescriptions[i],
                    condition = featuredConditions[i],
                    size = featuredSizes[i],
                    category = featuredCategories[i]
                )
            }
        }
    }

    private fun updateFavoriteIcon(
        button: TextView,
        productKey: String
    ) {

        val isSaved =
            favoriteDatabaseHelper.isFavorite(productKey)

        button.text = if (isSaved) "♥" else "♡"

        button.setTextColor(
            if (isSaved) Color.RED else Color.BLACK
        )
    }

    private fun toggleFavorite(
        productKey: String,
        title: String,
        price: Double,
        description: String,
        category: String,
        size: String,
        condition: String,
        imagePath: String?
    ) {

        if (favoriteDatabaseHelper.isFavorite(productKey)) {

            favoriteDatabaseHelper.removeFavorite(productKey)

            Toast.makeText(
                this,
                "Removed from Favorites",
                Toast.LENGTH_SHORT
            ).show()

        } else {

            favoriteDatabaseHelper.addFavorite(
                productKey,
                title,
                price,
                description,
                category,
                size,
                condition,
                imagePath
            )

            Toast.makeText(
                this,
                "Added to Favorites",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // ------------------------------------
    // NAVIGATION
    // ------------------------------------

    private fun setupNavigation() {

        findViewById<View>(R.id.navHome).setOnClickListener {
            refreshProducts()
        }

        findViewById<View>(R.id.navFavorites).setOnClickListener {
            startActivity(
                Intent(this, FavoritesActivity::class.java)
            )
        }

        findViewById<View>(R.id.navSell).setOnClickListener {
            startActivity(
                Intent(this, AddProductActivity::class.java)
            )
        }

        findViewById<View>(R.id.navProfile).setOnClickListener {
            startActivity(
                Intent(this, ProfileActivity::class.java)
            )
        }
    }

    // ------------------------------------
    // SEARCH
    // ------------------------------------

    private fun setupSearch() {

        searchEditText.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                refreshProducts()
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    // ------------------------------------
    // CATEGORY FILTERING
    // ------------------------------------

    private fun setupCategoryButtons() {

        val categoryButtons = mapOf(
            "All" to R.id.btnAll,
            "Women" to R.id.btnWomen,
            "Men" to R.id.btnMen,
            "Shoes" to R.id.btnShoes,
            "Accessories" to R.id.btnAccessories
        )

        for ((category, buttonId) in categoryButtons) {

            val button = findViewById<Button>(buttonId)

            button.setOnClickListener {

                selectedCategory = category

                updateCategoryButtonStyles()

                refreshProducts()
            }
        }

        updateCategoryButtonStyles()
    }

    private fun updateCategoryButtonStyles() {

        val categoryButtons = mapOf(
            "All" to R.id.btnAll,
            "Women" to R.id.btnWomen,
            "Men" to R.id.btnMen,
            "Shoes" to R.id.btnShoes,
            "Accessories" to R.id.btnAccessories
        )

        for ((category, buttonId) in categoryButtons) {

            val button = findViewById<Button>(buttonId)

            if (category == selectedCategory) {
                button.setBackgroundColor(
                    Color.rgb(108, 43, 217)
                )
                button.setTextColor(Color.WHITE)
            } else {
                button.setBackgroundColor(
                    Color.rgb(235, 235, 235)
                )
                button.setTextColor(Color.BLACK)
            }
        }
    }

    // ------------------------------------
    // REFRESH PRODUCTS
    // ------------------------------------

    private fun refreshProducts() {

        val query = searchEditText.text
            .toString()
            .trim()
            .lowercase()

        displayFeaturedProducts(query)
        displayPublishedProducts(query)
    }

    private fun displayFeaturedProducts(query: String) {

        val cardIds = arrayOf(
            R.id.product1Card,
            R.id.product2Card,
            R.id.product3Card,
            R.id.product4Card
        )

        for (i in featuredNames.indices) {

            val categoryMatches =
                selectedCategory == "All" ||
                        featuredCategories[i].equals(
                            selectedCategory,
                            ignoreCase = true
                        )

            val searchMatches =
                featuredNames[i].lowercase().contains(query) ||
                        featuredCategories[i].lowercase().contains(query) ||
                        featuredDescriptions[i].lowercase().contains(query)

            findViewById<View>(cardIds[i]).visibility =
                if (categoryMatches && searchMatches) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
        }
    }

    private fun displayPublishedProducts(query: String) {

        publishedProductsContainer.removeAllViews()

        val products = productDatabaseHelper.getAllProducts()

        for (product in products) {

            val categoryMatches =
                selectedCategory == "All" ||
                        product.category.equals(
                            selectedCategory,
                            ignoreCase = true
                        )

            val searchMatches =
                product.title.lowercase().contains(query) ||
                        product.category.lowercase().contains(query) ||
                        product.description.lowercase().contains(query) ||
                        product.condition.lowercase().contains(query) ||
                        product.size.lowercase().contains(query)

            if (!categoryMatches || !searchMatches) {
                continue
            }

            val card = createProductCard(product)

            // IMPORTANT: Add each card only once.
            publishedProductsContainer.addView(card)
        }
    }

    // ------------------------------------
    // CREATE PUBLISHED PRODUCT CARD
    // ------------------------------------

    private fun createProductCard(
        product: ProductItem
    ): LinearLayout {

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

        cardParams.bottomMargin = dp(12)

        val imageView = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = roundedBackground(
                Color.rgb(245, 245, 245),
                10
            )
        }

        val imageParams = LinearLayout.LayoutParams(
            dp(105),
            dp(115)
        )

        if (
            !product.imagePath.isNullOrEmpty() &&
            File(product.imagePath).exists()
        ) {

            val bitmap =
                BitmapFactory.decodeFile(product.imagePath)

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
            text = product.title
            textSize = 16f
            setTextColor(Color.BLACK)
            setTypeface(null, Typeface.BOLD)
        }

        val price = TextView(this).apply {
            text = String.format("%.2f TND", product.price)
            textSize = 15f
            setTextColor(Color.rgb(108, 43, 217))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(5), 0, dp(5))
        }

        val details = TextView(this).apply {
            text = "${product.category} • ${product.size}\n${product.condition}"
            textSize = 12f
            setTextColor(Color.DKGRAY)
        }

        val favoriteButton = TextView(this).apply {
            textSize = 25f
            gravity = Gravity.CENTER
            setPadding(0, dp(5), 0, 0)
        }

        val productKey = "product_${product.id}"

        updateFavoriteIcon(favoriteButton, productKey)

        favoriteButton.setOnClickListener {

            toggleFavorite(
                productKey,
                product.title,
                product.price,
                product.description,
                product.category,
                product.size,
                product.condition,
                product.imagePath
            )

            updateFavoriteIcon(favoriteButton, productKey)
        }

        informationLayout.addView(title)
        informationLayout.addView(price)
        informationLayout.addView(details)
        informationLayout.addView(favoriteButton)

        card.addView(informationLayout, informationParams)

        card.setOnClickListener {

            openProduct(
                name = product.title,
                price = product.price,
                image = getProductEmoji(product.category),
                description = product.description,
                condition = product.condition,
                size = product.size,
                imagePath = product.imagePath,
                productId = product.id,
                category = product.category
            )
        }

        // Return the card without attaching it to a parent here.
        return card
    }

    // ------------------------------------
    // OPEN PRODUCT DETAILS
    // ------------------------------------

    private fun openProduct(
        name: String,
        price: Double,
        image: String,
        description: String,
        condition: String,
        size: String,
        imagePath: String? = null,
        productId: Int = -1,
        category: String = ""
    ) {

        val intent = Intent(
            this,
            ProductDetailActivity::class.java
        )

        intent.putExtra("productName", name)
        intent.putExtra("productPrice", price)
        intent.putExtra("productImage", image)
        intent.putExtra("productDescription", description)
        intent.putExtra("productCondition", condition)
        intent.putExtra("productSize", size)
        intent.putExtra("productCategory", category)
        intent.putExtra("productImagePath", imagePath)
        intent.putExtra("productId", productId)

        if (productId != -1) {
            intent.putExtra(
                "productKey",
                "product_$productId"
            )
        }

        startActivity(intent)
    }

    // ------------------------------------
    // PRODUCT EMOJI
    // ------------------------------------

    private fun getProductEmoji(category: String): String {

        return when (category.lowercase()) {
            "women" -> "👗"
            "men" -> "👕"
            "shoes" -> "👟"
            "accessories" -> "👜"
            else -> "🛍️"
        }
    }

    // ------------------------------------
    // UI HELPERS
    // ------------------------------------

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
        return (
                value * resources.displayMetrics.density
                ).toInt()
    }

    // ------------------------------------
    // ACTIVITY LIFECYCLE
    // ------------------------------------

    override fun onResume() {
        super.onResume()

        if (
            ::productDatabaseHelper.isInitialized &&
            ::favoriteDatabaseHelper.isInitialized
        ) {
            refreshProducts()
            setupFavorites()
        }
    }

    override fun onDestroy() {
        super.onDestroy()

        if (::productDatabaseHelper.isInitialized) {
            productDatabaseHelper.close()
        }

        if (::favoriteDatabaseHelper.isInitialized) {
            favoriteDatabaseHelper.close()
        }
    }
}
