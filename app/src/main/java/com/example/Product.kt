package com.example

data class Product(
    val id: String,
    val name: String,
    val category: String, // "Cosmetic" or "Stationery"
    val price: Int,       // Price in INR (₹)
    val description: String,
    val imageUrl: String,
    val rating: Float = 4.5f,
    val isFeatured: Boolean = false,
    val packSize: String = "" // e.g. "Pack of 5", "50ml", "1 unit"
)

data class CartItem(
    val product: Product,
    val quantity: Int
)

object ProductData {
    val sampleProducts = listOf(
        // Cosmetics
        Product(
            id = "c1",
            name = "Anjel Hydrating Matte Lipstick",
            category = "Cosmetics",
            price = 249,
            description = "Rich, long-lasting matte lipstick enriched with Vitamin E. Provides smooth, smudge-proof velvet rose color for up to 12 hours.",
            imageUrl = "https://images.unsplash.com/photo-1586495777744-4413f21062fa?auto=format&fit=crop&w=600&q=80",
            rating = 4.8f,
            isFeatured = true,
            packSize = "Rose Nude, 4.2g"
        ),
        Product(
            id = "c2",
            name = "Anjel Intense Black Kajal",
            category = "Cosmetics",
            price = 149,
            description = "Smudge-proof and waterproof intense black kajal. Nourished with Almond oil for safe, all-day mesmerizing eyes.",
            imageUrl = "https://images.unsplash.com/photo-1631214524020-5e184106d93d?auto=format&fit=crop&w=600&q=80",
            rating = 4.6f,
            isFeatured = true,
            packSize = "Midnight Black, 1.2g"
        ),
        Product(
            id = "c3",
            name = "Glow Revitalizing Face Cream",
            category = "Cosmetics",
            price = 299,
            description = "Deep skin nourishing cream with Hyaluronic Acid and Rosewater extracts. Instantly hydrates dry skin leaving a natural glowing finish.",
            imageUrl = "https://images.unsplash.com/photo-1601049541289-9b1b7bbbfe19?auto=format&fit=crop&w=600&q=80",
            rating = 4.7f,
            isFeatured = true,
            packSize = "50ml"
        ),
        Product(
            id = "c4",
            name = "Premium Rose Glow Face Serum",
            category = "Cosmetics",
            price = 349,
            description = "Ultra-rich anti-aging beauty oil formulated with Rosehip extracts. Evens skin tone, fights dullness, and gives a brilliant glass-skin finish.",
            imageUrl = "https://images.unsplash.com/photo-1608248597279-f99d160bfcbc?auto=format&fit=crop&w=600&q=80",
            rating = 4.9f,
            isFeatured = false,
            packSize = "30ml"
        ),
        Product(
            id = "c5",
            name = "Velvet Blush & Highlight Palette",
            category = "Cosmetics",
            price = 399,
            description = "A versatile 4-in-1 powder blush and shimmer highlighter compact. Smoothly blendable formulation suitable for all warm Indian skin tones.",
            imageUrl = "https://images.unsplash.com/photo-1596462502278-27bfdc403348?auto=format&fit=crop&w=600&q=80",
            rating = 4.5f,
            isFeatured = false,
            packSize = "8.5g"
        ),
        
        // Stationery
        Product(
            id = "s1",
            name = "Aesthetic Softcover Notebook",
            category = "Stationery",
            price = 99,
            description = "Aesthetic minimal notebook featuring ink-friendly 80 GSM line paper. Durable stitched spine perfect for school notes, journaling, or sketches.",
            imageUrl = "https://images.unsplash.com/photo-1544816155-12df9643f363?auto=format&fit=crop&w=600&q=80",
            rating = 4.5f,
            isFeatured = true,
            packSize = "A5 Size, 160 Pages"
        ),
        Product(
            id = "s2",
            name = "Pastel Gel Ink Pens Kit",
            category = "Stationery",
            price = 120,
            description = "Super-fluid gel pens set in beautiful aesthetic pastel casing. Fast-drying waterproof black and blue inks for smudge-free exam writing.",
            imageUrl = "https://images.unsplash.com/photo-1583485088034-697b5bc54ccd?auto=format&fit=crop&w=600&q=80",
            rating = 4.7f,
            isFeatured = true,
            packSize = "Set of 6"
        ),
        Product(
            id = "s3",
            name = "Artist Matte Wooden Pencils",
            category = "Stationery",
            price = 80,
            description = "Premium wood drawing and writing pencils. Break-resistant dark graphite HB lead with non-toxic, eco-friendly matte black casing.",
            imageUrl = "https://images.unsplash.com/photo-1513542789411-b6a5d4f31634?auto=format&fit=crop&w=600&q=80",
            rating = 4.4f,
            isFeatured = false,
            packSize = "Pack of 10 HB"
        ),
        Product(
            id = "s4",
            name = "Gradient Pastel Sticky Notes",
            category = "Stationery",
            price = 60,
            description = "High-quality writeable sticky pads designed with high quality strong adhesive. Excellent for annotating books, organizing journals, and reminders.",
            imageUrl = "https://images.unsplash.com/photo-1606166187734-a326552a4175?auto=format&fit=crop&w=600&q=80",
            rating = 4.6f,
            isFeatured = false,
            packSize = "300 Sheets (3 Colors)"
        ),
        Product(
            id = "s5",
            name = "Multifunction Plastic Desk Organizer",
            category = "Stationery",
            price = 199,
            description = "Spacious multi-compartment pen holder and makeup container. Declutters study desktables and vanities elegantly.",
            imageUrl = "https://images.unsplash.com/photo-1513151233558-d860c5398176?auto=format&fit=crop&w=600&q=80",
            rating = 4.8f,
            isFeatured = false,
            packSize = "White, 4 Grid Sections"
        )
    )
}

data class Review(
    val productId: String,
    val userName: String,
    val userEmail: String,
    val rating: Int,
    val comment: String,
    val date: String
)

data class SavedAddress(
    val id: String,
    val addressType: String, // e.g. "Home", "Office"
    val fullName: String,
    val phone: String,
    val addressLine: String,
    val city: String,
    val state: String = "Rajasthan",
    val pincode: String
)

data class OrderRecord(
    val id: String,
    val itemsSummary: String,
    val subtotal: Int,
    val shippingCharge: Int,
    val totalAmount: Int,
    val date: String,
    val status: String = "Processing",
    val customerEmail: String = "demo@anjel.com",
    val paymentMethod: String = "Cash on Delivery",
    val addressSummary: String = "Store Pick Up"
)

data class User(
    val name: String,
    val email: String,
    val password: String
)

