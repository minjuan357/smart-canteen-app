package com.smartcanteen.app.core

import org.junit.Assert.assertTrue
import org.junit.Test

class AppConfigTest {

    @Test
    fun `base url uses http and ends with slash`() {
        assertTrue(AppConfig.BASE_URL.startsWith("http://"))
        assertTrue(AppConfig.BASE_URL.endsWith("/"))
    }

    @Test
    fun `base url uses backend port`() {
        assertTrue(AppConfig.BASE_URL.contains(":8080"))
    }
}
