package com.smartcanteen.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "canteen_auth")

/** 用 Jetpack DataStore 持久化登录态（token / 角色 / 用户信息） */
class TokenManager(private val context: Context) {

    companion object {
        private val KEY_TOKEN = stringPreferencesKey("token")
        private val KEY_ROLE = stringPreferencesKey("role")
        private val KEY_USER_ID = stringPreferencesKey("user_id")
        private val KEY_NICKNAME = stringPreferencesKey("nickname")
    }

    val tokenFlow: Flow<String?> = context.authDataStore.data.map { it[KEY_TOKEN] }
    val roleFlow: Flow<String?> = context.authDataStore.data.map { it[KEY_ROLE] }
    /** 登录时已持久化的真实昵称，供「我的」页展示；读不到时 UI 使用通用称呼兜底。 */
    val nicknameFlow: Flow<String?> = context.authDataStore.data.map { it[KEY_NICKNAME] }

    suspend fun getToken(): String? =
        context.authDataStore.data.firstOrNull()?.get(KEY_TOKEN)

    suspend fun saveSession(token: String, role: String, userId: Long, nickname: String) {
        context.authDataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_ROLE] = role
            prefs[KEY_USER_ID] = userId.toString()
            prefs[KEY_NICKNAME] = nickname
        }
    }

    suspend fun clearSession() {
        context.authDataStore.edit { it.clear() }
    }
}
