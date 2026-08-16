package com.example.data.remote

import android.util.Log
import com.example.data.local.AuditLogEntity
import com.example.data.local.DriverEntity
import com.example.data.local.MerchantEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.OrderEntity
import com.example.data.local.RatingEntity
import com.example.data.local.TargetEntity
import com.example.domain.model.AdminLevel
import com.example.domain.model.ApiResponse
import com.example.domain.model.AuthUser
import com.example.domain.model.DriverStatus
import com.example.domain.model.LiveLocationUpdate
import com.example.domain.model.OrderStatus
import com.example.domain.model.OrderType
import com.example.domain.model.PaymentMethod
import com.example.domain.model.RatingType
import com.example.domain.model.TargetPeriod
import com.example.domain.model.UserRole
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Production Firebase Cloud Service.
 * Direct integration with Cloud Firestore and Firebase Authentication.
 * Handles online real-time synchronization, atomic operations, and cloud persistence.
 */
object FirebaseCloudService {

    private const val TAG = "FirebaseCloudService"

    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    // Collections
    private const val COL_USERS = "users"
    private const val COL_ORDERS = "orders"
    private const val COL_DRIVERS = "drivers"
    private const val COL_MERCHANTS = "merchants"
    private const val COL_RATINGS = "ratings"
    private const val COL_TARGETS = "targets"
    private const val COL_NOTIFICATIONS = "notifications"
    private const val COL_AUDIT_LOGS = "audit_logs"
    private const val COL_LIVE_TRACKING = "live_tracking"

    // ==========================================
    // 1. AUTHENTICATION (Firebase Auth + Firestore Profile)
    // ==========================================

    suspend fun registerUser(
        name: String,
        email: String,
        phone: String,
        password: String,
        role: UserRole,
        storeOrVehicleDetails: String = ""
    ): ApiResponse<AuthUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user ?: throw Exception("Failed to get Firebase User")

            val userId = firebaseUser.uid
            val token = "firebase_token_${UUID.randomUUID()}"
            var entityId: String? = null

            when (role) {
                UserRole.MERCHANT -> {
                    val mId = "merchant_${userId.take(8)}"
                    entityId = mId
                    val merchant = MerchantEntity(
                        id = mId,
                        userId = userId,
                        storeName = name,
                        category = if (storeOrVehicleDetails.isNotBlank()) storeOrVehicleDetails else "متجر معتمد",
                        phone = phone,
                        address = "القاهرة - مصر",
                        latitude = 30.0444,
                        longitude = 31.2357,
                        rating = 5.0,
                        totalOrders = 0,
                        isActive = true
                    )
                    saveMerchant(merchant)
                }
                UserRole.DRIVER -> {
                    val dId = "driver_${userId.take(8)}"
                    entityId = dId
                    val driver = DriverEntity(
                        id = dId,
                        userId = userId,
                        name = name,
                        phone = phone,
                        vehicleType = if (storeOrVehicleDetails.isNotBlank()) storeOrVehicleDetails else "دراجة نارية",
                        plateNumber = "أ ب ج 111",
                        status = DriverStatus.AVAILABLE,
                        latitude = 30.0444,
                        longitude = 31.2357,
                        customerRating = 5.0,
                        merchantRating = 5.0,
                        overallRating = 5.0,
                        totalCompletedOrders = 0,
                        monthlyTarget = 200,
                        activeOrderId = null
                    )
                    saveDriver(driver)
                }
                UserRole.CUSTOMER -> Unit
                UserRole.ADMIN -> Unit
            }

            val authUser = AuthUser(
                id = userId,
                email = email,
                name = name,
                phone = phone,
                role = role,
                token = token,
                entityId = entityId
            )

            val userMap = hashMapOf(
                "id" to authUser.id,
                "email" to authUser.email,
                "name" to authUser.name,
                "phone" to authUser.phone,
                "role" to authUser.role.name,
                "entityId" to (authUser.entityId ?: ""),
                "createdAt" to System.currentTimeMillis()
            )
            firestore.collection(COL_USERS).document(userId).set(userMap).await()

            ApiResponse(
                success = true,
                statusCode = 201,
                message = "تم إنشاء الحساب بنجاح في السحابة: ${role.titleAr}",
                data = authUser
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error registering user in Firebase: ${e.message}", e)
            ApiResponse(
                success = false,
                statusCode = 400,
                message = e.localizedMessage ?: "فشل إنشاء الحساب في السحابة",
                errorCode = "FIREBASE_AUTH_ERROR"
            )
        }
    }

    suspend fun loginUser(email: String, password: String): ApiResponse<AuthUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user ?: throw Exception("Failed to get Firebase User")

            val doc = firestore.collection(COL_USERS).document(firebaseUser.uid).get().await()
            if (!doc.exists()) {
                val defaultUser = AuthUser(
                    id = firebaseUser.uid,
                    email = firebaseUser.email ?: email,
                    name = firebaseUser.displayName ?: "مستخدم مسجل",
                    phone = "",
                    role = UserRole.CUSTOMER,
                    token = "firebase_token_${firebaseUser.uid}"
                )
                return ApiResponse(success = true, statusCode = 200, message = "تم تسجيل الدخول بنجاح", data = defaultUser)
            }

            val roleStr = doc.getString("role") ?: UserRole.CUSTOMER.name
            val role = try { UserRole.valueOf(roleStr) } catch (e: Exception) { UserRole.CUSTOMER }
            val adminLevelStr = doc.getString("adminLevel")
            val adminLevel = if (adminLevelStr != null) {
                try { AdminLevel.valueOf(adminLevelStr) } catch (e: Exception) { null }
            } else if (role == UserRole.ADMIN) AdminLevel.SUPER_ADMIN else null

            val user = AuthUser(
                id = doc.getString("id") ?: firebaseUser.uid,
                email = doc.getString("email") ?: email,
                name = doc.getString("name") ?: "مستخدم",
                phone = doc.getString("phone") ?: "",
                role = role,
                token = "firebase_token_${firebaseUser.uid}",
                entityId = doc.getString("entityId")?.takeIf { it.isNotBlank() },
                adminLevel = adminLevel
            )

            ApiResponse(
                success = true,
                statusCode = 200,
                message = "تم تسجيل الدخول السحابي بنجاح كـ ${user.role.titleAr}",
                data = user
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error logging in via Firebase: ${e.message}", e)
            ApiResponse(
                success = false,
                statusCode = 401,
                message = e.localizedMessage ?: "بيانات الدخول غير صحيحة",
                errorCode = "FIREBASE_AUTH_INVALID"
            )
        }
    }

    // ==========================================
    // 2. REAL-TIME CLOUD LISTENERS (Snapshot Streams)
    // ==========================================

    fun streamOrders(): Flow<List<OrderEntity>> = callbackFlow {
        val registration: ListenerRegistration = firestore.collection(COL_ORDERS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Orders snapshot listener error: ${error.message}", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val orders = snapshot.documents.mapNotNull { it.toOrderEntity() }
                    trySend(orders)
                }
            }
        awaitClose { registration.remove() }
    }

    fun streamDrivers(): Flow<List<DriverEntity>> = callbackFlow {
        val registration: ListenerRegistration = firestore.collection(COL_DRIVERS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Drivers snapshot listener error: ${error.message}", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val drivers = snapshot.documents.mapNotNull { it.toDriverEntity() }
                    trySend(drivers)
                }
            }
        awaitClose { registration.remove() }
    }

    fun streamMerchants(): Flow<List<MerchantEntity>> = callbackFlow {
        val registration: ListenerRegistration = firestore.collection(COL_MERCHANTS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Merchants snapshot listener error: ${error.message}", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val merchants = snapshot.documents.mapNotNull { it.toMerchantEntity() }
                    trySend(merchants)
                }
            }
        awaitClose { registration.remove() }
    }

    fun streamRatings(): Flow<List<RatingEntity>> = callbackFlow {
        val registration: ListenerRegistration = firestore.collection(COL_RATINGS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Ratings snapshot error: ${error.message}", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val ratings = snapshot.documents.mapNotNull { it.toRatingEntity() }
                    trySend(ratings)
                }
            }
        awaitClose { registration.remove() }
    }

    fun streamLiveLocation(orderId: String): Flow<LiveLocationUpdate?> = callbackFlow {
        val registration = firestore.collection(COL_LIVE_TRACKING).document(orderId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Live tracking snapshot error: ${error.message}", error)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val update = LiveLocationUpdate(
                        orderId = snapshot.getString("orderId") ?: orderId,
                        driverId = snapshot.getString("driverId") ?: "",
                        driverName = snapshot.getString("driverName") ?: "",
                        latitude = snapshot.getDouble("latitude") ?: 0.0,
                        longitude = snapshot.getDouble("longitude") ?: 0.0,
                        heading = snapshot.getDouble("heading")?.toFloat() ?: 0f,
                        speedKmh = snapshot.getDouble("speedKmh") ?: 0.0,
                        timestamp = snapshot.getLong("timestamp") ?: System.currentTimeMillis()
                    )
                    trySend(update)
                } else {
                    trySend(null)
                }
            }
        awaitClose { registration.remove() }
    }

    // ==========================================
    // 3. FIRESTORE CRUD & ATOMIC TRANSACTIONS
    // ==========================================

    suspend fun saveOrder(order: OrderEntity) {
        val map = order.toMap()
        firestore.collection(COL_ORDERS).document(order.id).set(map, SetOptions.merge()).await()
    }

    suspend fun saveDriver(driver: DriverEntity) {
        val map = driver.toMap()
        firestore.collection(COL_DRIVERS).document(driver.id).set(map, SetOptions.merge()).await()
    }

    suspend fun saveMerchant(merchant: MerchantEntity) {
        val map = merchant.toMap()
        firestore.collection(COL_MERCHANTS).document(merchant.id).set(map, SetOptions.merge()).await()
    }

    suspend fun saveRating(rating: RatingEntity) {
        val map = rating.toMap()
        firestore.collection(COL_RATINGS).document(rating.id).set(map).await()
    }

    suspend fun saveTarget(target: TargetEntity) {
        val map = hashMapOf(
            "id" to target.id,
            "entityId" to target.entityId,
            "entityName" to target.entityName,
            "entityRole" to target.entityRole.name,
            "period" to target.period.name,
            "targetOrders" to target.targetOrders,
            "completedOrders" to target.completedOrders,
            "startDate" to target.startDate,
            "endDate" to target.endDate
        )
        firestore.collection(COL_TARGETS).document(target.id).set(map, SetOptions.merge()).await()
    }

    suspend fun saveNotification(notification: NotificationEntity) {
        val map = hashMapOf(
            "id" to notification.id,
            "recipientRole" to notification.recipientRole.name,
            "recipientId" to (notification.recipientId ?: ""),
            "title" to notification.title,
            "message" to notification.message,
            "orderId" to (notification.orderId ?: ""),
            "timestamp" to notification.timestamp,
            "isRead" to notification.isRead
        )
        firestore.collection(COL_NOTIFICATIONS).document(notification.id).set(map).await()
    }

    suspend fun saveAuditLog(log: AuditLogEntity) {
        val map = hashMapOf(
            "id" to log.id,
            "adminName" to log.adminName,
            "action" to log.action,
            "entityName" to log.entityName,
            "entityId" to log.entityId,
            "details" to log.details,
            "timestamp" to log.timestamp
        )
        firestore.collection(COL_AUDIT_LOGS).document(log.id).set(map).await()
    }

    suspend fun publishLiveLocation(update: LiveLocationUpdate) {
        val map = hashMapOf(
            "orderId" to update.orderId,
            "driverId" to update.driverId,
            "driverName" to update.driverName,
            "latitude" to update.latitude,
            "longitude" to update.longitude,
            "heading" to update.heading,
            "speedKmh" to update.speedKmh,
            "timestamp" to update.timestamp
        )
        firestore.collection(COL_LIVE_TRACKING).document(update.orderId).set(map, SetOptions.merge()).await()
    }

    suspend fun clearLiveLocation(orderId: String) {
        try {
            firestore.collection(COL_LIVE_TRACKING).document(orderId).delete().await()
        } catch (e: Exception) {
            Log.e(TAG, "Error clearing live location: ${e.message}")
        }
    }

    /**
     * Server-side Atomic Transaction for Driver Assignment.
     * Prevents Race Conditions when multiple drivers attempt to accept the same order concurrently.
     */
    suspend fun assignDriverAtomic(orderId: String, driverId: String, driverName: String): ApiResponse<OrderEntity> {
        return try {
            val orderRef = firestore.collection(COL_ORDERS).document(orderId)
            val driverRef = firestore.collection(COL_DRIVERS).document(driverId)

            val updatedOrder = firestore.runTransaction { transaction ->
                val orderSnap = transaction.get(orderRef)
                if (!orderSnap.exists()) {
                    throw IllegalStateException("الطلب غير موجود")
                }

                val existingDriverId = orderSnap.getString("driverId")

                if (existingDriverId != null && existingDriverId.isNotBlank() && existingDriverId != driverId) {
                    throw IllegalStateException("الطلب تم إسناده بالفعل لكابتن آخر")
                }

                val now = System.currentTimeMillis()
                transaction.update(
                    orderRef,
                    mapOf(
                        "driverId" to driverId,
                        "driverName" to driverName,
                        "status" to OrderStatus.DRIVER_ACCEPTED.name,
                        "updatedAt" to now
                    )
                )

                transaction.update(
                    driverRef,
                    mapOf(
                        "status" to DriverStatus.BUSY.name,
                        "activeOrderId" to orderId
                    )
                )

                orderSnap.toOrderEntity()?.copy(
                    driverId = driverId,
                    driverName = driverName,
                    status = OrderStatus.DRIVER_ACCEPTED,
                    updatedAt = now
                )
            }.await()

            if (updatedOrder != null) {
                ApiResponse(success = true, statusCode = 200, message = "تم قبول الطلب وإسناده بنجاح", data = updatedOrder)
            } else {
                ApiResponse(success = false, statusCode = 400, message = "فشل تحديث بيانات الطلب")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Atomic assignment transaction failed: ${e.message}", e)
            ApiResponse(
                success = false,
                statusCode = 409,
                message = e.message ?: "فشل قبول الطلب بسبب تضارب العمليات",
                errorCode = "CONCURRENCY_CONFLICT"
            )
        }
    }

    // ==========================================
    // 4. MAPPING UTILITIES
    // ==========================================

    private fun DocumentSnapshot.toOrderEntity(): OrderEntity? {
        return try {
            OrderEntity(
                id = getString("id") ?: id,
                orderNumber = getString("orderNumber") ?: "ORD-000",
                customerId = getString("customerId") ?: "",
                customerName = getString("customerName") ?: "",
                customerPhone = getString("customerPhone") ?: "",
                merchantId = getString("merchantId"),
                merchantName = getString("merchantName"),
                driverId = getString("driverId"),
                driverName = getString("driverName"),
                orderType = try { OrderType.valueOf(getString("orderType") ?: OrderType.RESTAURANT.name) } catch (e: Exception) { OrderType.RESTAURANT },
                status = try { OrderStatus.valueOf(getString("status") ?: OrderStatus.CREATED.name) } catch (e: Exception) { OrderStatus.CREATED },
                itemsSummary = getString("itemsSummary") ?: "",
                pickupAddress = getString("pickupAddress") ?: "",
                pickupLat = getDouble("pickupLat") ?: 30.0444,
                pickupLng = getDouble("pickupLng") ?: 31.2357,
                deliveryAddress = getString("deliveryAddress") ?: "",
                deliveryLat = getDouble("deliveryLat") ?: 30.0500,
                deliveryLng = getDouble("deliveryLng") ?: 31.2400,
                orderAmount = getDouble("orderAmount") ?: 0.0,
                deliveryFee = getDouble("deliveryFee") ?: 0.0,
                collectionAmount = getDouble("collectionAmount") ?: 0.0,
                paymentMethod = try { PaymentMethod.valueOf(getString("paymentMethod") ?: PaymentMethod.CASH_ON_DELIVERY.name) } catch (e: Exception) { PaymentMethod.CASH_ON_DELIVERY },
                isPriority = getBoolean("isPriority") ?: false,
                notes = getString("notes") ?: "",
                createdAt = getLong("createdAt") ?: System.currentTimeMillis(),
                updatedAt = getLong("updatedAt") ?: System.currentTimeMillis(),
                isDriverLocationSharingActive = getBoolean("isDriverLocationSharingActive") ?: false,
                driverCurrentLat = getDouble("driverCurrentLat") ?: 30.0444,
                driverCurrentLng = getDouble("driverCurrentLng") ?: 31.2357,
                handoverOtpCode = getString("handoverOtpCode") ?: "4829"
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error mapping order document: ${e.message}")
            null
        }
    }

    private fun DocumentSnapshot.toDriverEntity(): DriverEntity? {
        return try {
            DriverEntity(
                id = getString("id") ?: id,
                userId = getString("userId") ?: "",
                name = getString("name") ?: "",
                phone = getString("phone") ?: "",
                vehicleType = getString("vehicleType") ?: "دراجة نارية",
                plateNumber = getString("plateNumber") ?: "",
                status = try { DriverStatus.valueOf(getString("status") ?: DriverStatus.AVAILABLE.name) } catch (e: Exception) { DriverStatus.AVAILABLE },
                latitude = getDouble("latitude") ?: 30.0444,
                longitude = getDouble("longitude") ?: 31.2357,
                customerRating = getDouble("customerRating") ?: 5.0,
                merchantRating = getDouble("merchantRating") ?: 5.0,
                overallRating = getDouble("overallRating") ?: 5.0,
                totalCompletedOrders = getLong("totalCompletedOrders")?.toInt() ?: 0,
                monthlyTarget = getLong("monthlyTarget")?.toInt() ?: 200,
                activeOrderId = getString("activeOrderId")
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error mapping driver document: ${e.message}")
            null
        }
    }

    private fun DocumentSnapshot.toMerchantEntity(): MerchantEntity? {
        return try {
            MerchantEntity(
                id = getString("id") ?: id,
                userId = getString("userId") ?: "",
                storeName = getString("storeName") ?: "",
                category = getString("category") ?: "متجر",
                phone = getString("phone") ?: "",
                address = getString("address") ?: "",
                latitude = getDouble("latitude") ?: 30.0444,
                longitude = getDouble("longitude") ?: 31.2357,
                rating = getDouble("rating") ?: 5.0,
                totalOrders = getLong("totalOrders")?.toInt() ?: 0,
                isActive = getBoolean("isActive") ?: true
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error mapping merchant document: ${e.message}")
            null
        }
    }

    private fun DocumentSnapshot.toRatingEntity(): RatingEntity? {
        return try {
            RatingEntity(
                id = getString("id") ?: id,
                orderId = getString("orderId") ?: "",
                raterId = getString("raterId") ?: "",
                raterName = getString("raterName") ?: "",
                rateeId = getString("rateeId") ?: "",
                rateeName = getString("rateeName") ?: "",
                ratingType = try { RatingType.valueOf(getString("ratingType") ?: RatingType.CUSTOMER_TO_DRIVER.name) } catch (e: Exception) { RatingType.CUSTOMER_TO_DRIVER },
                score = getDouble("score") ?: 5.0,
                comment = getString("comment") ?: "",
                createdAt = getLong("createdAt") ?: System.currentTimeMillis()
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error mapping rating document: ${e.message}")
            null
        }
    }

    private fun OrderEntity.toMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "orderNumber" to orderNumber,
        "customerId" to customerId,
        "customerName" to customerName,
        "customerPhone" to customerPhone,
        "merchantId" to merchantId,
        "merchantName" to merchantName,
        "driverId" to driverId,
        "driverName" to driverName,
        "orderType" to orderType.name,
        "status" to status.name,
        "itemsSummary" to itemsSummary,
        "pickupAddress" to pickupAddress,
        "pickupLat" to pickupLat,
        "pickupLng" to pickupLng,
        "deliveryAddress" to deliveryAddress,
        "deliveryLat" to deliveryLat,
        "deliveryLng" to deliveryLng,
        "orderAmount" to orderAmount,
        "deliveryFee" to deliveryFee,
        "collectionAmount" to collectionAmount,
        "paymentMethod" to paymentMethod.name,
        "isPriority" to isPriority,
        "notes" to notes,
        "createdAt" to createdAt,
        "updatedAt" to updatedAt,
        "isDriverLocationSharingActive" to isDriverLocationSharingActive,
        "driverCurrentLat" to driverCurrentLat,
        "driverCurrentLng" to driverCurrentLng,
        "handoverOtpCode" to handoverOtpCode
    )

    private fun DriverEntity.toMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "userId" to userId,
        "name" to name,
        "phone" to phone,
        "vehicleType" to vehicleType,
        "plateNumber" to plateNumber,
        "status" to status.name,
        "latitude" to latitude,
        "longitude" to longitude,
        "customerRating" to customerRating,
        "merchantRating" to merchantRating,
        "overallRating" to overallRating,
        "totalCompletedOrders" to totalCompletedOrders,
        "monthlyTarget" to monthlyTarget,
        "activeOrderId" to activeOrderId
    )

    private fun MerchantEntity.toMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "userId" to userId,
        "storeName" to storeName,
        "category" to category,
        "phone" to phone,
        "address" to address,
        "latitude" to latitude,
        "longitude" to longitude,
        "rating" to rating,
        "totalOrders" to totalOrders,
        "isActive" to isActive
    )

    private fun RatingEntity.toMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "orderId" to orderId,
        "raterId" to raterId,
        "raterName" to raterName,
        "rateeId" to rateeId,
        "rateeName" to rateeName,
        "ratingType" to ratingType.name,
        "score" to score,
        "comment" to comment,
        "createdAt" to createdAt
    )
}

/**
 * Extension helper to await Task with coroutines.
 */
suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result -> cont.resume(result) }
    addOnFailureListener { exception -> cont.resumeWithException(exception) }
    addOnCanceledListener { cont.cancel() }
}
