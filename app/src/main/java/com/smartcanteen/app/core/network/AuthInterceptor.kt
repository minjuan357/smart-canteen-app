package com.smartcanteen.app.core.network

import com.smartcanteen.app.core.datastore.TokenManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * 请求拦截器：
 *  1. 自动为所有请求加上 JWT（对应 Web 端 axios 请求拦截器）
 *  2. 收到 401（未登录 / token 失效）时发出事件，由导航层清理会话并跳登录页
 */
class AuthInterceptor(
    private val tokenManager: TokenManager,
    private val unauthorizedEvents: MutableSharedFlow<Unit>
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { tokenManager.getToken() }
        val request = if (token.isNullOrBlank()) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        val response = chain.proceed(request)
        if (response.code == 401) {
            // 不在这里直接清会话（OkHttp 线程不宜做 UI 跳转），发事件给导航层统一处理
            unauthorizedEvents.tryEmit(Unit)
        }
        return response
    }
}
