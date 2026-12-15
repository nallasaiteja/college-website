package com.merugu.college.shared.network

import com.merugu.college.shared.model.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

class CollegeApiClient(
    var baseUrl: String = "http://10.0.2.2:8080"
) {
    private val jsonConfig = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(jsonConfig)
        }
    }

    suspend fun fetchPublicCampuses(): List<CampusSummary> =
        client.get("$baseUrl/api/v1/campuses/public").body()

    suspend fun login(username: String, password: String, campusCode: String?): AuthResponseDto =
        client.post("$baseUrl/api/v1/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginPayload(username = username, password = password, campusCode = campusCode))
        }.body()

    suspend fun fetchOverview(token: String): CollegeOverviewDto =
        client.get("$baseUrl/api/v1/overview") {
            bearerAuth(token)
        }.body()

    suspend fun fetchStudents(token: String): List<StudentDto> =
        client.get("$baseUrl/api/v1/students") {
            bearerAuth(token)
        }.body()

    suspend fun fetchLeads(token: String): List<LeadDto> =
        client.get("$baseUrl/api/v1/crm/leads") {
            bearerAuth(token)
        }.body()

    suspend fun askAi(token: String, prompt: String): AiQueryResultDto =
        client.post("$baseUrl/api/v1/ai/query") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            setBody(mapOf("prompt" to prompt))
        }.body()
}
