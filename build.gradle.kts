// 顶层构建文件：只声明插件，不启用（由 app 模块启用）
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
}
