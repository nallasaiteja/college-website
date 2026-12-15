package com.merugu.college.shared

import com.merugu.college.shared.model.AuthResponseDto
import com.merugu.college.shared.model.AuthUserDto
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class CollegeModelTest {
    @Test
    fun authResponseSerializationRoundTrip() {
        val sample = AuthResponseDto(
            accessToken = "token-123",
            user = AuthUserDto(
                id = "u-1",
                username = "principal",
                email = "principal@merugujc.edu.in",
                fullName = "Dr. Padmavathi",
                role = "PRINCIPAL",
                portalType = "ADMIN",
                campusCode = "JCE-HYD",
                campusName = "Merugu Junior College",
                permissions = listOf("students.view", "marks.view")
            )
        )
        val encoded = Json.encodeToString(sample)
        val decoded = Json.decodeFromString<AuthResponseDto>(encoded)
        assertEquals("PRINCIPAL", decoded.user.role)
        assertEquals("JCE-HYD", decoded.user.campusCode)
    }
}
