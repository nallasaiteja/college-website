package com.merugu.college.backend.service

import com.merugu.college.backend.domain.AiQueryLogEntity
import com.merugu.college.backend.repository.*
import com.merugu.college.backend.security.AuthenticatedPrincipal
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class AiQueryResult(
    val answer: String,
    val dataSources: List<String>,
    val providerMode: String,
    val readOnlyEnforced: Boolean = true
)

@Service
class AiAssistantService(
    @Value("\${college.ai.provider:internal-sql-rag}") private val aiProvider: String,
    @Value("\${college.ai.api-key:}") private val aiApiKey: String,
    private val studentRepository: StudentRepository,
    private val groupRepository: AcademicGroupRepository,
    private val feeAssignmentRepository: FeeAssignmentRepository,
    private val leadRepository: LeadRepository,
    private val attendanceRepository: StudentAttendanceRepository,
    private val attendanceSettingsRepository: AttendanceSettingsRepository,
    private val rbacService: RbacAndAuditService,
    private val aiQueryLogRepository: AiQueryLogRepository
) {
    fun answerQuery(principal: AuthenticatedPrincipal, prompt: String): AiQueryResult {
        rbacService.requirePermission("ai.query")
        val campusId = UUID.fromString(principal.campusId)
        val q = prompt.lowercase()
        val sources = mutableListOf<String>()
        val answerParts = mutableListOf<String>()

        // Security guardrail: never execute mutations from AI prompt
        if (listOf("delete ", "update ", "modify ", "change marks", "waive fee").any { q.contains(it) }) {
            return AiQueryResult(
                answer = "Blocked for safety: The AI Assistant operates in read-only query mode and cannot modify fees, marks, attendance, admissions, or student records without explicit authorized workflow confirmation.",
                dataSources = listOf("Security Policy Guardrail"),
                providerMode = aiProvider
            )
        }

        val students = studentRepository.findAllByCampusIdAndDeletedAtIsNull(campusId)
        val groups = groupRepository.findAllByCampusId(campusId).associateBy { it.id }

        if (q.contains("bipc") || q.contains("mpc") || q.contains("mec") || q.contains("cec") || q.contains("student") || q.contains("admission")) {
            if (principal.permissions.contains("students.view") || principal.roleCode == "SUPER_ADMIN") {
                val byGroup = students.groupingBy { groups[it.groupId]?.code ?: "OTHER" }.eachCount()
                val ruralCount = students.count { !it.village.isNullOrBlank() }
                answerParts.add("Active students total: ${students.size} (MPC: ${byGroup["MPC"] ?: 0}, BiPC: ${byGroup["BiPC"] ?: 0}, MEC: ${byGroup["MEC"] ?: 0}, CEC: ${byGroup["CEC"] ?: 0}). Village-origin admissions: $ruralCount.")
                sources.add("students + academic_groups")
            } else {
                answerParts.add("You do not have permission (`students.view`) to view campus-wide student counts.")
            }
        }

        if (q.contains("fee") || q.contains("pending") || q.contains("due") || q.contains("collect")) {
            if (principal.permissions.contains("fees.view") || principal.roleCode == "SUPER_ADMIN") {
                val fees = feeAssignmentRepository.findAllByCampusId(campusId)
                val collected = fees.fold(BigDecimal.ZERO) { acc, f -> acc + f.paidAmount }
                val pending = fees.fold(BigDecimal.ZERO) { acc, f -> acc + f.pendingAmount }
                answerParts.add("Fee summary: ₹${collected.toPlainString()} collected and ₹${pending.toPlainString()} pending across ${fees.size} student accounts.")
                sources.add("fee_assignments")
            } else {
                answerParts.add("Access restricted: `fees.view` permission is required for fee analytics.")
            }
        }

        if (q.contains("attendance") || q.contains("75%") || q.contains("below")) {
            if (principal.permissions.contains("attendance.view") || principal.roleCode == "SUPER_ADMIN") {
                val threshold = attendanceSettingsRepository.findByCampusId(campusId)?.lowAttendanceThreshold ?: 75
                val records = attendanceRepository.findAllByCampusId(campusId)
                val lowStudents = students.filter { st ->
                    val stRecs = records.filter { it.studentId == st.id }
                    if (stRecs.isEmpty()) false
                    else (stRecs.count { it.status == "PRESENT" || it.status == "LATE" } * 100 / stRecs.size) < threshold
                }
                answerParts.add("Configured low-attendance threshold is $threshold%. Students currently flagged below $threshold%: ${lowStudents.size}.")
                sources.add("student_attendance + attendance_settings")
            } else {
                answerParts.add("Access restricted: `attendance.view` permission is required.")
            }
        }

        if (q.contains("follow") || q.contains("lead") || q.contains("crm") || q.contains("village")) {
            if (principal.permissions.contains("crm.view") || principal.roleCode == "SUPER_ADMIN") {
                val agentScope = rbacService.resolveScopedAgentId(principal)
                val leads = if (agentScope != null) leadRepository.findAllByCampusIdAndAssignedAgentIdOrderByCreatedAtDesc(campusId, agentScope)
                else leadRepository.findAllByCampusIdOrderByCreatedAtDesc(campusId)
                val today = LocalDate.now()
                val dueToday = leads.count { it.nextFollowupDate == today }
                val overdue = leads.count { it.nextFollowupDate != null && it.nextFollowupDate!!.isBefore(today) }
                answerParts.add("CRM Leads (${if (agentScope != null) "assigned to you" else "campus-wide"}): ${leads.size} total, $dueToday follow-ups due today, $overdue overdue.")
                sources.add("leads")
            } else {
                answerParts.add("Access restricted: `crm.view` permission is required for CRM leads.")
            }
        }

        val finalAnswer = if (answerParts.isNotEmpty()) answerParts.joinToString(" ")
        else "Permission-aware summary (${principal.roleCode}): Campus has ${students.size} active students. Ask about MPC/BiPC admissions, pending fees, attendance below 75%, or today's CRM follow-ups."

        aiQueryLogRepository.save(
            AiQueryLogEntity(
                campusId = campusId,
                userId = UUID.fromString(principal.userId),
                userRole = principal.roleCode,
                promptText = prompt.take(500),
                responseSummary = finalAnswer.take(1000),
                dataSources = sources.ifEmpty { listOf("role-summary") }.joinToString(", ")
            )
        )

        val modeLabel = if (aiApiKey.isNotBlank()) "$aiProvider (External Key Active)" else "$aiProvider (Built-in RBAC Engine)"
        return AiQueryResult(answer = finalAnswer, dataSources = sources, providerMode = modeLabel)
    }
}
