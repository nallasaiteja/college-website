package com.merugu.college.backend.domain

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(name = "attendance_settings")
class AttendanceSettingsEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false, unique = true) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "low_attendance_threshold") var lowAttendanceThreshold: Int = 75,
    @Column(name = "sms_alert_on_absent") var smsAlertOnAbsent: Boolean = true,
    @Column(name = "biometric_sync_enabled") var biometricSyncEnabled: Boolean = true
)

@Entity
@Table(name = "student_attendance")
class StudentAttendanceEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "student_id", nullable = false) var studentId: UUID = UUID.randomUUID(),
    @Column(name = "academic_year_id", nullable = false) var academicYearId: UUID = UUID.randomUUID(),
    @Column(name = "section_id", nullable = false) var sectionId: UUID = UUID.randomUUID(),
    @Column(name = "subject_id") var subjectId: UUID? = null,
    @Column(name = "attendance_date", nullable = false) var attendanceDate: LocalDate = LocalDate.now(),
    @Column(nullable = false) var status: String = "PRESENT",
    @Column(nullable = false) var source: String = "FACULTY_WEB",
    @Column(name = "marked_by") var markedBy: UUID? = null,
    var remarks: String? = null
)

@Entity
@Table(name = "exams")
class ExamEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "academic_year_id", nullable = false) var academicYearId: UUID = UUID.randomUUID(),
    @Column(name = "course_id", nullable = false) var courseId: UUID = UUID.randomUUID(),
    @Column(name = "group_id") var groupId: UUID? = null,
    @Column(nullable = false) var name: String = "",
    @Column(name = "exam_type", nullable = false) var examType: String = "QUARTERLY",
    @Column(name = "start_date", nullable = false) var startDate: LocalDate = LocalDate.now(),
    @Column(name = "end_date", nullable = false) var endDate: LocalDate = LocalDate.now(),
    var published: Boolean = false
)

@Entity
@Table(name = "marks")
class MarkEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "exam_id", nullable = false) var examId: UUID = UUID.randomUUID(),
    @Column(name = "student_id", nullable = false) var studentId: UUID = UUID.randomUUID(),
    @Column(name = "subject_id", nullable = false) var subjectId: UUID = UUID.randomUUID(),
    @Column(name = "max_marks", nullable = false) var maxMarks: BigDecimal = BigDecimal(100),
    @Column(name = "obtained_marks", nullable = false) var obtainedMarks: BigDecimal = BigDecimal.ZERO,
    @Column(name = "is_absent") var isAbsent: Boolean = false,
    @Column(nullable = false) var grade: String = "A",
    @Column(name = "result_status", nullable = false) var resultStatus: String = "PASS",
    @Column(name = "entered_by") var enteredBy: UUID? = null,
    @Column(name = "updated_at") var updatedAt: Instant = Instant.now()
)

@Entity
@Table(name = "entrance_coaching_tests")
class EntranceCoachingTestEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "student_id", nullable = false) var studentId: UUID = UUID.randomUUID(),
    @Column(name = "exam_track", nullable = false) var examTrack: String = "JEE_MAIN",
    @Column(name = "test_name", nullable = false) var testName: String = "",
    @Column(name = "test_date", nullable = false) var testDate: LocalDate = LocalDate.now(),
    @Column(name = "max_score") var maxScore: Int = 300,
    @Column(name = "obtained_score") var obtainedScore: Int = 0,
    @Column(name = "campus_rank") var campusRank: Int = 1,
    var percentile: BigDecimal = BigDecimal.ZERO,
    @Column(name = "weak_subject") var weakSubject: String? = null
)

@Entity
@Table(name = "student_certificates")
class StudentCertificateEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "student_id", nullable = false) var studentId: UUID = UUID.randomUUID(),
    @Column(name = "certificate_type", nullable = false) var certificateType: String = "BONAFIDE",
    @Column(name = "certificate_number", nullable = false, unique = true) var certificateNumber: String = "",
    @Column(name = "issued_date") var issuedDate: LocalDate = LocalDate.now(),
    @Column(name = "issued_by") var issuedBy: UUID? = null,
    var remarks: String? = null
)

@Entity
@Table(name = "teachers")
class TeacherEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "user_id") var userId: UUID? = null,
    @Column(name = "employee_id", nullable = false, unique = true) var employeeId: String = "",
    @Column(name = "full_name", nullable = false) var fullName: String = "",
    @Column(nullable = false) var qualification: String = "",
    @Column(name = "experience_years") var experienceYears: BigDecimal = BigDecimal.ZERO,
    @Column(nullable = false) var department: String = "",
    @Column(nullable = false) var designation: String = "",
    @Column(name = "joining_date", nullable = false) var joiningDate: LocalDate = LocalDate.now(),
    @Column(nullable = false) var mobile: String = "",
    var email: String? = null,
    @Column(name = "attendance_percent") var attendancePercent: BigDecimal = BigDecimal(95),
    var active: Boolean = true
)

@Entity
@Table(name = "teacher_leaves")
class TeacherLeaveEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "teacher_id", nullable = false) var teacherId: UUID = UUID.randomUUID(),
    @Column(name = "leave_type", nullable = false) var leaveType: String = "CASUAL",
    @Column(name = "start_date", nullable = false) var startDate: LocalDate = LocalDate.now(),
    @Column(name = "end_date", nullable = false) var endDate: LocalDate = LocalDate.now(),
    @Column(name = "days_count") var daysCount: Int = 1,
    @Column(nullable = false) var reason: String = "",
    @Column(nullable = false) var status: String = "PENDING",
    @Column(name = "approved_by") var approvedBy: UUID? = null
)

@Entity
@Table(name = "salary_structures")
class SalaryStructureEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "teacher_id", nullable = false, unique = true) var teacherId: UUID = UUID.randomUUID(),
    @Column(name = "basic_pay") var basicPay: BigDecimal = BigDecimal.ZERO,
    var hra: BigDecimal = BigDecimal.ZERO,
    var conveyance: BigDecimal = BigDecimal.ZERO,
    @Column(name = "special_allowance") var specialAllowance: BigDecimal = BigDecimal.ZERO,
    @Column(name = "pf_deduction") var pfDeduction: BigDecimal = BigDecimal.ZERO,
    @Column(name = "tds_deduction") var tdsDeduction: BigDecimal = BigDecimal.ZERO,
    @Column(name = "gross_salary") var grossSalary: BigDecimal = BigDecimal.ZERO,
    @Column(name = "net_salary") var netSalary: BigDecimal = BigDecimal.ZERO
)

@Entity
@Table(name = "payslips")
class PayslipEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "teacher_id", nullable = false) var teacherId: UUID = UUID.randomUUID(),
    @Column(name = "pay_month", nullable = false) var payMonth: String = "",
    @Column(name = "working_days") var workingDays: Int = 26,
    @Column(name = "lop_days") var lopDays: Int = 0,
    @Column(name = "bonus_amount") var bonusAmount: BigDecimal = BigDecimal.ZERO,
    @Column(name = "gross_amount") var grossAmount: BigDecimal = BigDecimal.ZERO,
    @Column(name = "deductions_amount") var deductionsAmount: BigDecimal = BigDecimal.ZERO,
    @Column(name = "net_paid") var netPaid: BigDecimal = BigDecimal.ZERO,
    @Column(name = "payment_status") var paymentStatus: String = "PAID",
    @Column(name = "paid_at") var paidAt: Instant? = Instant.now()
)

@Entity
@Table(name = "assets")
class AssetEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "asset_code", nullable = false, unique = true) var assetCode: String = "",
    @Column(nullable = false) var name: String = "",
    @Column(nullable = false) var category: String = "COMPUTERS",
    @Column(name = "serial_number") var serialNumber: String? = null,
    @Column(name = "purchase_date", nullable = false) var purchaseDate: LocalDate = LocalDate.now(),
    @Column(name = "purchase_cost") var purchaseCost: BigDecimal = BigDecimal.ZERO,
    @Column(name = "vendor_name") var vendorName: String? = null,
    @Column(name = "warranty_expiry") var warrantyExpiry: LocalDate? = null,
    @Column(name = "assigned_to") var assignedTo: String? = null,
    @Column(nullable = false) var location: String = "",
    @Column(name = "next_maintenance_date") var nextMaintenanceDate: LocalDate? = null,
    @Column(nullable = false) var status: String = "ASSIGNED"
)

@Entity
@Table(name = "hostel_allocations")
class HostelAllocationEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "student_id", nullable = false) var studentId: UUID = UUID.randomUUID(),
    @Column(name = "block_name", nullable = false) var blockName: String = "",
    @Column(name = "room_number", nullable = false) var roomNumber: String = "",
    @Column(name = "bed_code", nullable = false) var bedCode: String = "",
    @Column(name = "mess_plan", nullable = false) var messPlan: String = "VEG_NONVEG_STANDARD",
    @Column(name = "warden_name", nullable = false) var wardenName: String = "",
    @Column(name = "monthly_fee") var monthlyFee: BigDecimal = BigDecimal(6500),
    var status: String = "ACTIVE"
)

@Entity
@Table(name = "transport_routes")
class TransportRouteEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "route_code", nullable = false, unique = true) var routeCode: String = "",
    @Column(name = "route_name", nullable = false) var routeName: String = "",
    @Column(name = "vehicle_number", nullable = false) var vehicleNumber: String = "",
    @Column(name = "driver_name", nullable = false) var driverName: String = "",
    @Column(name = "driver_mobile", nullable = false) var driverMobile: String = "",
    @Column(name = "stops_summary", nullable = false) var stopsSummary: String = "",
    var capacity: Int = 45,
    @Column(name = "assigned_students") var assignedStudents: Int = 0,
    @Column(name = "monthly_fee") var monthlyFee: BigDecimal = BigDecimal(2200)
)

@Entity
@Table(name = "library_books")
class LibraryBookEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(nullable = false) var isbn: String = "",
    @Column(nullable = false) var title: String = "",
    @Column(nullable = false) var author: String = "",
    @Column(nullable = false) var category: String = "MPC",
    @Column(name = "total_copies") var totalCopies: Int = 10,
    @Column(name = "available_copies") var availableCopies: Int = 10,
    @Column(name = "shelf_location", nullable = false) var shelfLocation: String = ""
)

@Entity
@Table(name = "notifications")
class NotificationEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "target_role") var targetRole: String? = null,
    @Column(name = "target_user_id") var targetUserId: UUID? = null,
    @Column(nullable = false) var channel: String = "IN_APP",
    @Column(nullable = false) var title: String = "",
    @Column(nullable = false) var message: String = "",
    @Column(name = "delivery_status") var deliveryStatus: String = "SENT",
    @Column(name = "is_read") var isRead: Boolean = false,
    @Column(name = "created_at") var createdAt: Instant = Instant.now()
)

@Entity
@Table(name = "ai_query_logs")
class AiQueryLogEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "user_id", nullable = false) var userId: UUID = UUID.randomUUID(),
    @Column(name = "user_role", nullable = false) var userRole: String = "",
    @Column(name = "prompt_text", nullable = false) var promptText: String = "",
    @Column(name = "response_summary", nullable = false) var responseSummary: String = "",
    @Column(name = "data_sources", nullable = false) var dataSources: String = "",
    @Column(name = "created_at") var createdAt: Instant = Instant.now()
)
