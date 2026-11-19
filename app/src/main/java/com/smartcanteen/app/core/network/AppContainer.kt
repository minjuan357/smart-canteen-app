package com.smartcanteen.app.core.network

import android.content.Context
import com.smartcanteen.app.core.AppConfig
import com.smartcanteen.app.core.datastore.TokenManager
import kotlinx.coroutines.flow.MutableSharedFlow
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** 轻量服务容器：集中创建并持有 Api、TokenManager 等单例 */
class AppContainer(context: Context) {

    val tokenManager: TokenManager by lazy { TokenManager(context.applicationContext) }

    /** token 失效（HTTP 401）事件：网络层发出，导航层收集后清会话并跳登录页 */
    val unauthorizedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager, unauthorizedEvents))
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    val api: CanteenApi by lazy {
        Retrofit.Builder()
            .baseUrl(AppConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CanteenApi::class.java)
    }
}
