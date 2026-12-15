package com.merugu.college.backend.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.util.Date
import javax.crypto.SecretKey

data class AuthenticatedPrincipal(
    val userId: String,
    val username: String,
    val roleCode: String,
    val portalType: String,
    val campusId: String,
    val campusCode: String,
    val permissions: Set<String>
)

@Service
class JwtService(
    @Value("\${college.jwt.secret}") private val secret: String,
    @Value("\${college.jwt.expiration-seconds:3600}") private val expirationSeconds: Long
) {
    private val key: SecretKey by lazy {
        val bytes = secret.toByteArray(StandardCharsets.UTF_8)
        Keys.hmacShaKeyFor(if (bytes.size >= 32) bytes else bytes.copyOf(32))
    }

    fun generateToken(principal: AuthenticatedPrincipal, ttlSeconds: Long = expirationSeconds): String {
        val now = Instant.now()
        return Jwts.builder()
            .subject(principal.userId)
            .claim("username", principal.username)
            .claim("role", principal.roleCode)
            .claim("portalType", principal.portalType)
            .claim("campusId", principal.campusId)
            .claim("campusCode", principal.campusCode)
            .claim("permissions", principal.permissions.toList())
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusSeconds(ttlSeconds)))
            .signWith(key)
            .compact()
    }

    fun parseToken(token: String): AuthenticatedPrincipal? {
        return try {
            val claims: Claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .payload
            val perms = (claims["permissions"] as? List<*>)?.mapNotNull { it?.toString() }?.toSet() ?: emptySet()
            AuthenticatedPrincipal(
                userId = claims.subject,
                username = claims["username"]?.toString() ?: "",
                roleCode = claims["role"]?.toString() ?: "STUDENT",
                portalType = claims["portalType"]?.toString() ?: "STUDENT",
                campusId = claims["campusId"]?.toString() ?: "",
                campusCode = claims["campusCode"]?.toString() ?: "JCE-HYD",
                permissions = perms
            )
        } catch (_: Exception) {
            null
        }
    }
}
