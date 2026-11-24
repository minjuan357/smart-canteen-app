package com.smartcanteen.app.core.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import java.lang.reflect.Method

class ApiContractTest {

    @Test
    fun `login and register endpoints match backend contract`() {
        assertPost("login", "api/user/login")
        assertPost("register", "api/user/register")
    }

    @Test
    fun `dish endpoints match backend contract`() {
        assertGet("dishPage", "api/dish/page")
        assertGet("dishDetail", "api/dish/{id}")
        assertGet("dishHot", "api/dish/hot")
    }

    @Test
    fun `order endpoints match backend contract`() {
        assertPost("orderCreate", "api/order")
        assertGet("orderPage", "api/order/page")
        assertPost("orderCancel", "api/order/{id}/cancel")
    }

    @Test
    fun `rider endpoints use campus delivery wording and paths`() {
        assertGet("riderMe", "api/rider/me")
        assertGet("riderPendingOrders", "api/rider/orders/pending")
        assertGet("riderMyOrders", "api/rider/orders/mine")
        assertPost("riderGrab", "api/rider/orders/{orderId}/grab")
        assertPost("riderDeliver", "api/rider/orders/{orderId}/deliver")
    }

    @Test
    fun `cart endpoints cover add update remove and clear`() {
        assertGet("cartList", "api/cart")
        assertPost("cartAdd", "api/cart")
        assertPut("cartUpdate", "api/cart/{dishId}")
        assertDelete("cartRemove", "api/cart/{itemId}")
        assertDelete("cartClear", "api/cart")
    }

    private fun method(name: String): Method =
        CanteenApi::class.java.declaredMethods.first { it.name == name }

    private fun assertGet(name: String, expected: String) {
        val annotation = method(name).getAnnotation(GET::class.java)
        assertNotNull(annotation)
        assertEquals(expected, annotation!!.value)
    }

    private fun assertPost(name: String, expected: String) {
        val annotation = method(name).getAnnotation(POST::class.java)
        assertNotNull(annotation)
        assertEquals(expected, annotation!!.value)
    }

    private fun assertPut(name: String, expected: String) {
        val annotation = method(name).getAnnotation(PUT::class.java)
        assertNotNull(annotation)
        assertEquals(expected, annotation!!.value)
    }

    private fun assertDelete(name: String, expected: String) {
        val annotation = method(name).getAnnotation(DELETE::class.java)
        assertNotNull(annotation)
        assertEquals(expected, annotation!!.value)
    }
}
