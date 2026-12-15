package com.merugu.college.backend.domain

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(name = "parents")
class ParentEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "user_id") var userId: UUID? = null,
    @Column(name = "father_name", nullable = false) var fatherName: String = "",
    @Column(name = "mother_name") var motherName: String? = null,
    @Column(name = "guardian_name") var guardianName: String? = null,
    @Column(nullable = false) var mobile: String = "",
    @Column(name = "whatsapp_number") var whatsappNumber: String? = null,
    var email: String? = null,
    var occupation: String? = null,
    var address: String? = null
)

@Entity
@Table(name = "students")
class StudentEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "user_id") var userId: UUID? = null,
    @Column(name = "parent_id") var parentId: UUID? = null,
    @Column(name = "admission_number", nullable = false, unique = true) var admissionNumber: String = "",
    @Column(name = "application_number", unique = true) var applicationNumber: String? = null,
    @Column(name = "roll_number") var rollNumber: String? = null,
    @Column(name = "full_name", nullable = false) var fullName: String = "",
    @Column(name = "photo_url") var photoUrl: String? = null,
    @Column(name = "date_of_birth") var dateOfBirth: LocalDate? = null,
    @Column(nullable = false) var gender: String = "Male",
    @Column(nullable = false) var mobile: String = "",
    var email: String? = null,
    @Column(name = "address_line") var addressLine: String? = null,
    var village: String? = null,
    var mandal: String? = null,
    var district: String? = null,
    var state: String? = "Telangana",
    @Column(name = "pin_code") var pinCode: String? = null,
    @Column(name = "previous_school") var previousSchool: String? = null,
    @Column(name = "previous_marks_percent") var previousMarksPercent: BigDecimal? = null,
    @Column(name = "academic_year_id", nullable = false) var academicYearId: UUID = UUID.randomUUID(),
    @Column(name = "course_id", nullable = false) var courseId: UUID = UUID.randomUUID(),
    @Column(name = "group_id", nullable = false) var groupId: UUID = UUID.randomUUID(),
    @Column(name = "medium_id", nullable = false) var mediumId: UUID = UUID.randomUUID(),
    @Column(name = "syllabus_id", nullable = false) var syllabusId: UUID = UUID.randomUUID(),
    @Column(name = "section_id") var sectionId: UUID? = null,
    @Column(name = "coaching_track") var coachingTrack: String? = "REGULAR",
    @Column(nullable = false) var status: String = "ACTIVE",
    @Column(name = "created_at") var createdAt: Instant = Instant.now(),
    @Column(name = "updated_at") var updatedAt: Instant = Instant.now(),
    @Column(name = "deleted_at") var deletedAt: Instant? = null
)

@Entity
@Table(name = "admissions")
class AdmissionEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "application_number", nullable = false, unique = true) var applicationNumber: String = "",
    @Column(name = "admission_number", unique = true) var admissionNumber: String? = null,
    @Column(name = "lead_id") var leadId: UUID? = null,
    @Column(name = "student_id") var studentId: UUID? = null,
    @Column(name = "student_name", nullable = false) var studentName: String = "",
    @Column(name = "parent_name", nullable = false) var parentName: String = "",
    @Column(nullable = false) var mobile: String = "",
    @Column(name = "application_mode", nullable = false) var applicationMode: String = "OFFLINE",
    @Column(name = "academic_year_id", nullable = false) var academicYearId: UUID = UUID.randomUUID(),
    @Column(name = "course_id", nullable = false) var courseId: UUID = UUID.randomUUID(),
    @Column(name = "group_id", nullable = false) var groupId: UUID = UUID.randomUUID(),
    @Column(name = "medium_id", nullable = false) var mediumId: UUID = UUID.randomUUID(),
    @Column(name = "syllabus_id", nullable = false) var syllabusId: UUID = UUID.randomUUID(),
    @Column(name = "workflow_stage", nullable = false) var workflowStage: String = "APPLICATION",
    @Column(name = "documents_verified") var documentsVerified: Boolean = false,
    @Column(name = "approved_by") var approvedBy: UUID? = null,
    @Column(name = "approved_at") var approvedAt: Instant? = null,
    var remarks: String? = null,
    @Column(name = "created_at") var createdAt: Instant = Instant.now(),
    @Column(name = "updated_at") var updatedAt: Instant = Instant.now()
)

@Entity
@Table(name = "campaigns")
class CampaignEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(nullable = false) var name: String = "",
    @Column(name = "campaign_type", nullable = false) var campaignType: String = "FIELD_VISIT",
    @Column(name = "location_village") var locationVillage: String? = null,
    @Column(name = "location_town") var locationTown: String? = null,
    @Column(name = "location_city") var locationCity: String? = null,
    @Column(name = "location_mandal") var locationMandal: String? = null,
    @Column(name = "location_district") var locationDistrict: String? = null,
    @Column(name = "start_date", nullable = false) var startDate: LocalDate = LocalDate.now(),
    @Column(name = "end_date", nullable = false) var endDate: LocalDate = LocalDate.now().plusMonths(1),
    @Column(name = "target_leads") var targetLeads: Int = 100,
    @Column(name = "target_admissions") var targetAdmissions: Int = 25,
    @Column(name = "budget_amount") var budgetAmount: BigDecimal = BigDecimal.ZERO,
    var status: String = "ACTIVE"
)

@Entity
@Table(name = "agents")
class AgentEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "user_id", nullable = false) var userId: UUID = UUID.randomUUID(),
    @Column(name = "agent_code", nullable = false, unique = true) var agentCode: String = "",
    @Column(name = "assigned_areas", nullable = false) var assignedAreas: String = "",
    @Column(name = "commission_per_admission") var commissionPerAdmission: BigDecimal = BigDecimal(2500),
    var active: Boolean = true
)

@Entity
@Table(name = "leads")
class LeadEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "student_name", nullable = false) var studentName: String = "",
    @Column(name = "parent_name", nullable = false) var parentName: String = "",
    @Column(nullable = false) var mobile: String = "",
    var whatsapp: String? = null,
    var village: String? = null,
    var town: String? = null,
    var city: String? = null,
    var mandal: String? = null,
    var district: String? = null,
    @Column(name = "previous_school") var previousSchool: String? = null,
    @Column(name = "ssc_gpa_or_marks") var sscGpaOrMarks: String? = null,
    @Column(name = "interested_course") var interestedCourse: String? = "Intermediate 1st Year",
    @Column(name = "interested_group", nullable = false) var interestedGroup: String = "MPC",
    @Column(name = "interested_medium", nullable = false) var interestedMedium: String = "English",
    @Column(name = "interested_syllabus", nullable = false) var interestedSyllabus: String = "State",
    @Column(name = "lead_source", nullable = false) var leadSource: String = "Walk-in",
    @Column(name = "campaign_id") var campaignId: UUID? = null,
    @Column(name = "assigned_agent_id") var assignedAgentId: UUID? = null,
    @Column(name = "assigned_staff_id") var assignedStaffId: UUID? = null,
    @Column(name = "pipeline_stage", nullable = false) var pipelineStage: String = "NEW_LEAD",
    @Column(name = "next_followup_date") var nextFollowupDate: LocalDate? = null,
    var remarks: String? = null,
    @Column(name = "created_at") var createdAt: Instant = Instant.now(),
    @Column(name = "updated_at") var updatedAt: Instant = Instant.now()
)

@Entity
@Table(name = "lead_followups")
class LeadFollowupEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "lead_id", nullable = false) var leadId: UUID = UUID.randomUUID(),
    @Column(name = "actor_user_id") var actorUserId: UUID? = null,
    @Column(nullable = false) var channel: String = "CALL",
    @Column(nullable = false) var outcome: String = "",
    @Column(nullable = false) var notes: String = "",
    @Column(name = "next_followup_date") var nextFollowupDate: LocalDate? = null,
    @Column(name = "created_at") var createdAt: Instant = Instant.now()
)

@Entity
@Table(name = "referrals")
class ReferralEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "referred_student_name", nullable = false) var referredStudentName: String = "",
    @Column(name = "parent_name", nullable = false) var parentName: String = "",
    @Column(name = "contact_mobile", nullable = false) var contactMobile: String = "",
    @Column(name = "referrer_type", nullable = false) var referrerType: String = "PARENT",
    @Column(name = "referrer_name", nullable = false) var referrerName: String = "",
    @Column(name = "interested_group", nullable = false) var interestedGroup: String = "MPC",
    @Column(name = "academic_year_id", nullable = false) var academicYearId: UUID = UUID.randomUUID(),
    @Column(name = "pipeline_stage", nullable = false) var pipelineStage: String = "NEW",
    @Column(name = "incentive_eligible") var incentiveEligible: Boolean = true,
    @Column(name = "incentive_amount") var incentiveAmount: BigDecimal = BigDecimal(2000),
    @Column(name = "incentive_status", nullable = false) var incentiveStatus: String = "PENDING"
)

@Entity
@Table(name = "fee_assignments")
class FeeAssignmentEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "student_id", nullable = false) var studentId: UUID = UUID.randomUUID(),
    @Column(name = "academic_year_id", nullable = false) var academicYearId: UUID = UUID.randomUUID(),
    @Column(name = "total_fee", nullable = false) var totalFee: BigDecimal = BigDecimal.ZERO,
    @Column(name = "discount_amount") var discountAmount: BigDecimal = BigDecimal.ZERO,
    @Column(name = "scholarship_amount") var scholarshipAmount: BigDecimal = BigDecimal.ZERO,
    @Column(name = "scholarship_name") var scholarshipName: String? = null,
    @Column(name = "late_fee_amount") var lateFeeAmount: BigDecimal = BigDecimal.ZERO,
    @Column(name = "paid_amount") var paidAmount: BigDecimal = BigDecimal.ZERO,
    @Column(name = "pending_amount", nullable = false) var pendingAmount: BigDecimal = BigDecimal.ZERO,
    @Column(name = "schedule_plan", nullable = false) var schedulePlan: String = "QUARTERLY",
    @Column(nullable = false) var status: String = "PENDING",
    @Column(name = "updated_at") var updatedAt: Instant = Instant.now()
)

@Entity
@Table(name = "payments")
class PaymentEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "student_id", nullable = false) var studentId: UUID = UUID.randomUUID(),
    @Column(name = "fee_assignment_id", nullable = false) var feeAssignmentId: UUID = UUID.randomUUID(),
    @Column(name = "receipt_number", nullable = false, unique = true) var receiptNumber: String = "",
    @Column(nullable = false) var amount: BigDecimal = BigDecimal.ZERO,
    @Column(name = "payment_mode", nullable = false) var paymentMode: String = "UPI",
    @Column(name = "gateway_order_id") var gatewayOrderId: String? = null,
    @Column(name = "gateway_payment_id") var gatewayPaymentId: String? = null,
    @Column(name = "gateway_status", nullable = false) var gatewayStatus: String = "SUCCESS",
    @Column(name = "collected_by") var collectedBy: UUID? = null,
    var remarks: String? = null,
    @Column(name = "paid_at") var paidAt: Instant = Instant.now()
)
