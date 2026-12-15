package com.merugu.college.backend.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.nio.charset.StandardCharsets
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

@Service
class PaymentGatewayService(
    @Value("\${college.payments.key:}") private val paymentKey: String,
    @Value("\${college.payments.secret:}") private val paymentSecret: String,
    @Value("\${college.payments.webhook-secret}") private val webhookSecret: String
) {
    fun createOrder(studentId: String, amount: Double): Map<String, Any> {
        val orderId = "ORD-${System.currentTimeMillis()}"
        return mapOf(
            "orderId" to orderId,
            "studentId" to studentId,
            "amount" to amount,
            "currency" to "INR",
            "gatewayConfigured" to (paymentKey.isNotBlank() && paymentSecret.isNotBlank()),
            "publicKeyHint" to if (paymentKey.isNotBlank()) paymentKey.take(8) + "***" else "SANDBOX_MODE"
        )
    }

    fun verifyWebhookSignature(payload: String, signatureHeader: String?): Boolean {
        if (signatureHeader.isNullOrBlank()) return false
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(webhookSecret.toByteArray(StandardCharsets.UTF_8), "HmacSHA256"))
        val expected = mac.doFinal(payload.toByteArray(StandardCharsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        return expected.equals(signatureHeader.trim(), ignoreCase = true)
    }
}
