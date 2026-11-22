package com.smartcanteen.app.core.network

import com.smartcanteen.app.core.model.ApiEnvelope

/** UI 层统一状态：加载 / 成功 / 失败 */
sealed interface UiResult<out T> {
    object Loading : UiResult<Nothing>
    data class Success<T>(val data: T) : UiResult<T>
    data class Error(val message: String, val code: Int? = null) : UiResult<Nothing>
}

/**
 * 把后端统一返回体转换为 UI 状态。
 * 只以 code==200 判定成功：写接口（加购/删除/下单/取消等）data 为 null，
 * 若再要求 data!=null 会把成功误判为失败。
 */
@Suppress("UNCHECKED_CAST")
fun <T> ApiEnvelope<T>.toUiResult(): UiResult<T> {
    return if (code == 200) {
        UiResult.Success(data as T) // 写接口 data 为 null，调用方不使用该值，安全
    } else {
        UiResult.Error(message ?: "请求失败", code)
    }
}

/** 统一包裹 suspend 网络调用：业务层不用到处写 try-catch */
suspend fun <T> safeApiCall(block: suspend () -> ApiEnvelope<T>): UiResult<T> {
    return try {
        block().toUiResult()
    } catch (e: Exception) {
        UiResult.Error(e.message ?: "网络异常，请稍后重试")
    }
}
