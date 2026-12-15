package com.merugu.college.shared.model

import kotlinx.serialization.Serializable

@Serializable
data class CampusSummary(
    val id: String,
    val code: String,
    val name: String,
    val city: String,
    val state: String,
    val deploymentMode: String = "ON_PREM"
)

@Serializable
data class LoginPayload(
    val username: String,
    val password: String,
    val campusCode: String? = null
)

@Serializable
data class AuthUserDto(
    val id: String,
    val username: String,
    val email: String,
    val fullName: String,
    val role: String,
    val roleName: String = "",
    val portalType: String,
    val campusCode: String,
    val campusName: String,
    val permissions: List<String> = emptyList()
)

@Serializable
data class AuthResponseDto(
    val accessToken: String,
    val refreshToken: String = "",
    val expiresInSeconds: Long = 3600,
    val targetRoute: String = "/dashboard",
    val user: AuthUserDto
)

@Serializable
data class CollegeOverviewDto(
    val campusCode: String,
    val totalStudents: Int,
    val newAdmissions: Int,
    val pendingApplications: Int,
    val totalTeachers: Int,
    val crmLeads: Int,
    val todayFollowups: Int,
    val upcomingExams: Int
)

@Serializable
data class StudentDto(
    val id: String,
    val admissionNumber: String,
    val fullName: String,
    val mobile: String,
    val village: String? = null,
    val district: String? = null,
    val coachingTrack: String? = "REGULAR",
    val status: String = "ACTIVE"
)

@Serializable
data class LeadDto(
    val id: String,
    val studentName: String,
    val parentName: String,
    val mobile: String,
    val village: String? = null,
    val district: String? = null,
    val interestedGroup: String,
    val pipelineStage: String,
    val nextFollowupDate: String? = null
)

@Serializable
data class AiQueryResultDto(
    val answer: String,
    val dataSources: List<String> = emptyList(),
    val providerMode: String = "internal",
    val readOnlyEnforced: Boolean = true
)
