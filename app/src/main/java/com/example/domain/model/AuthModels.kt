package com.example.domain.model

import java.util.UUID

data class AuthUser(
    val id: String,
    val email: String,
    val name: String,
    val phone: String,
    val role: UserRole,
    val token: String,
    val entityId: String? = null, // e.g. merchant_1 or driver_1
    val adminLevel: AdminLevel? = null
)

enum class AdminLevel(val titleAr: String) {
    SUPER_ADMIN("المدير العام (Super Admin)"),
    OPERATIONS_ADMIN("مسؤول العمليات والتوزيع (Operations)"),
    SUPPORT_ADMIN("مسؤول الدعم الفني (Support)"),
    FINANCE_ADMIN("المراقب المالي (Finance)")
}

data class ApiResponse<T>(
    val success: Boolean,
    val statusCode: Int,
    val message: String,
    val data: T? = null,
    val errorCode: String? = null
)

data class LiveLocationUpdate(
    val orderId: String,
    val driverId: String,
    val driverName: String,
    val latitude: Double,
    val longitude: Double,
    val heading: Float = 0f,
    val speedKmh: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis()
)

data class OfflineAction(
    val id: String = UUID.randomUUID().toString(),
    val actionType: String,
    val payloadJson: String,
    val idempotencyKey: String,
    val timestamp: Long = System.currentTimeMillis()
)
