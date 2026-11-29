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
    val deliveryType: Int,                 // 0 自取 / 1 配送（堂食用取值待后端确认，UI 先按 0 自取处理）
    val items: List<OrderItemDTO>,
    val couponId: Long? = null,
    val deliveryLocation: String? = null   // 配送单填写：宿舍楼/图书馆/教学楼（可自定义楼栋）
)

data class OrderCreateVO(
    val orderId: Long? = null,
    val orderNo: String? = null,
    val pickupCode: String? = null,        // 自取单取餐码，配送单为 null（后端已修复空值 bug）
    val totalAmount: Double? = null,
    val discountAmount: Double? = null,
    val payAmount: Double? = null,         // 实付金额（含跑腿费）
    val deliveryFee: Double? = null,       // 跑腿费（担保交易，送达后结算给配送员）
    val deliveryLocation: String? = null,  // 校内送达地点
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
    val deliveryFee: Double? = null,       // 跑腿费（担保交易）
    val pickupCode: String? = null,        // 配送单为 null
    val deliveryLocation: String? = null,  // 校内送达地点（配送单展示）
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
    val refOrderNo: String? = null,      // 关联订单号（跑腿费流水用）
    val createTime: String? = null
)

data class WalletTopUpDTO(val amount: Double)

// ==================== 优惠券 ====================

/** 优惠券 VO：领券中心与我的券通用，used 为 null 表示领券中心 */
data class CouponVO(
    val id: Long? = null,
    val name: String? = null,
    val threshold: Double? = null,
    val amount: Double? = null,
    val stock: Int? = null,
    val expireTime: String? = null,
    val status: Int? = null,
    val used: Int? = null
)

// ==================== 投诉 / 消息（学生端真实接口） ====================

/** 学生投诉工单：后端 /api/complaint/mine 返回 Map，字段已按驼峰映射。 */
data class ComplaintVO(
    val id: Long? = null,
    val orderId: Long? = null,
    val orderNo: String? = null,
    val studentUserId: Long? = null,
    val stallId: Long? = null,
    val stallName: String? = null,
    /** 1菜品质量 2漏发缺件 3配送问题 4服务态度 */
    val type: Int? = null,
    val content: String? = null,
    /** 0待处理 1商家已回应 2管理员已裁定 */
    val status: Int? = null,
    val escalated: Int? = null,
    val reply: String? = null,
    val replyTime: Any? = null,
    val verdict: String? = null,
    /** 1成立 0不成立 */
    val result: Int? = null,
    val refundAmount: Double? = null,
    val adminId: Long? = null,
    val createTime: Any? = null,
    val updateTime: Any? = null
)

/** 投诉发起请求：后端要求 orderId + type(1-4) + content(5-300字)。 */
data class ComplaintCreateDTO(
    val orderId: Long,
    val type: Int,
    val content: String
)

/** 站内消息：SysMessage 实体，type 0系统 1订单 2入驻 3投诉 4配送。 */
data class MessageVO(
    val id: Long? = null,
    val userId: Long? = null,
    val title: String? = null,
    val content: String? = null,
    val type: Int? = null,
    val isRead: Int? = null,
    val createTime: Any? = null
)

// ==================== 校园配送员（勤工助学，原"骑手"） ====================

/** 配送员档案 VO（管理端列表 / 配送员端 /me 通用） */
data class RiderVO(
    val id: Long? = null,
    val userId: Long? = null,
    val username: String? = null,
    val name: String? = null,
    val phone: String? = null,
    val status: Int? = null,               // 0 停用 / 1 在岗
    val createTime: String? = null
)

data class RiderSaveDTO(
    val username: String,
    val password: String,
    val name: String,
    val phone: String? = null
)

data class RiderUpdateDTO(
    val name: String? = null,
    val phone: String? = null,
    val status: Int                        // 0 停用 / 1 在岗
)

data class RiderAssignDTO(
    val orderId: Long,
    val riderId: Long
)
