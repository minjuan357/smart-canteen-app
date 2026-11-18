package com.smartcanteen.app

import android.app.Application
import com.smartcanteen.app.core.network.AppContainer

class CanteenApplication : Application() {

    // 全局服务容器（轻量手动 DI，替代 Hilt，降低骨架阶段构建复杂度）
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
