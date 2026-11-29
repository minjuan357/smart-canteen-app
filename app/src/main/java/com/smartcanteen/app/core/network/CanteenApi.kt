package com.smartcanteen.app.core.network

import com.smartcanteen.app.core.model.*
import retrofit2.http.*

/**
 * 后端接口契约（路径与现有 Spring Boot 控制器一一对应）
 * 所有接口均返回 ApiEnvelope<T> = 后端 Result { code, message, data }
 */
interface CanteenApi {

    // ---------- 用户 ----------
    @POST("api/user/login")
    suspend fun login(@Body req: LoginRequest): ApiEnvelope<LoginResponse>

    @POST("api/user/register")
    suspend fun register(@Body req: RegisterRequest): ApiEnvelope<LoginResponse>

    // ---------- 菜品 ----------
    @GET("api/dish/page")
    suspend fun dishPage(
        @Query("canteenId") canteenId: Long? = null,
        @Query("stallId") stallId: Long? = null,
        @Query("categoryId") categoryId: Long? = null,
        @Query("keyword") keyword: String? = null,
        @Query("pageNum") pageNum: Int = 1,
        @Query("pageSize") pageSize: Int = 10
    ): ApiEnvelope<PageResult<DishVO>>

    @GET("api/dish/{id}")
    suspend fun dishDetail(@Path("id") id: Long): ApiEnvelope<DishVO>

    @GET("api/dish/hot")
    suspend fun dishHot(@Query("limit") limit: Int = 10): ApiEnvelope<List<SaleRankVO>>

    // ---------- 购物车 ----------
    @GET("api/cart")
    suspend fun cartList(): ApiEnvelope<List<CartVO>>

    @POST("api/cart")
    suspend fun cartAdd(@Body req: CartAddDTO): ApiEnvelope<Unit>

    @PUT("api/cart/{dishId}")
    suspend fun cartUpdate(
        @Path("dishId") dishId: Long,
        @Body req: CartUpdateDTO
    ): ApiEnvelope<Unit>

    @DELETE("api/cart/{itemId}")
    suspend fun cartRemove(@Path("itemId") itemId: Long): ApiEnvelope<Unit>

    @DELETE("api/cart")
    suspend fun cartClear(): ApiEnvelope<Unit>

    // ---------- 订单 ----------
    @POST("api/order")
    suspend fun orderCreate(@Body req: OrderCreateDTO): ApiEnvelope<OrderCreateVO>

    @POST("api/order/batch")
    suspend fun orderBatch(@Body req: List<OrderCreateDTO>): ApiEnvelope<Any>

    @GET("api/order/page")
    suspend fun orderPage(
        @Query("status") status: Int? = null,
        @Query("pageNum") pageNum: Int = 1,
        @Query("pageSize") pageSize: Int = 10
    ): ApiEnvelope<PageResult<OrderVO>>

    @GET("api/order/{id}")
    suspend fun orderDetail(@Path("id") id: Long): ApiEnvelope<OrderVO>

    @POST("api/order/{id}/cancel")
    suspend fun orderCancel(@Path("id") id: Long): ApiEnvelope<Unit>

    // ---------- 钱包 ----------
    @GET("api/wallet")
    suspend fun walletInfo(): ApiEnvelope<WalletVO>

    @POST("api/wallet/recharge")
    suspend fun walletRecharge(@Body req: WalletTopUpDTO): ApiEnvelope<Unit>

    // ---------- 优惠券 ----------
    @GET("api/coupon/mine")
    suspend fun couponMine(): ApiEnvelope<List<CouponVO>>

    @GET("api/coupon/issuing")
    suspend fun couponIssuing(): ApiEnvelope<List<CouponVO>>

    @POST("api/coupon/{couponId}/claim")
    suspend fun couponClaim(@Path("couponId") couponId: Long): ApiEnvelope<Unit>

    // ---------- 投诉 / 消息（学生端真实接口） ----------
    /** 学生：我的投诉列表，后端返回 Map 的驼峰字段。 */
    @GET("api/complaint/mine")
    suspend fun complaintMine(): ApiEnvelope<List<ComplaintVO>>

    /** 学生：发起投诉，必须关联本人订单。 */
    @POST("api/complaint")
    suspend fun complaintCreate(@Body req: ComplaintCreateDTO): ApiEnvelope<Unit>

    /** 消息分页：isRead 不传=全部，传 0=未读。 */
    @GET("api/message/page")
    suspend fun messagePage(
        @Query("isRead") isRead: Int? = null,
        @Query("pageNum") pageNum: Int = 1,
        @Query("pageSize") pageSize: Int = 10
    ): ApiEnvelope<PageResult<MessageVO>>

    @POST("api/message/{id}/read")
    suspend fun messageRead(@Path("id") id: Long): ApiEnvelope<Unit>

    @POST("api/message/read-all")
    suspend fun messageReadAll(): ApiEnvelope<Unit>

    // ---------- 校园配送员端（勤工助学，ROLE_RIDER） ----------
    /** 当前配送员档案 */
    @GET("api/rider/me")
    suspend fun riderMe(): ApiEnvelope<RiderVO>

    /** 抢单大厅：待分配的配送单（含送达地点 / 跑腿费） */
    @GET("api/rider/orders/pending")
    suspend fun riderPendingOrders(): ApiEnvelope<List<OrderVO>>

    /** 我接的配送单 */
    @GET("api/rider/orders/mine")
    suspend fun riderMyOrders(): ApiEnvelope<List<OrderVO>>

    /** 抢单（Redisson 锁 + 条件更新，并发只有一人成功） */
    @POST("api/rider/orders/{orderId}/grab")
    suspend fun riderGrab(@Path("orderId") orderId: Long): ApiEnvelope<Unit>

    /** 确认送达（跑腿费结算到配送员校园钱包） */
    @POST("api/rider/orders/{orderId}/deliver")
    suspend fun riderDeliver(@Path("orderId") orderId: Long): ApiEnvelope<Unit>

    // ---------- 管理端-校园配送员管理（仅 ADMIN） ----------
    @GET("api/admin/rider/list")
    suspend fun adminRiderList(
        @Query("keyword") keyword: String? = null,
        @Query("pageNum") pageNum: Int = 1,
        @Query("pageSize") pageSize: Int = 10
    ): ApiEnvelope<PageResult<RiderVO>>

    @POST("api/admin/rider/create")
    suspend fun adminRiderCreate(@Body req: RiderSaveDTO): ApiEnvelope<Unit>

    @PUT("api/admin/rider/{id}")
    suspend fun adminRiderUpdate(
        @Path("id") id: Long,
        @Body req: RiderUpdateDTO
    ): ApiEnvelope<Unit>

    /** 管理端待分配配送单 */
    @GET("api/admin/rider/pending-orders")
    suspend fun adminPendingOrders(
        @Query("pageNum") pageNum: Int = 1,
        @Query("pageSize") pageSize: Int = 10
    ): ApiEnvelope<PageResult<OrderVO>>

    /** 兜底指派（校验在岗） */
    @POST("api/admin/rider/assign")
    suspend fun adminRiderAssign(@Body req: RiderAssignDTO): ApiEnvelope<Unit>

    @POST("api/admin/rider/{orderId}/deliver")
    suspend fun adminRiderDeliver(@Path("orderId") orderId: Long): ApiEnvelope<Unit>
}
