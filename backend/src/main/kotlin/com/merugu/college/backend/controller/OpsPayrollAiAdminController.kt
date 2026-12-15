package com.merugu.college.backend.controller

import com.merugu.college.backend.domain.*
import com.merugu.college.backend.repository.*
import com.merugu.college.backend.service.AiAssistantService
import com.merugu.college.backend.service.AiQueryResult
import com.merugu.college.backend.service.RbacAndAuditService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import java.math.BigDecimal
import java.util.UUID

@RestController
@RequestMapping("/api/v1")
class OpsPayrollAiAdminController(
    private val teacherRepository: TeacherRepository,
    private val leaveRepository: TeacherLeaveRepository,
    private val salaryStructureRepository: SalaryStructureRepository,
    private val payslipRepository: PayslipRepository,
    private val assetRepository: AssetRepository,
    private val hostelRepository: HostelAllocationRepository,
    private val transportRepository: TransportRouteRepository,
    private val libraryRepository: LibraryBookRepository,
    private val notificationRepository: NotificationRepository,
    private val userRepository: UserRepository,
    private val roleRepository: RoleRepository,
    private val permissionRepository: PermissionRepository,
    private val auditLogRepository: AuditLogRepository,
    private val aiAssistantService: AiAssistantService,
    private val rbacService: RbacAndAuditService
) {
    @GetMapping("/teachers")
    fun listTeachers(): List<TeacherEntity> {
        val principal = rbacService.requirePermission("payroll.view")
        return teacherRepository.findAllByCampusId(UUID.fromString(principal.campusId))
    }

    @GetMapping("/payroll/payslips")
    fun listPayslips(): List<PayslipEntity> {
        val principal = rbacService.requirePermission("payroll.view")
        return payslipRepository.findAllByCampusId(UUID.fromString(principal.campusId))
    }

    @PostMapping("/payroll/run")
    fun runMonthlyPayroll(@RequestBody body: Map<String, String>): List<PayslipEntity> {
        val principal = rbacService.requirePermission("payroll.process")
        val campusId = UUID.fromString(principal.campusId)
        val payMonth = body["payMonth"] ?: "2026-12"
        val teachers = teacherRepository.findAllByCampusId(campusId)
        val created = teachers.map { t ->
            val sal = salaryStructureRepository.findByTeacherId(t.id)
            val gross = sal?.grossSalary ?: BigDecimal(55000)
            val net = sal?.netSalary ?: BigDecimal(50000)
            payslipRepository.save(
                PayslipEntity(
                    campusId = campusId,
                    teacherId = t.id,
                    payMonth = payMonth,
                    workingDays = 26,
                    lopDays = 0,
                    grossAmount = gross,
                    deductionsAmount = gross - net,
                    netPaid = net,
                    paymentStatus = "PAID"
                )
            )
        }
        rbacService.audit(principal, "PAYROLL", "RUN_PAYROLL", "Payslip", payMonth, "Processed ${created.size} teacher payslips for $payMonth")
        return created
    }

    @GetMapping("/assets")
    fun listAssets(): List<AssetEntity> {
        val principal = rbacService.requirePermission("assets.manage")
        return assetRepository.findAllByCampusId(UUID.fromString(principal.campusId))
    }

    @PostMapping("/assets")
    fun createAsset(@RequestBody body: Map<String, String>): AssetEntity {
        val principal = rbacService.requirePermission("assets.manage")
        return assetRepository.save(
            AssetEntity(
                campusId = UUID.fromString(principal.campusId),
                assetCode = body["assetCode"] ?: "AST-${(1000..9999).random()}",
                name = body["name"] ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "name required"),
                category = body["category"] ?: "COMPUTERS",
                location = body["location"] ?: "Main Block",
                assignedTo = body["assignedTo"],
                purchaseCost = body["purchaseCost"]?.toBigDecimalOrNull() ?: BigDecimal.ZERO
            )
        )
    }

    @GetMapping("/hostel")
    fun listHostel(): List<HostelAllocationEntity> {
        val principal = rbacService.requirePermission("assets.manage")
        return hostelRepository.findAllByCampusId(UUID.fromString(principal.campusId))
    }

    @GetMapping("/transport")
    fun listTransport(): List<TransportRouteEntity> {
        val principal = rbacService.requirePermission("assets.manage")
        return transportRepository.findAllByCampusId(UUID.fromString(principal.campusId))
    }

    @GetMapping("/library")
    fun listLibrary(): List<LibraryBookEntity> {
        val principal = rbacService.requirePermission("students.view")
        return libraryRepository.findAllByCampusId(UUID.fromString(principal.campusId))
    }

    @GetMapping("/notifications")
    fun listNotifications(): List<NotificationEntity> {
        val principal = rbacService.currentPrincipal()
        return notificationRepository.findAllByCampusIdOrderByCreatedAtDesc(UUID.fromString(principal.campusId))
            .filter { it.targetRole == null || it.targetRole == principal.roleCode }
    }

    @PostMapping("/notifications")
    fun sendNotification(@RequestBody body: Map<String, String>): NotificationEntity {
        val principal = rbacService.requirePermission("admin.manage")
        return notificationRepository.save(
            NotificationEntity(
                campusId = UUID.fromString(principal.campusId),
                targetRole = body["targetRole"],
                channel = body["channel"] ?: "IN_APP",
                title = body["title"] ?: "College Notice",
                message = body["message"] ?: ""
            )
        )
    }

    @PostMapping("/ai/query")
    fun queryAi(@RequestBody body: Map<String, String>): AiQueryResult {
        val principal = rbacService.currentPrincipal()
        val prompt = body["prompt"] ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "prompt required")
        return aiAssistantService.answerQuery(principal, prompt)
    }

    @GetMapping("/admin/rbac")
    fun adminRbacOverview(): Map<String, Any> {
        val principal = rbacService.requirePermission("admin.manage")
        val campusId = UUID.fromString(principal.campusId)
        return mapOf(
            "roles" to roleRepository.findAll(),
            "permissions" to permissionRepository.findAll(),
            "users" to userRepository.findAllByCampusIdAndDeletedAtIsNull(campusId).map {
                mapOf(
                    "id" to it.id,
                    "username" to it.username,
                    "fullName" to it.fullName,
                    "email" to it.email,
                    "role" to it.role?.code,
                    "active" to it.active
                )
            }
        )
    }

    @GetMapping("/admin/audit-logs")
    fun listAuditLogs(): List<AuditLogEntity> {
        val principal = rbacService.requirePermission("admin.manage")
        return auditLogRepository.findTop100ByCampusIdOrderByCreatedAtDesc(UUID.fromString(principal.campusId))
    }
}
