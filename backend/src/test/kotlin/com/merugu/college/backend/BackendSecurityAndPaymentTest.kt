package com.merugu.college.backend

import com.merugu.college.backend.security.AuthenticatedPrincipal
import com.merugu.college.backend.security.JwtService
import com.merugu.college.backend.service.PaymentGatewayService
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class BackendSecurityAndPaymentTest {
    @Test
    fun `jwt roundtrip preserves role campus and permissions`() {
        val jwtService = JwtService("test-secret-key-at-least-32-bytes-long-2026", 3600)
        val principal = AuthenticatedPrincipal(
            userId = "b0000001-0000-0000-0000-000000000001",
            username = "principal",
            roleCode = "PRINCIPAL",
            portalType = "ADMIN",
            campusId = "11111111-1111-1111-1111-111111111111",
            campusCode = "JCE-HYD",
            permissions = setOf("students.view", "marks.view")
        )
        val token = jwtService.generateToken(principal)
        val parsed = jwtService.parseToken(token)
        assertNotNull(parsed)
        assertEquals("PRINCIPAL", parsed?.roleCode)
        assertEquals("JCE-HYD", parsed?.campusCode)
        assertTrue(parsed?.permissions?.contains("marks.view") == true)
    }

    @Test
    fun `payment webhook verifies hmac signature`() {
        val service = PaymentGatewayService("", "", "webhook-secret-123")
        assertFalse(service.verifyWebhookSignature("{\"orderId\":\"ORD-1\"}", "invalid-sig"))
    }
}
