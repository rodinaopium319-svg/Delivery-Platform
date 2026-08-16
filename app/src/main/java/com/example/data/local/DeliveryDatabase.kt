package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.domain.model.DriverStatus
import com.example.domain.model.OrderStatus
import com.example.domain.model.OrderType
import com.example.domain.model.PaymentMethod
import com.example.domain.model.TargetPeriod
import com.example.domain.model.UserRole
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        MerchantEntity::class,
        DriverEntity::class,
        OrderEntity::class,
        OrderHistoryEntity::class,
        RatingEntity::class,
        TargetEntity::class,
        AuditLogEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class DeliveryDatabase : RoomDatabase() {

    abstract fun deliveryDao(): DeliveryDao

    companion object {
        @Volatile
        private var INSTANCE: DeliveryDatabase? = null

        fun getDatabase(context: Context): DeliveryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DeliveryDatabase::class.java,
                    "delivery_platform_db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Populate Initial Initializer Data
                            INSTANCE?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    populateInitialData(database.deliveryDao())
                                }
                            }
                        }
                    })
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun populateInitialData(dao: DeliveryDao) {
            val sampleDrivers = listOf(
                DriverEntity(
                    id = "driver_1",
                    userId = "user_driver_1",
                    name = "أحمد محمود (كابتن سريع)",
                    phone = "01012345678",
                    vehicleType = "دراجة نارية (Honda)",
                    plateNumber = "س د ج 489",
                    status = DriverStatus.AVAILABLE,
                    latitude = 30.0480,
                    longitude = 31.2390,
                    customerRating = 4.9,
                    merchantRating = 4.7,
                    overallRating = 4.8,
                    totalCompletedOrders = 215,
                    monthlyTarget = 300
                ),
                DriverEntity(
                    id = "driver_2",
                    userId = "user_driver_2",
                    name = "علي إبراهيم (كابتن النخبة)",
                    phone = "01198765432",
                    vehicleType = "سكوتر (Vespa)",
                    plateNumber = "ق هـ ع 123",
                    status = DriverStatus.ONLINE,
                    latitude = 30.0520,
                    longitude = 31.2300,
                    customerRating = 4.8,
                    merchantRating = 4.9,
                    overallRating = 4.85,
                    totalCompletedOrders = 180,
                    monthlyTarget = 250
                ),
                DriverEntity(
                    id = "driver_3",
                    userId = "user_driver_3",
                    name = "محمد حسن",
                    phone = "01233445566",
                    vehicleType = "سيارة شحن خفيف",
                    plateNumber = "ب ن ر 774",
                    status = DriverStatus.AVAILABLE,
                    latitude = 30.0390,
                    longitude = 31.2450,
                    customerRating = 4.7,
                    merchantRating = 4.6,
                    overallRating = 4.65,
                    totalCompletedOrders = 95,
                    monthlyTarget = 150
                )
            )
            dao.insertDrivers(sampleDrivers)

            val sampleMerchants = listOf(
                MerchantEntity(
                    id = "merchant_1",
                    userId = "user_merch_1",
                    storeName = "سوبر ماركت السلام والبركة",
                    category = "سوبر ماركت ومواد غذائية",
                    phone = "0225678901",
                    address = "شارع الجمهورية - وسط البلد",
                    latitude = 30.0450,
                    longitude = 31.2370,
                    rating = 4.8,
                    totalOrders = 430
                ),
                MerchantEntity(
                    id = "merchant_2",
                    userId = "user_merch_2",
                    storeName = "صيدلية النصر الكبرى",
                    category = "أدوية ومستلزمات طبية",
                    phone = "0223456789",
                    address = "ميدان التحرير - مبنى الأطباء",
                    latitude = 30.0440,
                    longitude = 31.2350,
                    rating = 4.9,
                    totalOrders = 310
                ),
                MerchantEntity(
                    id = "merchant_3",
                    userId = "user_merch_3",
                    storeName = "مطعم ومشاوي الأصالة",
                    category = "وجبات ومأكولات شرقية",
                    phone = "0229876543",
                    address = "شارع طلعت حرب - القاهرة",
                    latitude = 30.0465,
                    longitude = 31.2385,
                    rating = 4.7,
                    totalOrders = 580
                )
            )
            dao.insertMerchants(sampleMerchants)

            // Seed Sample Active and Pending Orders
            val order1 = OrderEntity(
                id = "ORD-1082",
                orderNumber = "#1082",
                customerId = "cust_1",
                customerName = "م. خالد عبد الرحمن",
                customerPhone = "01099887766",
                merchantId = "merchant_1",
                merchantName = "سوبر ماركت السلام والبركة",
                driverId = "driver_1",
                driverName = "أحمد محمود (كابتن سريع)",
                orderType = OrderType.SUPERMARKET,
                status = OrderStatus.DRIVER_GOING_TO_CUSTOMER,
                itemsSummary = "2 كيلو تفاح أحمر، 1 لتر لبن كامل الدسم، 2 كيس سكر فاخر",
                pickupAddress = "سوبر ماركت السلام - شارع الجمهورية",
                pickupLat = 30.0450,
                pickupLng = 31.2370,
                deliveryAddress = "برج الأمل - عمارة 4 - شارع النيل",
                deliveryLat = 30.0500,
                deliveryLng = 31.2400,
                orderAmount = 185.0,
                deliveryFee = 25.0,
                collectionAmount = 210.0,
                paymentMethod = PaymentMethod.CASH_ON_DELIVERY,
                isPriority = true,
                notes = "يرجى رن الجرس بهدوء لوجود طفل نائم",
                isDriverLocationSharingActive = true,
                driverCurrentLat = 30.0475,
                driverCurrentLng = 31.2385,
                handoverOtpCode = "7391"
            )

            val order2 = OrderEntity(
                id = "ORD-1083",
                orderNumber = "#1083",
                customerId = "cust_2",
                customerName = "سارة يوسف",
                customerPhone = "01122334455",
                merchantId = "merchant_2",
                merchantName = "صيدلية النصر الكبرى",
                driverId = null,
                driverName = null,
                orderType = OrderType.PHARMACY,
                status = OrderStatus.WAITING_FOR_ASSIGNMENT,
                itemsSummary = "بانادول إكسترا، فيتامين سي فوار، لصقات طبية",
                pickupAddress = "صيدلية النصر - ميدان التحرير",
                pickupLat = 30.0440,
                pickupLng = 31.2350,
                deliveryAddress = "شارع قصر العيني - شقة 12",
                deliveryLat = 30.0380,
                deliveryLng = 31.2330,
                orderAmount = 140.0,
                deliveryFee = 20.0,
                collectionAmount = 160.0,
                paymentMethod = PaymentMethod.CASH_ON_DELIVERY,
                isPriority = false,
                notes = "مطلوب فاتورة الصيدلية مع الدواء"
            )

            dao.insertOrder(order1)
            dao.insertOrder(order2)

            // Seed Initial Targets
            dao.insertTargets(
                listOf(
                    TargetEntity(
                        id = "target_1",
                        entityId = "driver_1",
                        entityName = "أحمد محمود",
                        entityRole = UserRole.DRIVER,
                        period = TargetPeriod.MONTHLY,
                        targetOrders = 300,
                        completedOrders = 215,
                        startDate = System.currentTimeMillis() - 15 * 86400000L,
                        endDate = System.currentTimeMillis() + 15 * 86400000L
                    ),
                    TargetEntity(
                        id = "target_2",
                        entityId = "merchant_1",
                        entityName = "سوبر ماركت السلام والبركة",
                        entityRole = UserRole.MERCHANT,
                        period = TargetPeriod.MONTHLY,
                        targetOrders = 500,
                        completedOrders = 430,
                        startDate = System.currentTimeMillis() - 15 * 86400000L,
                        endDate = System.currentTimeMillis() + 15 * 86400000L
                    )
                )
            )

            // Seed Initial Audit Log
            dao.insertAuditLog(
                AuditLogEntity(
                    id = "audit_0",
                    adminName = "Super Admin (م. سامي)",
                    action = "System Initialization",
                    entityName = "DeliveryPlatform",
                    entityId = "SYS-BOOT",
                    details = "تم تشغيل منصة التوصيل وتفعيل خوارزمية التوزيع وتجهيز الـ Roles بنجاح"
                )
            )
        }
    }
}
