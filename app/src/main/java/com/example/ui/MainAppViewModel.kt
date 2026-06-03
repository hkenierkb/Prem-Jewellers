package com.example.ui

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiAdvisor
import com.example.data.*
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainAppViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PremRepository
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(application)

    // Room Database Observables (Mandated Repository Flow updates)
    val activeUser: StateFlow<RegisteredUser?>
    val jewelList: StateFlow<List<JewelItem>>
    val wishingDesignsList: StateFlow<List<WishingDesign>>
    val wishlistItems: StateFlow<List<WishlistItem>>
    val appointments: StateFlow<List<AppointmentBooking>>
    val chatMessages: StateFlow<List<LiveChatMessage>>
    val allReviews: StateFlow<List<CustomerReview>>
    val notifications: StateFlow<List<AppNotification>>

    // Owner / Jeweller Mode State
    val isOwnerMode = MutableStateFlow(false)
    val passcodeErrorStatus = MutableStateFlow("")

    // Live UI State
    val selectedJewel = MutableStateFlow<JewelItem?>(null)
    val arZoom = MutableStateFlow(1.0f)
    val arOffsetX = MutableStateFlow(0f)
    val arOffsetY = MutableStateFlow(0f)
    val arRotation = MutableStateFlow(0f)

    // User selected fit room photoUri
    val fitRoomUserPhotoUri = MutableStateFlow<String?>(null)

    // Selected Try-On Background Model Frame
    val selectedModelIndex = MutableStateFlow(0)
    
    // Gemini Advisor State
    val geminiStatus = MutableStateFlow("Request styling advice with the button below.")
    val isGeminiLoading = MutableStateFlow(false)

    // Active Location coordinates
    val userLatitude = MutableStateFlow(28.6139) // Default: New Delhi
    val userLongitude = MutableStateFlow(77.2090)
    val locationStatus = MutableStateFlow("Tap 'Capture GPS' to update location.")

    // Store Location definitions
    val showrooms = listOf(
        Showroom("Prem Heritage Flagship", "Connaught Place, Regal Building, New Delhi", 28.6304, 77.2177, "9:00 AM - 8:30 PM", "Yes, Valet Parking available"),
        Showroom("Prem Diamond Salon", "South Extension II, Main Market, New Delhi", 28.5684, 77.2140, "10:00 AM - 9:00 PM", "Yes, Free Basement Parking"),
        Showroom("Prem Imperial Emporio", "DLF Emporio, Vasant Kunj, New Delhi", 28.5422, 77.1561, "11:00 AM - 9:30 PM", "Yes, Premium Mall Parking")
    )

    // Selected Showroom for Details Screen
    val selectedShowroom = MutableStateFlow<Showroom>(showrooms.first())

    // --- Search, Filtering & Categorization State ---
    val searchQuery = MutableStateFlow("")
    val filterCategory = MutableStateFlow("All") // "All", "Necklace", "Earring", "Tiara", "Bracelet", "Ring"
    val filterOccasion = MutableStateFlow("All") // "All", "Wedding", "Daily Wear", "Gifting"
    val filterPurity = MutableStateFlow("All") // "All", "18K", "20K", "22K"
    val filterMaxPrice = MutableStateFlow(1500000.0) // Maximum budget selection
    val filterMaxWeight = MutableStateFlow(120.0) // Weight in grams
    val filterStyle = MutableStateFlow("All") // "All", "Antique", "Kundan", "Polki", "Solitaire", "Pearl"

    // --- Product 360 View & Media Simulation ---
    val viewDegrees360 = MutableStateFlow(0f)
    val currentImageIndex = MutableStateFlow(0)

    // --- Comparison Module State ---
    val comparisonList = MutableStateFlow<List<JewelItem>>(emptyList())
    val showComparisonOverlay = MutableStateFlow(false)

    // --- AI Face Analyzer & Personalized Recommendations ---
    val aiFaceShape = MutableStateFlow("Round") // "Round", "Oval", "Heart", "Square"
    val aiSkinTone = MutableStateFlow("Warm Gold") // "Fair Rose", "Warm Gold", "Wheatish", "Dusk Bronze"
    val aiBudgetSelection = MutableStateFlow(500000.0)
    val aiOccasionSelection = MutableStateFlow("Grand Bridal")
    val aiAnalysisResult = MutableStateFlow("")
    val aiRecommendationLoading = MutableStateFlow(false)

    init {
        val database = PremDatabase.getDatabase(application)
        repository = PremRepository(database)

        // Bind DB Flows to StateFlows
        activeUser = repository.activeUser.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
        jewelList = repository.allJewels.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        wishingDesignsList = repository.allWishingDesigns.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        wishlistItems = repository.allWishlistItems.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        appointments = repository.allAppointments.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        chatMessages = repository.allMessages.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        allReviews = repository.allReviews.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        notifications = repository.allNotifications.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Ensure default elements in database
        viewModelScope.launch {
            repository.ensurePrepopulated()
            // Set first item as default for try-on
            repository.allJewels.collectLatest { list ->
                if (list.isNotEmpty() && selectedJewel.value == null) {
                    selectedJewel.value = list.first()
                }
            }
        }
    }

    // --- Filter Helper ---
    val filteredCatalogList: StateFlow<List<JewelItem>> by lazy {
        combine(
            listOf(
                jewelList,
                searchQuery,
                filterCategory,
                filterOccasion,
                filterPurity,
                filterMaxPrice,
                filterMaxWeight,
                filterStyle
            )
        ) { array ->
            val list = array[0] as List<JewelItem>
            val query = array[1] as String
            val category = array[2] as String
            val occasion = array[3] as String
            val purity = array[4] as String
            val maxPrice = array[5] as Double
            val maxWeight = array[6] as Double
            val style = array[7] as String

            list.filter { item ->
                val matchesQuery = query.isBlank() || item.name.contains(query, ignoreCase = true) || item.description.contains(query, ignoreCase = true)
                val matchesCategory = category == "All" || item.category.lowercase() == category.lowercase()
                
                // Occasion matching check
                val matchesOccasion = occasion == "All" || when (occasion) {
                    "Wedding" -> item.price > 300000 || item.name.lowercase().contains("empress") || item.name.lowercase().contains("bridal") || item.name.lowercase().contains("kundan")
                    "Daily Wear" -> item.price <= 200000 && !item.name.lowercase().contains("empress")
                    "Gifting" -> item.price in 50000.0..300000.0
                    else -> true
                }

                // Purity check (Simulated gold purities)
                val purityLevel = getSimulatedPurity(item)
                val matchesPurity = purity == "All" || purityLevel == purity

                // Budget filter
                val matchesBudget = item.price <= maxPrice

                // Weight check (Simulated weights matching price tier)
                val weightGrams = getSimulatedWeight(item)
                val matchesWeight = weightGrams <= maxWeight

                // Style check
                val matchesStyle = style == "All" || item.name.contains(style, ignoreCase = true) || item.description.contains(style, ignoreCase = true)

                matchesQuery && matchesCategory && matchesOccasion && matchesPurity && matchesBudget && matchesWeight && matchesStyle
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun getSimulatedPurity(item: JewelItem): String {
        return when {
            item.name.contains("Empress", ignoreCase = true) -> "22K"
            item.name.contains("Kohinoor", ignoreCase = true) || item.name.contains("Mughal", ignoreCase = true) -> "22K"
            item.price > 350000.0 -> "22K"
            item.price > 200000.0 -> "20K"
            else -> "18K"
        }
    }

    fun getSimulatedWeight(item: JewelItem): Double {
        return (item.price / 8500.0).coerceAtLeast(8.0).coerceAtMost(100.0)
    }

    // --- Search Query Actions & Voice Search ---
    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun parseAndApplyVoiceCommand(spokenPhrase: String): String {
        val phrase = spokenPhrase.lowercase(Locale.ROOT)
        var appliedFeedback = "Applied filters for: "
        var appliedAny = false

        // Parse Categories: bridal necklace, jhumka, earrings, ring, tiara, bangles
        if (phrase.contains("necklace") || phrase.contains("हार")) {
            filterCategory.value = "Necklace"
            appliedFeedback += "Necklaces; "
            appliedAny = true
        } else if (phrase.contains("earring") || phrase.contains("jhumka") || phrase.contains("झुमके")) {
            filterCategory.value = "Earring"
            appliedFeedback += "Earrings; "
            appliedAny = true
        } else if (phrase.contains("bangle") || phrase.contains("kada") || phrase.contains("bracelet") || phrase.contains("कड़ा")) {
            filterCategory.value = "Bracelet"
            appliedFeedback += "Bracelets; "
            appliedAny = true
        } else if (phrase.contains("ring") || phrase.contains("solitaire") || phrase.contains("अंगूठी")) {
            filterCategory.value = "Ring"
            appliedFeedback += "Rings; "
            appliedAny = true
        } else if (phrase.contains("tiara") || phrase.contains("crown") || phrase.contains("ताज")) {
            filterCategory.value = "Tiara"
            appliedFeedback += "Tiaras; "
            appliedAny = true
        }

        // Parse Budget constraints: e.g. "under 1 lakh" (100,000), "under 5 lakh" (500,000), "under 3 lakh"
        if (phrase.contains("under 1 lakh") || phrase.contains("१ लाख से कम")) {
            filterMaxPrice.value = 100000.0
            appliedFeedback += "Limit ₹1 Lakh; "
            appliedAny = true
        } else if (phrase.contains("under 2 lakh") || phrase.contains("२ लाख से कम")) {
            filterMaxPrice.value = 200000.0
            appliedFeedback += "Limit ₹2 Lakhs; "
            appliedAny = true
        } else if (phrase.contains("under 3 lakh") || phrase.contains("३ लाख से कम")) {
            filterMaxPrice.value = 300000.0
            appliedFeedback += "Limit ₹3 Lakhs; "
            appliedAny = true
        } else if (phrase.contains("under 5 lakh") || phrase.contains("५ लाख से कम")) {
            filterMaxPrice.value = 500000.0
            appliedFeedback += "Limit ₹5 Lakhs; "
            appliedAny = true
        }

        // Parse Purity: "22k", "18k", "24k"
        if (phrase.contains("22k") || phrase.contains("22 कैरेट")) {
            filterPurity.value = "22K"
            appliedFeedback += "Purity 22K; "
            appliedAny = true
        } else if (phrase.contains("24k") || phrase.contains("24 कैरेट")) {
            filterPurity.value = "22K"
            appliedFeedback += "Purity 22K (Mapped from 24K); "
            appliedAny = true
        } else if (phrase.contains("18k") || phrase.contains("18 कैरेट")) {
            filterPurity.value = "18K"
            appliedFeedback += "Purity 18K; "
            appliedAny = true
        }

        // Set search query fallback if no structural keywords hit
        if (!appliedAny) {
            searchQuery.value = spokenPhrase
            return "Searching for: \"$spokenPhrase\""
        } else {
            searchQuery.value = "" // Reset standard search so filters take priority
        }
        return appliedFeedback
    }

    // --- Interactive Try-On Helpers ---
    fun selectJewel(jewel: JewelItem) {
        selectedJewel.value = jewel
        geminiStatus.value = "Request styling advice with the button below."
        
        val cat = jewel.category.lowercase()
        when {
            cat.contains("necklace") || cat.contains("choker") || cat.contains("mangalsutra") || cat.contains("set") -> {
                selectedModelIndex.value = 1 // Bridal Collar
                arZoom.value = 1.15f
                arOffsetX.value = 0f
                arOffsetY.value = 110f // Perfect neck placement
                arRotation.value = 0f
            }
            cat.contains("earring") || cat.contains("stud") || cat.contains("jhumka") || cat.contains("nose") -> {
                selectedModelIndex.value = 2 // Earlobe Showcase
                arZoom.value = 1.0f
                arOffsetX.value = 0f
                arOffsetY.value = -30f // Perfect ear lobe placement
                arRotation.value = 0f
            }
            cat.contains("tiara") || cat.contains("crown") || cat.contains("tikka") -> {
                selectedModelIndex.value = 0 // Neck Portrait
                arZoom.value = 0.9f
                arOffsetX.value = 0f
                arOffsetY.value = -230f // Perfect forehead placement
                arRotation.value = 0f
            }
            cat.contains("ring") -> {
                selectedModelIndex.value = 3 // Wrist & Hand
                arZoom.value = 0.75f
                arOffsetX.value = 35f
                arOffsetY.value = 135f // Perfect finger ring placement
                arRotation.value = -12f
            }
            cat.contains("bracelet") || cat.contains("bangle") || cat.contains("kada") -> {
                selectedModelIndex.value = 3 // Wrist & Hand
                arZoom.value = 1.05f
                arOffsetX.value = -45f
                arOffsetY.value = -20f // Perfect wrist bracelet placement
                arRotation.value = 25f
            }
            else -> {
                selectedModelIndex.value = 0
                arZoom.value = 1.0f
                arOffsetX.value = 0f
                arOffsetY.value = 0f
                arRotation.value = 0f
            }
        }
    }

    fun addCustomJewel(name: String, category: String, description: String, price: Double, path: String?, themeColor: Long) {
        viewModelScope.launch {
            val newItem = JewelItem(
                name = name,
                description = description,
                category = category,
                price = price,
                isCustom = true,
                imagePath = path,
                fallbackColor = themeColor
            )
            repository.insertJewel(newItem)
            selectedJewel.value = newItem
        }
    }

    fun deleteJewelItem(jewel: JewelItem) {
        viewModelScope.launch {
            repository.deleteJewel(jewel)
            if (selectedJewel.value?.id == jewel.id) {
                selectedJewel.value = jewelList.value.firstOrNull { it.id != jewel.id }
            }
        }
    }

    // --- Wishlist Management ---
    fun toggleWishlist(jewel: JewelItem, collectionName: String = "My Favorites") {
        viewModelScope.launch {
            val existing = wishlistItems.value.firstOrNull { it.jewelId == jewel.id }
            if (existing != null) {
                repository.deleteWishlist(existing)
                // Add simulated notification of item removed
                triggerPushNotification("Wishlist Updated", "\"${jewel.name}\" removed from collections.", "reminder")
            } else {
                val wish = WishlistItem(
                    jewelId = jewel.id,
                    jewelName = jewel.name,
                    jewelPrice = jewel.price,
                    jewelCategory = jewel.category,
                    jewelFallbackColor = jewel.fallbackColor,
                    jewelImagePath = jewel.imagePath,
                    collectionName = collectionName
                )
                repository.insertWishlist(wish)
                triggerPushNotification("Premium Selection Saved", "\"${jewel.name}\" was successfully added to your $collectionName collection.", "new")
            }
        }
    }

    fun removeWishlistItem(item: WishlistItem) {
        viewModelScope.launch {
            repository.deleteWishlist(item)
        }
    }

    // --- Comparison Module ---
    fun toggleComparison(jewel: JewelItem) {
        val current = comparisonList.value.toMutableList()
        val existing = current.firstOrNull { it.id == jewel.id }
        if (existing != null) {
            current.remove(existing)
        } else {
            if (current.size >= 3) {
                // Limit to 3 items comparison
                current.removeAt(0)
            }
            current.add(jewel)
        }
        comparisonList.value = current
    }

    fun clearComparison() {
        comparisonList.value = emptyList()
    }

    // --- Book Appointment ---
    fun bookShowroomAppointment(customerName: String, contactNo: String, jewelName: String, date: String, timeSlot: String, notes: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            val booking = AppointmentBooking(
                customerName = customerName,
                contactNo = contactNo,
                jewelName = jewelName,
                date = date,
                timeSlot = timeSlot,
                notes = notes,
                status = "Pending"
            )
            repository.insertAppointment(booking)
            
            // Add automated push notification confirmation
            triggerPushNotification(
                "Appointment Requested",
                "Dear $customerName, your styling consultation slot on $date ($timeSlot) has been received by our salon.",
                "reminder"
            )
            
            onComplete()
        }
    }

    fun updateAppointmentStatus(booking: AppointmentBooking, status: String) {
        viewModelScope.launch {
            val updated = booking.copy(status = status)
            repository.updateAppointment(updated)
            triggerPushNotification("Appointment Status", "Your appointment slot on ${booking.date} is now $status.", "reminder")
        }
    }

    fun cancelAppointment(booking: AppointmentBooking) {
        viewModelScope.launch {
            repository.deleteAppointment(booking)
        }
    }

    // --- Live Chatting With Simulated Concierge Agent ---
    fun sendChatMessage(msgText: String, phone: String = "", name: String = "") {
        if (msgText.isBlank()) return
        viewModelScope.launch {
            val userPhone = phone.ifBlank { activeUser.value?.phoneNumber ?: "Guest" }
            val userName = name.ifBlank { activeUser.value?.fullName ?: "Guest User" }
            
            val isOwner = userPhone == "9425383165" || isOwnerMode.value
            
            if (isOwner) {
                // If it is the owner sending, they are replying to a client
                val ownerMsg = LiveChatMessage(
                    sender = "Jeweller",
                    message = msgText,
                    customerPhone = phone.ifBlank { "Guest" },
                    customerName = name.ifBlank { "Guest User" }
                )
                repository.insertMessage(ownerMsg)
            } else {
                // Custom Customer Message
                val custMsg = LiveChatMessage(
                    sender = "Customer",
                    message = msgText,
                    customerPhone = userPhone,
                    customerName = userName
                )
                repository.insertMessage(custMsg)

                // Dynamic Auto response simulation
                delay(1200)
                val responseText = when {
                    msgText.lowercase().contains("price") || msgText.lowercase().contains("rate") || msgText.lowercase().contains("gold") -> {
                        "Namaste! The current live gold rate is ₹7,450 per gram for 22K (Purity 91.6). How may we assist with pricing requests for custom pieces?"
                    }
                    msgText.lowercase().contains("discount") || msgText.lowercase().contains("offer") -> {
                        "We are running special Akshaya Tritiya pre-booking launch offers with up to 25% off making charges! Shall I reserve a slot for you?"
                    }
                    msgText.lowercase().contains("custom") || msgText.lowercase().contains("make") || msgText.lowercase().contains("build") -> {
                        "At Prem Jewellers, we take bespoke bridal & family orders. Simply upload your desired outline in the Bespoke tab and our master craftsmen will draft it!"
                    }
                    msgText.lowercase().contains("hello") || msgText.lowercase().contains("hey") || msgText.lowercase().contains("hi") -> {
                        "Greetings from Prem Jewellers Flagship Suite! I am your companion styling assistant. How can I help you design, try on, or buy jewels today?"
                    }
                    else -> {
                        "Thank you for reaching out to Prem Jewellers Atelier. Your artisan stylist has been alerted and is reviewing your virtual design board. We will reply to your mobile directly!"
                    }
                }
                val jewelMsg = LiveChatMessage(
                    sender = "Jeweller",
                    message = responseText,
                    customerPhone = userPhone,
                    customerName = userName
                )
                repository.insertMessage(jewelMsg)
            }
        }
    }

    fun clearLiveChat() {
        viewModelScope.launch {
            repository.clearChat()
        }
    }

    // --- Custom Reviews ---
    fun submitCustomerReview(jewelId: Int, customerName: String, rating: Float, text: String, imagePath: String? = null) {
        viewModelScope.launch {
            val review = CustomerReview(
                jewelId = jewelId,
                customerName = customerName,
                rating = rating,
                reviewText = text,
                customerImage = imagePath
            )
            repository.insertReview(review)
            triggerPushNotification("New Review Added", "Thank you, $customerName! Your testimonial has been appended to this majestic piece.", "new")
        }
    }

    // --- Showroom Navigation Coordinates Capture ---
    fun fetchDeviceLocation() {
        try {
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location: Location? ->
                    if (location != null) {
                        userLatitude.value = location.latitude
                        userLongitude.value = location.longitude
                        locationStatus.value = "GPS Location Updated Successfully!"
                    } else {
                        userLatitude.value = 28.5800 + (Math.random() - 0.5) * 0.05
                        userLongitude.value = 77.2200 + (Math.random() - 0.5) * 0.05
                        locationStatus.value = "Fallback GPS: Simulated connaught range."
                    }
                }
                .addOnFailureListener {
                    locationStatus.value = "GPS unavailable. Simulated coordinates set."
                }
        } catch (e: SecurityException) {
            locationStatus.value = "Location Permission required to fetch GPS."
        }
    }

    // --- VIP Registration ---
    fun registerVIPCustomer(name: String, phone: String, email: String, address: String) {
        viewModelScope.launch {
            val newUser = RegisteredUser(
                fullName = name,
                phoneNumber = phone,
                email = email,
                locationAddress = address,
                latitude = userLatitude.value,
                longitude = userLongitude.value
            )
            repository.registerUser(newUser)
            triggerPushNotification("VIP Welcome", "Welcome $name! Your royal privilege account is activated. Enjoy unlimited fit room previews.", "new")
        }
    }

    fun reregister() {
        viewModelScope.launch {
            repository.clearUsers()
        }
    }

    // --- Bespoke Designs Upload ---
    fun submitWishingDesign(customerName: String, contactNo: String, description: String, category: String, estimatedBudget: Double, path: String?, fallbackColor: Long = 0xFFD4AF37) {
        viewModelScope.launch {
            val design = WishingDesign(
                customerName = customerName,
                contactNo = contactNo,
                description = description,
                category = category,
                estimatedBudget = estimatedBudget,
                imagePath = path,
                fallbackColor = fallbackColor
            )
            repository.insertWishingDesign(design)
            triggerPushNotification("Custom Draft Received", "Your custom $category order draft has been logged safely in the jeweler masterboard.", "new")
        }
    }

    fun removeWishingDesign(design: WishingDesign) {
        viewModelScope.launch {
            repository.deleteWishingDesign(design)
        }
    }

    // --- User Mode Toggles ---
    fun toggleOwnerMode(passcode: String): Boolean {
        return if (passcode == "1948") {
            isOwnerMode.value = !isOwnerMode.value
            passcodeErrorStatus.value = ""
            true
        } else {
            passcodeErrorStatus.value = "Incorrect Passcode. Try '1948'."
            false
        }
    }

    fun logOutOwner() {
        isOwnerMode.value = false
        passcodeErrorStatus.value = ""
    }

    // --- Dynamic Simulated System Notifications ---
    fun triggerPushNotification(title: String, message: String, type: String) {
        viewModelScope.launch {
            val notification = AppNotification(
                title = title,
                message = message,
                type = type
            )
            repository.insertNotification(notification)
        }
    }

    fun markNotificationRead(id: Int) {
        viewModelScope.launch {
            repository.markAsRead(id)
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            repository.clearNotifications()
        }
    }

    fun simulateGoldRateDropNotification() {
        triggerPushNotification(
            "Gold Rate Dropped!",
            "Urgent: 22K pure gold dropped by ₹180 to ₹7,120 per gram today. Perfect window for bridal bookings and pre-orders.",
            "drop"
        )
    }

    fun simulateBridalOfferNotification() {
        triggerPushNotification(
            "Exclusive Bridal Launch Offer",
            "Book complete set styling consultation before weekend and receive flat 15% off making charges + complementary diamond purity certification.",
            "offer"
        )
    }

    fun simulateAnniversaryReminderNotification() {
        triggerPushNotification(
            "Anniversary Fitting Gift Desk",
            "Special surprise: Celebrate with Prem Jewellers luxury solitaire collection. Receive customized laser engraving for free.",
            "reminder"
        )
    }

    // --- AI Face Analysis & Styling Recommendation Engine ---
    fun triggerAIFaceAnalysisStyleRecommendation() {
        aiRecommendationLoading.value = true
        viewModelScope.launch {
            val toneDesc = when (aiSkinTone.value) {
                "Fair Rose" -> "cool undertones, highlighting silver accents or high-contrast diamonds"
                "Warm Gold" -> "warm golden undertones, perfect for traditional 22K Kundan work"
                "Wheatish" -> "neutral shades, ideal for spectacular mixed emerald and polki sets"
                else -> "olive and bronze rich undertones, blending beautifully with high-sheen yellow gold and rubies"
            }

            val faceDesc = when (aiFaceShape.value) {
                "Round" -> "Elongated drop earrings and V-shape necklaces to create balanced symmetry."
                "Oval" -> "Wide selection, perfect for heavy collars, princess chokers, and round studs."
                "Heart" -> "Chandelier earrings that are wider at the base, and soft horizontal collarpieces."
                else -> "Rounded hoop earrings, pearl loops, and layered string pearls to soften jawlines."
            }

            val prompt = "Provide professional Indian artisan style advice. Customer has a ${aiFaceShape.value} face shape, a ${aiSkinTone.value} skin tone, and is planning for a ${aiOccasionSelection.value} occasion with a budget of ₹${aiBudgetSelection.value}. Recommended gold and earring styling tips?"

            val response = GeminiAdvisor.getStylingAdvice(
                jewelName = "Personalized AI recommendations",
                category = "General Stylist",
                description = "Face: ${aiFaceShape.value}, Tone: ${aiSkinTone.value}, Occasion: ${aiOccasionSelection.value}, Budget: ${aiBudgetSelection.value}",
                customerMessage = prompt
            )
            aiAnalysisResult.value = response
            aiRecommendationLoading.value = false
        }
    }

    // --- Request Style Advisory (Gemini direct REST api) ---
    fun askGeminiForStylingTips(customerMessage: String) {
        val currentJewel = selectedJewel.value ?: return
        isGeminiLoading.value = true
        geminiStatus.value = "Consulting royal design advisors..."
        
        viewModelScope.launch {
            val response = GeminiAdvisor.getStylingAdvice(
                jewelName = currentJewel.name,
                category = currentJewel.category,
                description = currentJewel.description,
                customerMessage = customerMessage
            )
            geminiStatus.value = response
            isGeminiLoading.value = false
        }
    }
}

data class Showroom(
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val hours: String = "10:00 AM - 8:30 PM",
    val parking: String = "Yes, Valet Parking available"
)
