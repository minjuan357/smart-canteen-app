package com.smartcanteen.app.core.network

import com.smartcanteen.app.core.model.ApiEnvelope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UiResultTest {

    @Test
    fun `code 200 maps to success when data is null`() {
        val result = ApiEnvelope<Unit>(code = 200, message = "ok", data = null).toUiResult()

        assertTrue(result is UiResult.Success)
    }

    @Test
    fun `code 200 keeps response data`() {
        val result = ApiEnvelope(code = 200, data = "student").toUiResult()

        assertTrue(result is UiResult.Success)
        assertEquals("student", (result as UiResult.Success).data)
    }

    @Test
    fun `failed code maps to error with code and message`() {
        val result = ApiEnvelope<Unit>(code = 401, message = "未登录").toUiResult()

        assertTrue(result is UiResult.Error)
        assertEquals(401, (result as UiResult.Error).code)
        assertEquals("未登录", result.message)
    }

    @Test
    fun `failed code uses default message when message is null`() {
        val result = ApiEnvelope<Unit>(code = 500, message = null).toUiResult()

        assertTrue(result is UiResult.Error)
        assertEquals("请求失败", (result as UiResult.Error).message)
    }
}
