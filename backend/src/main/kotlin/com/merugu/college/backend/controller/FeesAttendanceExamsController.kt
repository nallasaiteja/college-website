package com.merugu.college.backend.controller

import com.merugu.college.backend.domain.*
import com.merugu.college.backend.repository.*
import com.merugu.college.backend.service.PaymentGatewayService
import com.merugu.college.backend.service.RbacAndAuditService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@RestController
@RequestMapping("/api/v1")
class FeesAttendanceExamsController(
    private val feeAssignmentRepository: FeeAssignmentRepository,
    private val paymentRepository: PaymentRepository,
    private val attendanceSettingsRepository: AttendanceSettingsRepository,
    private val attendanceRepository: StudentAttendanceRepository,
    private val examRepository: ExamRepository,
    private val markRepository: MarkRepository,
    private val coachingTestRepository: EntranceCoachingTestRepository,
    private val studentRepository: StudentRepository,
    private val paymentGatewayService: PaymentGatewayService,
    private val rbacService: RbacAndAuditService
) {
    @GetMapping("/fees")
    fun listFees(): List<FeeAssignmentEntity> {
        val principal = rbacService.requirePermission("fees.view")
        val scopedIds = rbacService.resolveScopedStudentIds(principal)
        return feeAssignmentRepository.findAllByCampusId(UUID.fromString(principal.campusId))
            .filter { scopedIds == null || scopedIds.contains(it.studentId) }
    }

    @GetMapping("/payments")
    fun listPayments(): List<PaymentEntity> {
        val principal = rbacService.requirePermission("fees.view")
        val scopedIds = rbacService.resolveScopedStudentIds(principal)
        return paymentRepository.findAllByCampusIdOrderByPaidAtDesc(UUID.fromString(principal.campusId))
            .filter { scopedIds == null || scopedIds.contains(it.studentId) }
    }

    @PostMapping("/payments/orders")
    fun createPaymentOrder(@RequestBody body: Map<String, String>): Map<String, Any> {
        rbacService.requirePermission("fees.view")
        val studentId = body["studentId"] ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "studentId required")
        val amount = body["amount"]?.toDoubleOrNull() ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "amount required")
        return paymentGatewayService.createOrder(studentId, amount)
    }

    @PostMapping("/payments")
    fun recordPayment(@RequestBody body: Map<String, String>): PaymentEntity {
        val principal = rbacService.requirePermission("payments.create")
        val assignmentId = UUID.fromString(body["feeAssignmentId"])
        val assignment = feeAssignmentRepository.findById(assignmentId).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        val amount = body["amount"]?.toBigDecimalOrNull() ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "amount required")

        val receipt = "RCP-${LocalDate.now().year}-${(1000..9999).random()}"
        val payment = paymentRepository.save(
            PaymentEntity(
                campusId = UUID.fromString(principal.campusId),
                studentId = assignment.studentId,
                feeAssignmentId = assignment.id,
                receiptNumber = receipt,
                amount = amount,
                paymentMode = body["paymentMode"] ?: "UPI",
                gatewayOrderId = body["gatewayOrderId"],
                gatewayStatus = "SUCCESS",
                collectedBy = UUID.fromString(principal.userId),
                remarks = body["remarks"]
            )
        )

        assignment.paidAmount = assignment.paidAmount + amount
        assignment.pendingAmount = (assignment.totalFee - assignment.discountAmount - assignment.scholarshipAmount + assignment.lateFeeAmount - assignment.paidAmount).max(BigDecimal.ZERO)
        assignment.status = if (assignment.pendingAmount.compareTo(BigDecimal.ZERO) == 0) "PAID" else "PARTIAL"
        assignment.updatedAt = Instant.now()
        feeAssignmentRepository.save(assignment)

        rbacService.audit(principal, "FEES", "COLLECT_PAYMENT", "Payment", payment.id.toString(), "Collected ₹$amount ($receipt)")
        return payment
    }

    @PostMapping("/payments/webhook")
    fun paymentWebhook(
        @RequestHeader("X-Webhook-Signature", required = false) signature: String?,
        @RequestBody rawPayload: String
    ): Map<String, Any> {
        if (!paymentGatewayService.verifyWebhookSignature(rawPayload, signature)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid payment webhook signature")
        }
        return mapOf("status" to "VERIFIED", "receivedAt" to Instant.now().toString())
    }

    @GetMapping("/attendance")
    fun listAttendance(): Map<String, Any> {
        val principal = rbacService.requirePermission("attendance.view")
        val campusId = UUID.fromString(principal.campusId)
        val scopedIds = rbacService.resolveScopedStudentIds(principal)
        val settings = attendanceSettingsRepository.findByCampusId(campusId)
        val records = attendanceRepository.findAllByCampusId(campusId)
            .filter { scopedIds == null || scopedIds.contains(it.studentId) }
        return mapOf(
            "thresholdPercent" to (settings?.lowAttendanceThreshold ?: 75),
            "records" to records
        )
    }

    @PostMapping("/attendance/bulk")
    fun markBulkAttendance(@RequestBody body: List<Map<String, String>>): List<StudentAttendanceEntity> {
        val principal = rbacService.requirePermission("attendance.create")
        val campusId = UUID.fromString(principal.campusId)
        val saved = body.map { row ->
            StudentAttendanceEntity(
                campusId = campusId,
                studentId = UUID.fromString(row["studentId"]),
                academicYearId = UUID.fromString(row["academicYearId"]),
                sectionId = UUID.fromString(row["sectionId"]),
                subjectId = row["subjectId"]?.takeIf { it.isNotBlank() }?.let { UUID.fromString(it) },
                attendanceDate = row["attendanceDate"]?.let { LocalDate.parse(it) } ?: LocalDate.now(),
                status = row["status"] ?: "PRESENT",
                source = row["source"] ?: "FACULTY_WEB",
                markedBy = UUID.fromString(principal.userId),
                remarks = row["remarks"]
            )
        }
        val persisted = attendanceRepository.saveAll(saved)
        rbacService.audit(principal, "ATTENDANCE", "BULK_MARK", "StudentAttendance", null, "Recorded ${persisted.size} attendance entries")
        return persisted
    }

    @PatchMapping("/attendance/threshold")
    fun updateThreshold(@RequestBody body: Map<String, Int>): AttendanceSettingsEntity {
        val principal = rbacService.requirePermission("admin.manage")
        val campusId = UUID.fromString(principal.campusId)
        val settings = attendanceSettingsRepository.findByCampusId(campusId)
            ?: AttendanceSettingsEntity(campusId = campusId)
        settings.lowAttendanceThreshold = body["lowAttendanceThreshold"] ?: 75
        return attendanceSettingsRepository.save(settings)
    }

    @GetMapping("/exams")
    fun listExams(): List<ExamEntity> {
        val principal = rbacService.requirePermission("marks.view")
        return examRepository.findAllByCampusId(UUID.fromString(principal.campusId))
    }

    @GetMapping("/marks")
    fun listMarks(@RequestParam(required = false) examId: UUID?): List<MarkEntity> {
        val principal = rbacService.requirePermission("marks.view")
        val scopedIds = rbacService.resolveScopedStudentIds(principal)
        val marks = if (examId != null) markRepository.findAllByExamId(examId)
        else markRepository.findAllByCampusId(UUID.fromString(principal.campusId))
        return marks.filter { scopedIds == null || scopedIds.contains(it.studentId) }
    }

    @PostMapping("/marks")
    fun upsertMark(@RequestBody body: Map<String, String>): MarkEntity {
        val principal = rbacService.requirePermission("marks.create")
        val maxMarks = body["maxMarks"]?.toBigDecimalOrNull() ?: BigDecimal(100)
        val obtained = body["obtainedMarks"]?.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val pct = if (maxMarks > BigDecimal.ZERO) (obtained.multiply(BigDecimal(100))).divide(maxMarks, 2, RoundingMode.HALF_UP) else BigDecimal.ZERO
        val grade = when {
            pct >= BigDecimal(90) -> "A+"
            pct >= BigDecimal(80) -> "A"
            pct >= BigDecimal(70) -> "B+"
            pct >= BigDecimal(60) -> "B"
            pct >= BigDecimal(35) -> "C"
            else -> "F"
        }
        val resultStatus = if (pct >= BigDecimal(35)) "PASS" else "FAIL"
        val saved = markRepository.save(
            MarkEntity(
                campusId = UUID.fromString(principal.campusId),
                examId = UUID.fromString(body["examId"]),
                studentId = UUID.fromString(body["studentId"]),
                subjectId = UUID.fromString(body["subjectId"]),
                maxMarks = maxMarks,
                obtainedMarks = obtained,
                grade = grade,
                resultStatus = resultStatus,
                enteredBy = UUID.fromString(principal.userId)
            )
        )
        rbacService.audit(principal, "EXAMS", "UPSERT_MARK", "Mark", saved.id.toString(), "Entered mark $obtained/$maxMarks ($grade)")
        return saved
    }

    @GetMapping("/mark-lists/{studentId}")
    fun studentMarkList(@PathVariable studentId: UUID): Map<String, Any> {
        val principal = rbacService.requirePermission("marks.view")
        val scopedIds = rbacService.resolveScopedStudentIds(principal)
        if (scopedIds != null && !scopedIds.contains(studentId)) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Students can view only their own mark list")
        }
        val student = studentRepository.findById(studentId).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        val marks = markRepository.findAllByStudentId(studentId)
        val totalMax = marks.fold(BigDecimal.ZERO) { acc, m -> acc + m.maxMarks }
        val totalObtained = marks.fold(BigDecimal.ZERO) { acc, m -> acc + m.obtainedMarks }
        val pct = if (totalMax > BigDecimal.ZERO) totalObtained.multiply(BigDecimal(100)).divide(totalMax, 2, RoundingMode.HALF_UP) else BigDecimal.ZERO
        val overallResult = if (marks.any { it.resultStatus == "FAIL" }) "FAIL" else "PASS"
        return mapOf(
            "collegeName" to "Merugu Junior College",
            "campusCode" to principal.campusCode,
            "student" to student,
            "marks" to marks,
            "totalMax" to totalMax,
            "totalObtained" to totalObtained,
            "percentage" to pct,
            "overallResult" to overallResult
        )
    }

    @GetMapping("/coaching/tests")
    fun listCoachingTests(): List<EntranceCoachingTestEntity> {
        val principal = rbacService.requirePermission("marks.view")
        val scopedIds = rbacService.resolveScopedStudentIds(principal)
        return coachingTestRepository.findAllByCampusId(UUID.fromString(principal.campusId))
            .filter { scopedIds == null || scopedIds.contains(it.studentId) }
    }
}
