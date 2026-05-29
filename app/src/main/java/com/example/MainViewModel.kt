package com.example

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import androidx.lifecycle.viewModelScope
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedPrefs = application.getSharedPreferences("anjel_store_prefs", Context.MODE_PRIVATE)

    // --- Authentication State & Persistence ---
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _userAddresses = MutableStateFlow<List<SavedAddress>>(emptyList())
    val userAddresses: StateFlow<List<SavedAddress>> = _userAddresses.asStateFlow()

    private val _userOrders = MutableStateFlow<List<OrderRecord>>(emptyList())
    val userOrders: StateFlow<List<OrderRecord>> = _userOrders.asStateFlow()

    private val _isAdminMode = MutableStateFlow(false)
    val isAdminMode: StateFlow<Boolean> = _isAdminMode.asStateFlow()

    // Complete catalog List
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    fun setAdminMode(enabled: Boolean) {
        _isAdminMode.value = enabled
    }

    fun loginUser(email: String, password: String): Boolean {
        val cleanEmail = email.trim().lowercase()
        val savedPwd = sharedPrefs.getString("user_pwd_$cleanEmail", null)
        if (savedPwd != null && savedPwd == password) {
            val name = sharedPrefs.getString("user_name_$cleanEmail", "Lovely User") ?: "Lovely User"
            _currentUser.value = User(name, cleanEmail, password)
            _userAddresses.value = loadAddresses(cleanEmail)
            _userOrders.value = loadOrders(cleanEmail)
            _isAdminMode.value = (cleanEmail == "admin@anjel.com")
            return true
        }
        return false
    }

    fun registerUser(name: String, email: String, password: String): Boolean {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isEmpty() || password.isEmpty() || name.isEmpty()) return false
        
        val existing = sharedPrefs.getString("user_pwd_$cleanEmail", null)
        if (existing != null) return false
        
        sharedPrefs.edit().apply {
            putString("user_pwd_$cleanEmail", password)
            putString("user_name_$cleanEmail", name)
        }.apply()
        
        _currentUser.value = User(name, cleanEmail, password)
        _userAddresses.value = loadAddresses(cleanEmail)
        _userOrders.value = loadOrders(cleanEmail)
        _isAdminMode.value = (cleanEmail == "admin@anjel.com")
        return true
    }

    fun logoutUser() {
        _currentUser.value = null
        _userAddresses.value = emptyList()
        _userOrders.value = emptyList()
        _isAdminMode.value = false
    }

    private fun loadAddresses(email: String): List<SavedAddress> {
        val raw = sharedPrefs.getString("addresses_$email", "") ?: ""
        if (raw.isEmpty()) {
            return listOf(
                SavedAddress("addr_demo", "Home", "Anjel Customer", "+91 94140 XXXXX", "12, Sweet Rose Street, Malviya Nagar", "Jaipur", "Rajasthan", "302017")
            )
        }
        val list = mutableListOf<SavedAddress>()
        raw.split(";;").forEach { part ->
            if (part.isNotEmpty()) {
                val fields = part.split("||")
                if (fields.size >= 8) {
                    list.add(SavedAddress(fields[0], fields[1], fields[2], fields[3], fields[4], fields[5], fields[6], fields[7]))
                }
            }
        }
        return list
    }

    private fun saveAddresses(email: String, list: List<SavedAddress>) {
        val raw = list.joinToString(";;") { addr ->
            "${addr.id}||${addr.addressType}||${addr.fullName}||${addr.phone}||${addr.addressLine}||${addr.city}||${addr.state}||${addr.pincode}"
        }
        sharedPrefs.edit().putString("addresses_$email", raw).apply()
    }

    private fun loadOrders(email: String): List<OrderRecord> {
        val raw = sharedPrefs.getString("orders_$email", "") ?: ""
        if (raw.isEmpty()) {
            return listOf(
                OrderRecord("ORD-8921", "Anjel Hydrating Matte Lipstick x 1, Aesthetic Softcover Notebook x 1", 348, 0, 348, "2026-05-28 12:45", "Delivered")
            )
        }
        val list = mutableListOf<OrderRecord>()
        raw.split(";;").forEach { part ->
            if (part.isNotEmpty()) {
                val fields = part.split("||")
                if (fields.size >= 7) {
                    list.add(OrderRecord(fields[0], fields[1], fields[2].toIntOrNull() ?: 0, fields[3].toIntOrNull() ?: 0, fields[4].toIntOrNull() ?: 0, fields[5], fields[6]))
                }
            }
        }
        return list
    }

    private fun saveOrders(email: String, list: List<OrderRecord>) {
        val raw = list.joinToString(";;") { ord ->
            "${ord.id}||${ord.itemsSummary}||${ord.subtotal}||${ord.shippingCharge}||${ord.totalAmount}||${ord.date}||${ord.status}"
        }
        sharedPrefs.edit().putString("orders_$email", raw).apply()
    }

    fun addSavedAddress(type: String, fullName: String, phone: String, line: String, city: String, pincode: String) {
        val user = _currentUser.value ?: return
        val newAddress = SavedAddress(
            id = "addr_${System.currentTimeMillis()}",
            addressType = type,
            fullName = fullName,
            phone = phone,
            addressLine = line,
            city = city,
            pincode = pincode
        )
        val current = loadAddresses(user.email).toMutableList()
        current.add(newAddress)
        saveAddresses(user.email, current)
        _userAddresses.value = current
    }

    fun deleteSavedAddress(addressId: String) {
        val user = _currentUser.value ?: return
        val current = loadAddresses(user.email).filter { it.id != addressId }
        saveAddresses(user.email, current)
        _userAddresses.value = current
    }

    private val _globalOrders = MutableStateFlow<List<OrderRecord>>(emptyList())
    val globalOrders: StateFlow<List<OrderRecord>> = _globalOrders.asStateFlow()

    private fun loadGlobalOrders(): List<OrderRecord> {
        val raw = sharedPrefs.getString("global_orders", "") ?: ""
        if (raw.isEmpty()) {
            return listOf(
                OrderRecord("ORD-8921", "Anjel Hydrating Matte Lipstick x 1, Aesthetic Softcover Notebook x 1", 348, 0, 348, "2026-05-28 12:45", "Delivered", "demo@anjel.com", "Cash on Delivery", "Home - Anjel Customer, Jaipur")
            )
        }
        val list = mutableListOf<OrderRecord>()
        raw.split(";;").forEach { part ->
            if (part.isNotEmpty()) {
                val fields = part.split("||")
                if (fields.size >= 10) {
                    list.add(OrderRecord(
                        id = fields[0],
                        itemsSummary = fields[1],
                        subtotal = fields[2].toIntOrNull() ?: 0,
                        shippingCharge = fields[3].toIntOrNull() ?: 0,
                        totalAmount = fields[4].toIntOrNull() ?: 0,
                        date = fields[5],
                        status = fields[6],
                        customerEmail = fields[7],
                        paymentMethod = fields[8],
                        addressSummary = fields[9]
                    ))
                } else if (fields.size >= 7) {
                    list.add(OrderRecord(
                        id = fields[0],
                        itemsSummary = fields[1],
                        subtotal = fields[2].toIntOrNull() ?: 0,
                        shippingCharge = fields[3].toIntOrNull() ?: 0,
                        totalAmount = fields[4].toIntOrNull() ?: 0,
                        date = fields[5],
                        status = fields[6]
                    ))
                }
            }
        }
        return list
    }

    private fun saveGlobalOrders(list: List<OrderRecord>) {
        val raw = list.joinToString(";;") { ord ->
            "${ord.id}||${ord.itemsSummary}||${ord.subtotal}||${ord.shippingCharge}||${ord.totalAmount}||${ord.date}||${ord.status}||${ord.customerEmail}||${ord.paymentMethod}||${ord.addressSummary}"
        }
        sharedPrefs.edit().putString("global_orders", raw).apply()
    }

    fun recordOrderHistoryAfterCheckout(paymentMethod: String = "Cash on Delivery", addressSummary: String = "Store Pick Up") {
        val user = _currentUser.value
        val userEmail = user?.email ?: "guest@anjel.com"
        val items = _cartMap.value.values.toList()
        if (items.isEmpty()) return
        
        val subtotal = items.sumOf { it.product.price * it.quantity }
        val shipping = if (subtotal >= 300) 0 else 40
        val total = subtotal + shipping
        
        val summary = items.joinToString(", ") { "${it.product.name} x ${it.quantity}" }
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val dateStr = formatter.format(Date())
        
        val orderId = "ORD-${(10000..99999).random()}"
        val newOrder = OrderRecord(
            id = orderId,
            itemsSummary = summary,
            subtotal = subtotal,
            shippingCharge = shipping,
            totalAmount = total,
            date = dateStr,
            status = "Processing",
            customerEmail = userEmail,
            paymentMethod = paymentMethod,
            addressSummary = addressSummary
        )
        
        if (user != null) {
            val currentOrders = loadOrders(user.email).toMutableList()
            currentOrders.add(0, newOrder)
            saveOrders(user.email, currentOrders)
            _userOrders.value = currentOrders
        }
        
        val globalList = loadGlobalOrders().toMutableList()
        globalList.add(0, newOrder)
        saveGlobalOrders(globalList)
        _globalOrders.value = globalList
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        val allOrds = loadGlobalOrders().toMutableList()
        val index = allOrds.indexOfFirst { it.id == orderId }
        if (index != -1) {
            val oldOrd = allOrds[index]
            val updated = oldOrd.copy(status = newStatus)
            allOrds[index] = updated
            saveGlobalOrders(allOrds)
            _globalOrders.value = allOrds
            
            val userEmail = oldOrd.customerEmail
            val userOrds = loadOrders(userEmail).toMutableList()
            val userIndex = userOrds.indexOfFirst { it.id == orderId }
            if (userIndex != -1) {
                userOrds[userIndex] = userOrds[userIndex].copy(status = newStatus)
                saveOrders(userEmail, userOrds)
                
                if (_currentUser.value?.email == userEmail) {
                    _userOrders.value = userOrds
                }
            }
        }
    }

    // --- Wishlist Management ---
    private val _wishlist = MutableStateFlow<Set<String>>(emptySet())
    val wishlist: StateFlow<Set<String>> = _wishlist.asStateFlow()

    fun toggleWishlist(productId: String) {
        val current = _wishlist.value.toMutableSet()
        if (current.contains(productId)) {
            current.remove(productId)
        } else {
            current.add(productId)
        }
        _wishlist.value = current
        sharedPrefs.edit().putStringSet("wishlist_ids", current).apply()
    }

    // --- Reviews State & Helpers ---
    private val _reviews = MutableStateFlow<List<Review>>(emptyList())
    val reviews: StateFlow<List<Review>> = _reviews.asStateFlow()

    private fun loadReviews(): List<Review> {
        val raw = sharedPrefs.getString("product_reviews", "") ?: ""
        if (raw.isEmpty()) {
            val defaultList = listOf(
                Review("c1", "Priya Sharma", "priya@gmail.com", 5, "Unbelievable quality! The Pink Rose color is rich and matte-finish stays all day. Highly recommended!", "2026-05-28"),
                Review("c1", "Sneha Patel", "sneha@gmail.com", 4, "Slightly dry but the shading is absolutely gorgeous and doesn't smudge.", "2026-05-25"),
                Review("s1", "Aman Verma", "aman@outlook.com", 5, "Very smooth pages, gel ink doesn't bleed through. Perfect for daily sketches.", "2026-05-27"),
                Review("s2", "Riya Sen", "riya@yahoo.com", 5, "These pastel pens are incredibly pretty and fluid. Smudge-free!", "2026-05-26"),
                Review("c3", "Neha Kapoor", "neha@gmail.com", 4, "Extremely hydrating face cream. Gives a fresh dewy finish naturally.", "2026-05-24")
            )
            saveReviews(defaultList)
            return defaultList
        }
        val list = mutableListOf<Review>()
        raw.split(";;;").forEach { part ->
            if (part.isNotEmpty()) {
                val fields = part.split("|||")
                if (fields.size >= 6) {
                    list.add(Review(fields[0], fields[1], fields[2], fields[3].toIntOrNull() ?: 5, fields[4], fields[5]))
                }
            }
        }
        return list
    }

    private fun saveReviews(list: List<Review>) {
        val raw = list.joinToString(";;;") { rev ->
            "${rev.productId}|||${rev.userName}|||${rev.userEmail}|||${rev.rating}|||${rev.comment}|||${rev.date}"
        }
        sharedPrefs.edit().putString("product_reviews", raw).apply()
    }

    fun submitReview(productId: String, rating: Int, comment: String) {
        val user = _currentUser.value
        val userName = user?.name ?: "Guest Shopper"
        val userEmail = user?.email ?: "guest@anjel.com"
        
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateStr = formatter.format(Date())
        
        val newReview = Review(
            productId = productId,
            userName = userName,
            userEmail = userEmail,
            rating = rating,
            comment = comment,
            date = dateStr
        )
        
        val current = _reviews.value.toMutableList()
        current.add(0, newReview)
        _reviews.value = current
        saveReviews(current)
    }

    fun getProductRatingAndCount(product: Product): Pair<Float, Int> {
        val prodReviews = _reviews.value.filter { it.productId == product.id }
        if (prodReviews.isEmpty()) return Pair(product.rating, 0)
        val avg = prodReviews.sumOf { it.rating }.toFloat() / prodReviews.size
        return Pair(avg, prodReviews.size)
    }

    private fun loadProducts(): List<Product> {
        val raw = sharedPrefs.getString("store_products", "") ?: ""
        if (raw.isEmpty()) {
            saveProducts(ProductData.sampleProducts)
            return ProductData.sampleProducts
        }
        val list = mutableListOf<Product>()
        raw.split(";;;").forEach { part ->
            if (part.isNotEmpty()) {
                val fields = part.split("|||")
                if (fields.size >= 8) {
                    list.add(
                        Product(
                            id = fields[0],
                            name = fields[1],
                            category = fields[2],
                            price = fields[3].toIntOrNull() ?: 100,
                            description = fields[4],
                            imageUrl = fields[5],
                            rating = fields[6].toFloatOrNull() ?: 4.5f,
                            isFeatured = fields[7].toBoolean(),
                            packSize = if (fields.size >= 9) fields[8] else "1 Unit"
                        )
                    )
                }
            }
        }
        return list
    }

    private fun saveProducts(list: List<Product>) {
        val raw = list.joinToString(";;;") { prod ->
            "${prod.id}|||${prod.name}|||${prod.category}|||${prod.price}|||${prod.description}|||${prod.imageUrl}|||${prod.rating}|||${prod.isFeatured}|||${prod.packSize}"
        }
        sharedPrefs.edit().putString("store_products", raw).apply()
    }

    fun addProduct(name: String, category: String, price: Int, description: String, imageUrl: String, packSize: String, isFeatured: Boolean) {
        val newProduct = Product(
            id = "p_${System.currentTimeMillis()}",
            name = name.trim(),
            category = category.trim(),
            price = price,
            description = description.trim(),
            imageUrl = imageUrl.trim().ifEmpty { "https://images.unsplash.com/photo-1512496015851-a90fb38ba796?auto=format&fit=crop&w=600&q=80" },
            rating = 4.5f,
            isFeatured = isFeatured,
            packSize = packSize.trim().ifEmpty { "1 Unit" }
        )
        val current = _products.value.toMutableList()
        current.add(0, newProduct)
        _products.value = current
        saveProducts(current)
    }

    fun updateProduct(updatedProduct: Product) {
        val current = _products.value.toMutableList()
        val index = current.indexOfFirst { it.id == updatedProduct.id }
        if (index != -1) {
            current[index] = updatedProduct
            _products.value = current
            saveProducts(current)
        }
    }

    fun deleteProduct(productId: String) {
        val current = _products.value.filter { it.id != productId }
        _products.value = current
        saveProducts(current)
    }

    init {
        // Initialize Products
        _products.value = loadProducts()
        // Initialize Wishlist
        val savedWishlist = sharedPrefs.getStringSet("wishlist_ids", emptySet()) ?: emptySet()
        _wishlist.value = savedWishlist
        // Initialize Reviews
        _reviews.value = loadReviews()
        // Initialize Global Orders
        _globalOrders.value = loadGlobalOrders()
        // Register standard demo account for instant ease of evaluation
        registerUser("Demo User", "demo@anjel.com", "password")
        // Register Admin account for evaluation
        registerUser("Anjel Administrator", "admin@anjel.com", "admin")
        logoutUser() // keeps user logged-out by default
    }

    // --- End of Additional States ---

    // WhatsApp Configuration: default to a typical Indian format placeholders, allowing live override
    private val _whatsAppNumber = MutableStateFlow(
        sharedPrefs.getString("whatsapp_number", "+919414000000") ?: "+919414000000"
    )
    val whatsAppNumber: StateFlow<String> = _whatsAppNumber.asStateFlow()

    // Filters & Queries
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Shopping Cart Map of <ProductId, CartItem>
    private val _cartMap = MutableStateFlow<Map<String, CartItem>>(emptyMap())
    
    val cartItems: StateFlow<List<CartItem>> = _cartMap.map { map ->
        map.values.toList().sortedBy { it.product.id }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Filtered Products State Flow
    val filteredProducts = combine(_products, _searchQuery, _selectedCategory) { list, query, category ->
        list.filter { product ->
            val matchesQuery = product.name.contains(query, ignoreCase = true) || 
                               product.description.contains(query, ignoreCase = true)
            val matchesCategory = category == "All" || product.category.equals(category, ignoreCase = true)
            matchesQuery && matchesCategory
        }
    }

    // Featured items
    val featuredProducts = _products.map { list ->
        list.filter { it.isFeatured }
    }

    // Subtotal Calculation
    val cartSubtotal = cartItems.map { items ->
        items.sumOf { it.product.price * it.quantity }
    }

    // Update target WhatsApp number
    fun updateWhatsAppNumber(number: String) {
        val cleaned = number.trim()
        _whatsAppNumber.value = cleaned
        sharedPrefs.edit().putString("whatsapp_number", cleaned).apply()
    }

    // Add product to cart
    fun addToCart(product: Product) {
        val currentMap = _cartMap.value.toMutableMap()
        val existingItem = currentMap[product.id]
        if (existingItem != null) {
            currentMap[product.id] = existingItem.copy(quantity = existingItem.quantity + 1)
        } else {
            currentMap[product.id] = CartItem(product = product, quantity = 1)
        }
        _cartMap.value = currentMap
    }

    // Increment item quantity in cart
    fun incrementCartItem(product: Product) {
        addToCart(product)
    }

    // Decrement item quantity in cart
    fun decrementCartItem(product: Product) {
        val currentMap = _cartMap.value.toMutableMap()
        val existingItem = currentMap[product.id] ?: return
        if (existingItem.quantity > 1) {
            currentMap[product.id] = existingItem.copy(quantity = existingItem.quantity - 1)
        } else {
            currentMap.remove(product.id)
        }
        _cartMap.value = currentMap
    }

    // Completely remove item from cart
    fun removeFromCart(product: Product) {
        val currentMap = _cartMap.value.toMutableMap()
        currentMap.remove(product.id)
        _cartMap.value = currentMap
    }

    // Clear cart entirely
    fun clearCart() {
        _cartMap.value = emptyMap()
    }

    // Update filters
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    // Core Method: Generates pre-formatted WhatsApp text and fires INTENT
    fun checkoutWithWhatsApp(context: Context, paymentMethod: String = "Cash on Delivery", addressSummary: String = "Default Store Pickup") {
        val items = _cartMap.value.values.toList()
        if (items.isEmpty()) return

        // Record locally for logged-in user before sending
        recordOrderHistoryAfterCheckout(paymentMethod, addressSummary)

        val subtotal = items.sumOf { it.product.price * it.quantity }
        val shipping = if (subtotal >= 300) 0 else 40
        val total = subtotal + shipping

        val builder = StringBuilder()
        builder.append("🛍️ *NEW ORDER - ANJEL COSMETIC & STATIONERY SHOP*\n")
        builder.append("-----------------------------\n\n")
        builder.append("Hi Anjel Shop, I would like to place an order:\n\n")
        
        val user = _currentUser.value
        builder.append("👤 *Customer Details:*\n")
        builder.append("   Name: ${user?.name ?: "Guest Shopper"}\n")
        builder.append("   Email: ${user?.email ?: "guest@anjel.com"}\n\n")
        
        builder.append("📍 *Delivery Address:*\n")
        builder.append("   $addressSummary\n\n")
        
        builder.append("💳 *Payment Mode:* $paymentMethod\n\n")
        
        builder.append("🛒 *Order Items:*\n")

        items.forEachIndexed { index, item ->
            val productPrice = item.product.price * item.quantity
            builder.append("${index + 1}. *${item.product.name}*\n")
            builder.append("   Quantity: ${item.quantity} | Price: ₹${item.product.price} each\n")
            if (item.product.packSize.isNotEmpty()) {
                builder.append("   Spec: ${item.product.packSize}\n")
            }
            builder.append("   Subtotal: *₹$productPrice*\n\n")
        }

        builder.append("-----------------------------\n")
        builder.append("Items Subtotal: *₹$subtotal*\n")
        builder.append("Shipping Delivery: ${if (shipping == 0) "*FREE*" else "₹$shipping"}\n")
        builder.append("💰 *TOTAL PAYABLE: ₹$total*\n\n")
        builder.append("⚠️ _Policy Note: No Refund / No Exchange applied._\n")
        builder.append("Thank you! Please process my order and dispatch.")

        val message = builder.toString()
        val formattedNumber = _whatsAppNumber.value.replace("+", "").replace(" ", "").trim()

        try {
            val url = "https://api.whatsapp.com/send?phone=$formattedNumber&text=" + URLEncoder.encode(message, "UTF-8")
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(url)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback generic send
            val textIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(textIntent, "Order via WhatsApp"))
        }
    }
}
