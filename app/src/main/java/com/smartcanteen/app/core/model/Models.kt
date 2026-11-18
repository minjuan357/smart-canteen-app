package com.smartcanteen.app.core.model

// ==================== 通用包装 ====================

/** 后端统一返回体 { code, message, data } */
data class ApiEnvelope<T>(
    val code: Int? = null,
    val message: String? = null,
    val data: T? = null
)

/** 后端分页返回体 */
data class PageResult<T>(
    val total: Long? = 0,
    val pageNum: Int? = 1,
    val pageSize: Int? = 10,
    val list: List<T>? = emptyList()
)

// ==================== 用户 / 鉴权 ====================

data class LoginRequest(val username: String, val password: String)

data class RegisterRequest(
    val username: String,
    val password: String,
    val nickname: String? = null,
    val phone: String? = null
)

data class LoginResponse(
    val token: String? = null,
    val userId: Long? = null,
    val username: String? = null,
    val nickname: String? = null,
    val role: String? = null // STUDENT / MERCHANT / ADMIN / RIDER
)

// ==================== 菜品 ====================

data class DishVO(
    val id: Long? = null,
    val stallId: Long? = null,
    val stallName: String? = null,
    val canteenId: Long? = null,
    val categoryId: Long? = null,
    val categoryName: String? = null,
    val name: String? = null,
    val description: String? = null,
    val price: Double? = null,
    val image: String? = null,
    val dailyStock: Int? = null,
    val isLimited: Int? = null,
    val saleCount: Int? = null,
    val status: Int? = null,
    val avgScore: Double? = null
)

data class SaleRankVO(
    val dishId: Long? = null,
    val name: String? = null,
    val saleCount: Int? = null,
    val score: Double? = null
)

// ==================== 购物车 ====================

data class CartVO(
    val id: Long? = null,
    val dishId: Long? = null,
    val dishName: String? = null,
    val image: String? = null,
    val price: Double? = null,
    val quantity: Int? = null,
    val stallId: Long? = null,
    val stallName: String? = null
)

data class CartAddDTO(val dishId: Long, val quantity: Int)
data class CartUpdateDTO(val quantity: Int)

// ==================== 订单 ====================

data class OrderItemDTO(val dishId: Long, val quantity: Int)

data class OrderCreateDTO(
    val deliveryType: Int,                 // 0 自取 / 1 配送
    val items: List<OrderItemDTO>,
    val couponId: Long? = null
)

data class OrderCreateVO(
    val orderId: Long? = null,
    val orderNo: String? = null,
    val pickupCode: String? = null,        // 自取单取餐码，配送单为 null
    val totalAmount: Double? = null,
    val discountAmount: Double? = null,
    val payAmount: Double? = null,
    val deliveryType: Int? = null
)

data class OrderItemVO(
    val id: Long? = null,
    val dishId: Long? = null,
    val dishName: String? = null,
    val image: String? = null,
    val price: Double? = null,
    val quantity: Int? = null
)

data class OrderVO(
    val id: Long? = null,
    val orderNo: String? = null,
    val nickname: String? = null,
    val userId: Long? = null,
    val stallId: Long? = null,
    val stallName: String? = null,
    val totalAmount: Double? = null,
    val discountAmount: Double? = null,
    val payAmount: Double? = null,
    val pickupCode: String? = null,
    val status: Int? = null,               // 0 待处理 / 1 已完成 / 2 已取消
    val deliveryType: Int? = null,         // 0 自取 / 1 配送
    val riderId: Long? = null,
    val riderName: String? = null,
    val deliveryStatus: Int? = null,       // 0 待分配 / 1 配送中 / 2 已送达
    val createTime: String? = null,        // LocalDateTime 由 Gson 按字符串接收
    val items: List<OrderItemVO>? = null
)

// ==================== 钱包 ====================

data class WalletVO(
    val balance: Double? = null,
    val records: PageResult<WalletRecordVO>? = null
)

data class WalletRecordVO(
    val id: Long? = null,
    val amount: Double? = null,
    val type: Int? = null,
    val description: String? = null,
    val createTime: String? = null
)

data class WalletTopUpDTO(val amount: Double)
