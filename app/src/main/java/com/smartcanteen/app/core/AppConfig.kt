package com.smartcanteen.app.core

/**
 * 全局配置
 * ★ 后端地址按运行环境修改（这是 App 能否连上服务器的关键）：
 *   - 模拟器：http://10.0.2.2:8080/
 *   - 真机（同一 WiFi）：http://192.168.x.x:8080/（电脑局域网 IP）
 *   - 公网：内网穿透分配的地址
 */
object AppConfig {
    const val BASE_URL = "http://10.0.2.2:8080/"
}
