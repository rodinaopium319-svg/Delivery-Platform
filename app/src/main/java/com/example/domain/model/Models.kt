package com.example.domain.model

import java.util.UUID

enum class UserRole(val titleAr: String, val titleEn: String) {
    CUSTOMER("عميل", "Customer"),
    MERCHANT("متجر / محل", "Merchant"),
    DRIVER("طيار / دليفري", "Driver"),
    ADMIN("الإدارة / Admin", "Admin")
}

enum class OrderType(val labelAr: String) {
    RESTAURANT("مطعم"),
    SUPERMARKET("سوبر ماركت"),
    PHARMACY("صيدلية"),
    VEGETABLES_FRUITS("خضار وفواكه"),
    CUSTOM_ORDER("طلب مخصص"),
    OTHER("أخرى")
}

enum class OrderStatus(val labelAr: String, val stepIndex: Int) {
    CREATED("تم الإنشاء", 0),
    WAITING_FOR_ASSIGNMENT("بانتظار التعيين", 1),
    ASSIGNED("تم إسناد الطيار", 2),
    DRIVER_ACCEPTED("تم قبول الطلب", 3),
    DRIVER_GOING_TO_MERCHANT("في الطريق للمتجر", 4),
    DRIVER_ARRIVED_AT_MERCHANT("وصل للمتجر", 5),
    ORDER_PICKED_UP("تم استلام الطلب", 6),
    DRIVER_GOING_TO_CUSTOMER("في الطريق للعميل", 7),
    DRIVER_ARRIVED_AT_CUSTOMER("وصل للعميل", 8),
    DELIVERED("تم التسليم", 9),
    COLLECTED("تم تحصيل المبلغ", 10),
    COMPLETED("مكتمل بنجاح", 11),
    CANCELLED("ملغي", -1),
    REJECTED("مرفوض", -2),
    FAILED("تعذر التسليم", -3)
}

enum class DriverStatus(val labelAr: String) {
    OFFLINE("غير متصل"),
    ONLINE("متصل"),
    AVAILABLE("متاح للطلبات"),
    BUSY("مشغول بطلب"),
    SUSPENDED("موقوف مؤقتاً")
}

enum class PaymentMethod(val labelAr: String) {
    CASH_ON_DELIVERY("دفع عند الاستلام"),
    WALLET("المحفظة الإلكترونية"),
    ONLINE_CARD("بطاقة بنكية")
}

enum class RatingType(val labelAr: String) {
    CUSTOMER_TO_DRIVER("تقييم العميل للطيار"),
    MERCHANT_TO_DRIVER("تقييم المتجر للطيار"),
    CUSTOMER_TO_MERCHANT("تقييم العميل للمتجر")
}

enum class TargetPeriod(val labelAr: String) {
    DAILY("يومي"),
    WEEKLY("أسبوعي"),
    MONTHLY("شهري")
}

data class OrderItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val quantity: String,
    val notes: String = ""
)

data class LocationPoint(
    val latitude: Double,
    val longitude: Double,
    val addressName: String
)

data class OrderStatusHistoryItem(
    val id: String = UUID.randomUUID().toString(),
    val orderId: String,
    val previousStatus: OrderStatus?,
    val newStatus: OrderStatus,
    val changedBy: String,
    val role: UserRole,
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = ""
)
