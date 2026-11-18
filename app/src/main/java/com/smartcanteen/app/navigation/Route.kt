package com.smartcanteen.app.navigation

/** 路由常量（对应原 Web 系统的 /login、/student、/merchant、/admin、/rider） */
object Route {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val STUDENT = "student"
    const val MERCHANT = "merchant"
    const val ADMIN = "admin"
    const val RIDER = "rider"
}

/** 角色 → 首页路由（与原前端 ROLE_HOME 保持一致） */
fun roleDestination(role: String?): String = when (role) {
    "MERCHANT" -> Route.MERCHANT
    "ADMIN" -> Route.ADMIN
    "RIDER" -> Route.RIDER
    else -> Route.STUDENT
}
