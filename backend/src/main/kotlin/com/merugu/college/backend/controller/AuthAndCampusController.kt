package com.merugu.college.backend.controller

import com.merugu.college.backend.domain.*
import com.merugu.college.backend.repository.*
import com.merugu.college.backend.security.AuthenticatedPrincipal
import com.merugu.college.backend.security.JwtService
import com.merugu.college.backend.service.RbacAndAuditService
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

data class LoginRequest(
    @field:NotBlank val username: String,
    @field:NotBlank val password: String,
    val campusCode: String? = null
)

data class ForgotPasswordRequest(@field:NotBlank val emailOrUsername: String)
data class ResetPasswordRequest(@field:NotBlank val token: String, @field:NotBlank val newPassword: String)

@RestController
@RequestMapping("/api/v1")
class AuthAndCampusController(
    private val userRepository: UserRepository,
    private val campusRepository: CampusRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService,
    private val rbacService: RbacAndAuditService,
    private val academicYearRepository: AcademicYearRepository,
    private val courseRepository: CourseRepository,
    private val groupRepository: AcademicGroupRepository,
    private val mediumRepository: MediumRepository,
    private val syllabusRepository: SyllabusRepository,
    private val sectionRepository: SectionRepository,
    private val subjectRepository: SubjectRepository,
    private val studentRepository: StudentRepository,
    private val admissionRepository: AdmissionRepository,
    private val feeAssignmentRepository: FeeAssignmentRepository,
    private val leadRepository: LeadRepository,
    private val teacherRepository: TeacherRepository,
    private val examRepository: ExamRepository
) {
    @GetMapping("/campuses/public")
    fun listPublicCampuses(): List<CampusEntity> = campusRepository.findAllByActiveTrue()

    @PostMapping("/auth/login")
    fun login(@Valid @RequestBody req: LoginRequest): Map<String, Any?> {
        val user = userRepository.findByUsernameIgnoreCaseAndDeletedAtIsNull(req.username.trim())
            ?: userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull(req.username.trim())
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials")

        if (!user.active || !passwordEncoder.matches(req.password, user.passwordHash)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials")
        }

        val campus = req.campusCode?.let { campusRepository.findByCode(it) }
            ?: campusRepository.findById(user.campusId).orElseThrow()
        val role = user.role ?: throw ResponseStatusException(HttpStatus.FORBIDDEN, "User has no role")
        val permissions = rbacService.resolveEffectivePermissions(user)

        val principal = AuthenticatedPrincipal(
            userId = user.id.toString(),
            username = user.username,
            roleCode = role.code,
            portalType = role.portalType,
            campusId = campus.id.toString(),
            campusCode = campus.code,
            permissions = permissions
        )

        val accessToken = jwtService.generateToken(principal)
        val refreshToken = jwtService.generateToken(principal, 86400 * 7)
        user.lastLoginAt = Instant.now()
        userRepository.save(user)

        rbacService.audit(principal, "AUTH", "LOGIN", "User", user.id.toString(), "Signed in on ${campus.code}", campus.id)

        val targetRoute = when (role.portalType) {
            "STUDENT", "PARENT" -> "/portal/student"
            "FACULTY" -> "/portal/faculty"
            "AGENT" -> "/portal/agent"
            else -> "/dashboard"
        }

        return mapOf(
            "accessToken" to accessToken,
            "refreshToken" to refreshToken,
            "expiresInSeconds" to 3600,
            "targetRoute" to targetRoute,
            "user" to mapOf(
                "id" to user.id.toString(),
                "username" to user.username,
                "email" to user.email,
                "fullName" to user.fullName,
                "role" to role.code,
                "roleName" to role.name,
                "portalType" to role.portalType,
                "campusId" to campus.id.toString(),
                "campusCode" to campus.code,
                "campusName" to campus.name,
                "permissions" to permissions.sorted()
            )
        )
    }

    @PostMapping("/auth/forgot-password")
    fun forgotPassword(@Valid @RequestBody req: ForgotPasswordRequest): Map<String, Any> {
        val user = userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull(req.emailOrUsername.trim())
            ?: userRepository.findByUsernameIgnoreCaseAndDeletedAtIsNull(req.emailOrUsername.trim())
        if (user != null) {
            val token = UUID.randomUUID().toString().replace("-", "").take(12).uppercase()
            user.resetToken = token
            user.resetTokenExpiresAt = Instant.now().plusSeconds(900)
            userRepository.save(user)
        }
        return mapOf("status" to "RESET_DISPATCHED", "message" to "If the account exists, a password reset instruction has been sent.")
    }

    @PostMapping("/auth/reset-password")
    fun resetPassword(@Valid @RequestBody req: ResetPasswordRequest): Map<String, Any> {
        val user = userRepository.findByResetToken(req.token.trim())
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired reset token")
        if (user.resetTokenExpiresAt?.isBefore(Instant.now()) == true) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Reset token expired")
        }
        user.passwordHash = passwordEncoder.encode(req.newPassword)
        user.resetToken = null
        user.resetTokenExpiresAt = null
        userRepository.save(user)
        return mapOf("status" to "PASSWORD_UPDATED")
    }

    @GetMapping("/auth/me")
    fun me(): AuthenticatedPrincipal = rbacService.currentPrincipal()

    @GetMapping("/overview")
    fun overview(): Map<String, Any> {
        val principal = rbacService.currentPrincipal()
        val campusId = UUID.fromString(principal.campusId)
        val students = studentRepository.findAllByCampusIdAndDeletedAtIsNull(campusId)
        val admissions = admissionRepository.findAllByCampusIdOrderByCreatedAtDesc(campusId)
        val fees = feeAssignmentRepository.findAllByCampusId(campusId)
        val leads = leadRepository.findAllByCampusIdOrderByCreatedAtDesc(campusId)
        val teachers = teacherRepository.findAllByCampusId(campusId)
        val exams = examRepository.findAllByCampusId(campusId)
        val groups = groupRepository.findAllByCampusId(campusId).associateBy { it.id }

        val feesCollected = fees.fold(BigDecimal.ZERO) { acc, f -> acc + f.paidAmount }
        val feesPending = fees.fold(BigDecimal.ZERO) { acc, f -> acc + f.pendingAmount }
        val byGroup = students.groupingBy { groups[it.groupId]?.code ?: "OTHER" }.eachCount()

        return mapOf(
            "campusCode" to principal.campusCode,
            "totalStudents" to students.size,
            "newAdmissions" to admissions.count { it.workflowStage == "ADMISSION_CONFIRMED" },
            "pendingApplications" to admissions.count { it.workflowStage != "ADMISSION_CONFIRMED" && it.workflowStage != "REJECTED" },
            "feesCollected" to feesCollected,
            "feesPending" to feesPending,
            "totalTeachers" to teachers.size,
            "crmLeads" to leads.size,
            "todayFollowups" to leads.count { it.nextFollowupDate == LocalDate.now() },
            "upcomingExams" to exams.size,
            "admissionsByGroup" to byGroup
        )
    }

    @GetMapping("/academics/master")
    fun academicMaster(): Map<String, Any> {
        val campusId = UUID.fromString(rbacService.currentPrincipal().campusId)
        return mapOf(
            "academicYears" to academicYearRepository.findAllByCampusId(campusId),
            "courses" to courseRepository.findAllByCampusId(campusId),
            "groups" to groupRepository.findAllByCampusId(campusId),
            "mediums" to mediumRepository.findAllByCampusId(campusId),
            "syllabi" to syllabusRepository.findAllByCampusId(campusId),
            "sections" to sectionRepository.findAllByCampusId(campusId),
            "subjects" to subjectRepository.findAllByCampusId(campusId)
        )
    }

    @PostMapping("/academics/groups")
    fun createGroup(@RequestBody body: Map<String, String>): AcademicGroupEntity {
        val principal = rbacService.requirePermission("admin.manage")
        val campusId = UUID.fromString(principal.campusId)
        return groupRepository.save(
            AcademicGroupEntity(
                campusId = campusId,
                code = body["code"] ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "code required"),
                name = body["name"] ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "name required"),
                streamCategory = body["streamCategory"] ?: "Science"
            )
        )
    }

    @PostMapping("/academics/sections")
    fun createSection(@RequestBody body: Map<String, String>): SectionEntity {
        val principal = rbacService.requirePermission("admin.manage")
        val campusId = UUID.fromString(principal.campusId)
        return sectionRepository.save(
            SectionEntity(
                campusId = campusId,
                academicYearId = UUID.fromString(body["academicYearId"]),
                courseId = UUID.fromString(body["courseId"]),
                groupId = UUID.fromString(body["groupId"]),
                mediumId = UUID.fromString(body["mediumId"]),
                syllabusId = UUID.fromString(body["syllabusId"]),
                name = body["name"] ?: "Section A",
                batchCode = body["batchCode"],
                roomNumber = body["roomNumber"],
                capacity = body["capacity"]?.toIntOrNull() ?: 60
            )
        )
    }
}
