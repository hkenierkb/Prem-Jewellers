package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- Entities ---

@Entity(tableName = "registered_users")
data class RegisteredUser(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val phoneNumber: String,
    val email: String,
    val locationAddress: String,
    val latitude: Double,
    val longitude: Double,
    val registeredAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "jewel_items")
data class JewelItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val category: String, // "Necklace", "Earring", "Tiara", "Bracelet", "Ring"
    val price: Double,
    val isCustom: Boolean,
    val imagePath: String? = null, // Uri or file path for custom ones
    val fallbackColor: Long = 0xFFD4AF37 // Default Gold color color code
)

@Entity(tableName = "wishing_designs")
data class WishingDesign(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerName: String,
    val contactNo: String,
    val description: String,
    val category: String,
    val estimatedBudget: Double,
    val imagePath: String? = null, // Store customer uploaded design image path
    val fallbackColor: Long = 0xFFD4AF37,
    val uploadedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wishlist_items")
data class WishlistItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val jewelId: Int,
    val jewelName: String,
    val jewelPrice: Double,
    val jewelCategory: String,
    val jewelFallbackColor: Long,
    val jewelImagePath: String? = null,
    val collectionName: String = "My Favorites",
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "appointment_bookings")
data class AppointmentBooking(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerName: String,
    val contactNo: String,
    val jewelName: String,
    val date: String,
    val timeSlot: String,
    val notes: String = "",
    val status: String = "Pending", // "Pending", "Confirmed", "Completed"
    val bookedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "live_chat_messages")
data class LiveChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String, // "Customer" or "Jeweller"
    val message: String,
    val customerPhone: String = "",
    val customerName: String = "",
    val sentAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "customer_reviews")
data class CustomerReview(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val jewelId: Int,
    val customerName: String,
    val rating: Float,
    val reviewText: String,
    val customerImage: String? = null, // real customer product photo placeholder
    val reviewDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_notifications")
data class AppNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val type: String, // "drop", "offer", "reminder", "new"
    val isRead: Boolean = false,
    val sentAt: Long = System.currentTimeMillis()
)

// --- DAOs ---

@Dao
interface UserDao {
    @Query("SELECT * FROM registered_users ORDER BY registeredAt DESC LIMIT 1")
    fun getActiveUser(): Flow<RegisteredUser?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun registerUser(user: RegisteredUser)

    @Query("DELETE FROM registered_users")
    suspend fun clearUsers()
}

@Dao
interface JewelDao {
    @Query("SELECT * FROM jewel_items ORDER BY id DESC")
    fun getAllJewels(): Flow<List<JewelItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJewel(jewel: JewelItem)

    @Delete
    suspend fun deleteJewel(jewel: JewelItem)

    @Query("SELECT COUNT(*) FROM jewel_items")
    suspend fun getJewelCount(): Int
}

@Dao
interface WishingDesignDao {
    @Query("SELECT * FROM wishing_designs ORDER BY uploadedAt DESC")
    fun getAllWishingDesigns(): Flow<List<WishingDesign>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWishingDesign(design: WishingDesign)

    @Delete
    suspend fun deleteWishingDesign(design: WishingDesign)
}

@Dao
interface WishlistDao {
    @Query("SELECT * FROM wishlist_items ORDER BY savedAt DESC")
    fun getAllWishlistItems(): Flow<List<WishlistItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWishlist(item: WishlistItem)

    @Delete
    suspend fun deleteWishlist(item: WishlistItem)

    @Query("DELETE FROM wishlist_items WHERE jewelId = :jewelId")
    suspend fun deleteWishlistByJewelId(jewelId: Int)
}

@Dao
interface AppointmentDao {
    @Query("SELECT * FROM appointment_bookings ORDER BY bookedAt DESC")
    fun getAllAppointments(): Flow<List<AppointmentBooking>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(booking: AppointmentBooking)

    @Update
    suspend fun updateAppointment(booking: AppointmentBooking)

    @Delete
    suspend fun deleteAppointment(booking: AppointmentBooking)
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM live_chat_messages ORDER BY sentAt ASC")
    fun getAllMessages(): Flow<List<LiveChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(msg: LiveChatMessage)

    @Query("DELETE FROM live_chat_messages")
    suspend fun clearChat()
}

@Dao
interface ReviewDao {
    @Query("SELECT * FROM customer_reviews ORDER BY reviewDate DESC")
    fun getAllReviews(): Flow<List<CustomerReview>>

    @Query("SELECT * FROM customer_reviews WHERE jewelId = :jewelId ORDER BY reviewDate DESC")
    fun getReviewsForJewel(jewelId: Int): Flow<List<CustomerReview>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: CustomerReview)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM app_notifications ORDER BY sentAt DESC")
    fun getAllNotifications(): Flow<List<AppNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AppNotification)

    @Query("UPDATE app_notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Int)

    @Query("DELETE FROM app_notifications")
    suspend fun clearNotifications()
}

// --- Room Database ---

@Database(
    entities = [
        RegisteredUser::class,
        JewelItem::class,
        WishingDesign::class,
        WishlistItem::class,
        AppointmentBooking::class,
        LiveChatMessage::class,
        CustomerReview::class,
        AppNotification::class
    ],
    version = 4,
    exportSchema = false
)
abstract class PremDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun jewelDao(): JewelDao
    abstract fun wishingDesignDao(): WishingDesignDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun chatDao(): ChatDao
    abstract fun reviewDao(): ReviewDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: PremDatabase? = null

        fun getDatabase(context: Context): PremDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PremDatabase::class.java,
                    "prem_jewellers_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// --- Repository Pattern (Mandated by Room Database Skill) ---

class PremRepository(private val db: PremDatabase) {
    val activeUser: Flow<RegisteredUser?> = db.userDao().getActiveUser()
    val allJewels: Flow<List<JewelItem>> = db.jewelDao().getAllJewels()
    val allWishingDesigns: Flow<List<WishingDesign>> = db.wishingDesignDao().getAllWishingDesigns()
    val allWishlistItems: Flow<List<WishlistItem>> = db.wishlistDao().getAllWishlistItems()
    val allAppointments: Flow<List<AppointmentBooking>> = db.appointmentDao().getAllAppointments()
    val allMessages: Flow<List<LiveChatMessage>> = db.chatDao().getAllMessages()
    val allReviews: Flow<List<CustomerReview>> = db.reviewDao().getAllReviews()
    val allNotifications: Flow<List<AppNotification>> = db.notificationDao().getAllNotifications()

    suspend fun registerUser(user: RegisteredUser) {
        db.userDao().registerUser(user)
    }

    suspend fun clearUsers() {
        db.userDao().clearUsers()
    }

    suspend fun insertJewel(jewel: JewelItem) {
        db.jewelDao().insertJewel(jewel)
    }

    suspend fun deleteJewel(jewel: JewelItem) {
        db.jewelDao().deleteJewel(jewel)
    }

    suspend fun insertWishingDesign(design: WishingDesign) {
        db.wishingDesignDao().insertWishingDesign(design)
    }

    suspend fun deleteWishingDesign(design: WishingDesign) {
        db.wishingDesignDao().deleteWishingDesign(design)
    }

    suspend fun insertWishlist(item: WishlistItem) {
        db.wishlistDao().insertWishlist(item)
    }

    suspend fun deleteWishlist(item: WishlistItem) {
        db.wishlistDao().deleteWishlist(item)
    }

    suspend fun deleteWishlistByJewelId(jewelId: Int) {
        db.wishlistDao().deleteWishlistByJewelId(jewelId)
    }

    suspend fun insertAppointment(booking: AppointmentBooking) {
        db.appointmentDao().insertAppointment(booking)
    }

    suspend fun updateAppointment(booking: AppointmentBooking) {
        db.appointmentDao().updateAppointment(booking)
    }

    suspend fun deleteAppointment(booking: AppointmentBooking) {
        db.appointmentDao().deleteAppointment(booking)
    }

    suspend fun insertMessage(msg: LiveChatMessage) {
        db.chatDao().insertMessage(msg)
    }

    suspend fun clearChat() {
        db.chatDao().clearChat()
    }

    suspend fun insertReview(review: CustomerReview) {
        db.reviewDao().insertReview(review)
    }

    fun getReviewsForJewel(jewelId: Int): Flow<List<CustomerReview>> {
        return db.reviewDao().getReviewsForJewel(jewelId)
    }

    suspend fun insertNotification(notification: AppNotification) {
        db.notificationDao().insertNotification(notification)
    }

    suspend fun markAsRead(id: Int) {
        db.notificationDao().markAsRead(id)
    }

    suspend fun clearNotifications() {
        db.notificationDao().clearNotifications()
    }

    suspend fun ensurePrepopulated() {
        val count = db.jewelDao().getJewelCount()
        if (count == 0) {
            // Prepopulate exclusive luxury collections
            val defaultItems = listOf(
                JewelItem(
                    name = "Empress Kundan Emerald Choker",
                    description = "Royal neckpiece styled with 22k Kundan gold plating, uncut polki clusters, and high-lustre emerald droplets. Ideal for grand bridal try-ons.",
                    category = "Necklace",
                    price = 450000.0,
                    isCustom = false,
                    fallbackColor = 0xFF004B23 // Emerald
                ),
                JewelItem(
                    name = "Kohinoor Pearl Princess Tiara",
                    description = "An spectacular Victorian crown set in intricate platinum-finish filigree, highlighted by glowing South Sea pearls and micro-paved diamonds.",
                    category = "Tiara",
                    price = 820000.0,
                    isCustom = false,
                    fallbackColor = 0xFFF0EEDF // White Pearl
                ),
                JewelItem(
                    name = "Nizami Polki Jhumka Drops",
                    description = "Heritage statement earrings adorned with delicate gold work, pearls, and royal ruby accents. Designed to frame the face beautifully.",
                    category = "Earring",
                    price = 180000.0,
                    isCustom = false,
                    fallbackColor = 0xFF9E0059 // Ruby Jhumka
                ),
                JewelItem(
                    name = "Mughal Mayur Antique Kada",
                    description = "Bespoke textured gold bangle set with dual peacock heads holding an intricate clasp, adorned with micro rubies and emeralds.",
                    category = "Bracelet",
                    price = 240000.0,
                    isCustom = false,
                    fallbackColor = 0xFFD4AF37 // Classic Gold
                ),
                JewelItem(
                    name = "Royal Kashmir Ruby Solitaire",
                    description = "An imposing, deep pigeon-blood red ruby solitaire prong-set on an asymmetrical bypass band of brilliant feather-cut diamonds.",
                    category = "Ring",
                    price = 320000.0,
                    isCustom = false,
                    fallbackColor = 0xFFD00000 // Deep Ruby
                ),
                JewelItem(
                    name = "Oudh Heritage Gold Mangalsutra",
                    description = "Traditional black-and-gold beaded chain carrying solid 22K yellow gold filigree pendant drops. Representing supreme craftsmanship.",
                    category = "Necklace",
                    price = 350000.0,
                    isCustom = false,
                    fallbackColor = 0xFFD4AF37
                ),
                JewelItem(
                    name = "Elite Platinum Princess Engagement Ring",
                    description = "A magnificent oval-cut 2.5 carat flawless diamond solitaire flanked by delicate baguette sides. High-accuracy fitment.",
                    category = "Ring",
                    price = 950000.0,
                    isCustom = false,
                    fallbackColor = 0xFFE2E4E9
                ),
                JewelItem(
                    name = "Jaipur Kundan Maang Tikka",
                    description = "Forehead drop chain segment finished with red rubies, ivory pearls, and a large central floral medallion reflecting royal lineage.",
                    category = "Necklace",
                    price = 150000.0,
                    isCustom = false,
                    fallbackColor = 0xFF9E0059
                ),
                JewelItem(
                    name = "Devika Crescent Gold Nose Pin",
                    description = "Mini traditional nose hoop designed with gold wire loop, featuring delicate micro-pearl boundary and central ruby sparkle.",
                    category = "Earring",
                    price = 75000.0,
                    isCustom = false,
                    fallbackColor = 0xFFB7094C
                )
            )
            for (item in defaultItems) {
                db.jewelDao().insertJewel(item)
            }

            // Prepopulate a few realistic customer reviews for better first look
            db.reviewDao().insertReview(
                CustomerReview(
                    jewelId = 1,
                    customerName = "Anjali Sharma",
                    rating = 5f,
                    reviewText = "Wore this Choker for my wedding reception. Absolutely breath-taking polki work! Felt like a queen."
                )
            )
            db.reviewDao().insertReview(
                CustomerReview(
                    jewelId = 3,
                    customerName = "Priyanka Sen",
                    rating = 4.8f,
                    reviewText = "Beautiful weight and finish. Nizami work is extremely precise."
                )
            )

            // Prepopulate notifications
            db.notificationDao().insertNotification(
                AppNotification(
                    title = "Gold Rate Alert",
                    message = "Speculative gold drop! 22K Gold dropped by ₹120 per gram today. Perfect time to book an appointment.",
                    type = "drop"
                )
            )
            db.notificationDao().insertNotification(
                AppNotification(
                    title = "New Wedding Collection",
                    message = "Bridal Symphony 2026 is now live in the Atelier Vault. Enjoy virtual try-ons and special launch pricing.",
                    type = "new"
                )
            )
        }
    }
}
