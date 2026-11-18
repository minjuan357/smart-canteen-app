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
}
