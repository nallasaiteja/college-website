package com.merugu.college.backend.controller

import com.merugu.college.backend.domain.*
import com.merugu.college.backend.repository.*
import com.merugu.college.backend.service.RbacAndAuditService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@RestController
@RequestMapping("/api/v1")
class StudentAdmissionCrmController(
    private val studentRepository: StudentRepository,
    private val admissionRepository: AdmissionRepository,
    private val certificateRepository: StudentCertificateRepository,
    private val leadRepository: LeadRepository,
    private val followupRepository: LeadFollowupRepository,
    private val campaignRepository: CampaignRepository,
    private val agentRepository: AgentRepository,
    private val referralRepository: ReferralRepository,
    private val rbacService: RbacAndAuditService
) {
    @GetMapping("/students")
    fun listStudents(
        @RequestParam(required = false) search: String?,
        @RequestParam(required = false) groupId: UUID?,
        @RequestParam(required = false) mediumId: UUID?,
        @RequestParam(required = false) syllabusId: UUID?
    ): List<StudentEntity> {
        val principal = rbacService.requirePermission("students.view")
        val campusId = UUID.fromString(principal.campusId)
        val scopedIds = rbacService.resolveScopedStudentIds(principal)

        return studentRepository.findAllByCampusIdAndDeletedAtIsNull(campusId).filter { s ->
            (scopedIds == null || scopedIds.contains(s.id)) &&
                (groupId == null || s.groupId == groupId) &&
                (mediumId == null || s.mediumId == mediumId) &&
                (syllabusId == null || s.syllabusId == syllabusId) &&
                (search.isNullOrBlank() || listOfNotNull(s.fullName, s.admissionNumber, s.mobile, s.village, s.district)
                    .any { it.contains(search, ignoreCase = true) })
        }
    }

    @PostMapping("/students")
    fun createStudent(@RequestBody body: Map<String, String>): StudentEntity {
        val principal = rbacService.requirePermission("students.create")
        val campusId = UUID.fromString(principal.campusId)
        val admNo = body["admissionNumber"]?.takeIf { it.isNotBlank() } ?: "ADM-${LocalDate.now().year}-${(1000..9999).random()}"
        val saved = studentRepository.save(
            StudentEntity(
                campusId = campusId,
                admissionNumber = admNo,
                applicationNumber = body["applicationNumber"] ?: "APP-${System.currentTimeMillis() % 100000}",
                rollNumber = body["rollNumber"],
                fullName = body["fullName"] ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "fullName required"),
                gender = body["gender"] ?: "Male",
                mobile = body["mobile"] ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "mobile required"),
                email = body["email"],
                village = body["village"],
                mandal = body["mandal"],
                district = body["district"],
                state = body["state"] ?: "Telangana",
                previousSchool = body["previousSchool"],
                previousMarksPercent = body["previousMarksPercent"]?.toBigDecimalOrNull(),
                academicYearId = UUID.fromString(body["academicYearId"]),
                courseId = UUID.fromString(body["courseId"]),
                groupId = UUID.fromString(body["groupId"]),
                mediumId = UUID.fromString(body["mediumId"]),
                syllabusId = UUID.fromString(body["syllabusId"]),
                sectionId = body["sectionId"]?.takeIf { it.isNotBlank() }?.let { UUID.fromString(it) },
                coachingTrack = body["coachingTrack"] ?: "REGULAR"
            )
        )
        rbacService.audit(principal, "STUDENTS", "CREATE", "Student", saved.id.toString(), "Enrolled ${saved.fullName} (${saved.admissionNumber})")
        return saved
    }

    @GetMapping("/admissions")
    fun listAdmissions(): List<AdmissionEntity> {
        val principal = rbacService.requirePermission("admissions.view")
        return admissionRepository.findAllByCampusIdOrderByCreatedAtDesc(UUID.fromString(principal.campusId))
    }

    @PostMapping("/admissions")
    fun createAdmission(@RequestBody body: Map<String, String>): AdmissionEntity {
        val principal = rbacService.requirePermission("admissions.create")
        val campusId = UUID.fromString(principal.campusId)
        val appNo = "APP-${LocalDate.now().year}-${(10000..99999).random()}"
        val saved = admissionRepository.save(
            AdmissionEntity(
                campusId = campusId,
                applicationNumber = appNo,
                studentName = body["studentName"] ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "studentName required"),
                parentName = body["parentName"] ?: "",
                mobile = body["mobile"] ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "mobile required"),
                applicationMode = body["applicationMode"] ?: "OFFLINE",
                academicYearId = UUID.fromString(body["academicYearId"]),
                courseId = UUID.fromString(body["courseId"]),
                groupId = UUID.fromString(body["groupId"]),
                mediumId = UUID.fromString(body["mediumId"]),
                syllabusId = UUID.fromString(body["syllabusId"]),
                workflowStage = body["workflowStage"] ?: "APPLICATION",
                remarks = body["remarks"]
            )
        )
        rbacService.audit(principal, "ADMISSIONS", "CREATE", "Admission", saved.id.toString(), "Created application $appNo for ${saved.studentName}")
        return saved
    }

    @PatchMapping("/admissions/{id}/advance")
    fun advanceAdmission(@PathVariable id: UUID, @RequestBody body: Map<String, String>): AdmissionEntity {
        val principal = rbacService.requirePermission("admissions.approve")
        val adm = admissionRepository.findById(id).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        val nextStage = body["workflowStage"] ?: "ADMISSION_CONFIRMED"
        adm.workflowStage = nextStage
        adm.documentsVerified = body["documentsVerified"]?.toBooleanStrictOrNull() ?: adm.documentsVerified
        if (nextStage == "ADMISSION_APPROVAL" || nextStage == "ADMISSION_CONFIRMED") {
            adm.approvedBy = UUID.fromString(principal.userId)
            adm.approvedAt = Instant.now()
            if (adm.admissionNumber == null) {
                adm.admissionNumber = "ADM-${LocalDate.now().year}-${(100..999).random()}"
            }
        }
        adm.updatedAt = Instant.now()
        val saved = admissionRepository.save(adm)
        rbacService.audit(principal, "ADMISSIONS", "ADVANCE_STAGE", "Admission", adm.id.toString(), "Moved ${adm.applicationNumber} to $nextStage")
        return saved
    }

    @GetMapping("/certificates")
    fun listCertificates(): List<StudentCertificateEntity> {
        val principal = rbacService.requirePermission("students.view")
        val scopedIds = rbacService.resolveScopedStudentIds(principal)
        return certificateRepository.findAllByCampusId(UUID.fromString(principal.campusId))
            .filter { scopedIds == null || scopedIds.contains(it.studentId) }
    }

    @PostMapping("/certificates")
    fun issueCertificate(@RequestBody body: Map<String, String>): StudentCertificateEntity {
        val principal = rbacService.requirePermission("students.edit")
        val certType = body["certificateType"] ?: "BONAFIDE"
        val certNo = "CERT-${certType.take(3)}-${(10000..99999).random()}"
        val saved = certificateRepository.save(
            StudentCertificateEntity(
                campusId = UUID.fromString(principal.campusId),
                studentId = UUID.fromString(body["studentId"]),
                certificateType = certType,
                certificateNumber = certNo,
                issuedBy = UUID.fromString(principal.userId),
                remarks = body["remarks"]
            )
        )
        rbacService.audit(principal, "CERTIFICATES", "ISSUE", "StudentCertificate", saved.id.toString(), "Issued $certType ($certNo)")
        return saved
    }

    @GetMapping("/crm/leads")
    fun listLeads(): List<LeadEntity> {
        val principal = rbacService.requirePermission("crm.view")
        val campusId = UUID.fromString(principal.campusId)
        val agentId = rbacService.resolveScopedAgentId(principal)
        return if (agentId != null) leadRepository.findAllByCampusIdAndAssignedAgentIdOrderByCreatedAtDesc(campusId, agentId)
        else leadRepository.findAllByCampusIdOrderByCreatedAtDesc(campusId)
    }

    @PostMapping("/crm/leads")
    fun createLead(@RequestBody body: Map<String, String>): LeadEntity {
        val principal = rbacService.requirePermission("crm.create")
        val campusId = UUID.fromString(principal.campusId)
        val agentId = body["assignedAgentId"]?.takeIf { it.isNotBlank() }?.let { UUID.fromString(it) }
            ?: rbacService.resolveScopedAgentId(principal)
        val saved = leadRepository.save(
            LeadEntity(
                campusId = campusId,
                studentName = body["studentName"] ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "studentName required"),
                parentName = body["parentName"] ?: "",
                mobile = body["mobile"] ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "mobile required"),
                whatsapp = body["whatsapp"],
                village = body["village"],
                town = body["town"],
                city = body["city"],
                mandal = body["mandal"],
                district = body["district"],
                previousSchool = body["previousSchool"],
                interestedGroup = body["interestedGroup"] ?: "MPC",
                interestedMedium = body["interestedMedium"] ?: "English",
                interestedSyllabus = body["interestedSyllabus"] ?: "State",
                leadSource = body["leadSource"] ?: "Agent",
                assignedAgentId = agentId,
                pipelineStage = body["pipelineStage"] ?: "NEW_LEAD",
                nextFollowupDate = body["nextFollowupDate"]?.takeIf { it.isNotBlank() }?.let { LocalDate.parse(it) },
                remarks = body["remarks"]
            )
        )
        rbacService.audit(principal, "CRM", "CREATE_LEAD", "Lead", saved.id.toString(), "Lead created for ${saved.studentName}")
        return saved
    }

    @PatchMapping("/crm/leads/{id}/stage")
    fun updateLeadStage(@PathVariable id: UUID, @RequestBody body: Map<String, String>): LeadEntity {
        val principal = rbacService.requirePermission("crm.create")
        val lead = leadRepository.findById(id).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        lead.pipelineStage = body["pipelineStage"] ?: lead.pipelineStage
        body["nextFollowupDate"]?.takeIf { it.isNotBlank() }?.let { lead.nextFollowupDate = LocalDate.parse(it) }
        body["remarks"]?.let { lead.remarks = it }
        lead.updatedAt = Instant.now()
        return leadRepository.save(lead)
    }

    @PostMapping("/crm/leads/{id}/followups")
    fun addFollowup(@PathVariable id: UUID, @RequestBody body: Map<String, String>): LeadFollowupEntity {
        val principal = rbacService.requirePermission("crm.create")
        return followupRepository.save(
            LeadFollowupEntity(
                leadId = id,
                actorUserId = UUID.fromString(principal.userId),
                channel = body["channel"] ?: "CALL",
                outcome = body["outcome"] ?: "CONNECTED",
                notes = body["notes"] ?: "",
                nextFollowupDate = body["nextFollowupDate"]?.takeIf { it.isNotBlank() }?.let { LocalDate.parse(it) }
            )
        )
    }

    @GetMapping("/campaigns")
    fun listCampaigns(): List<CampaignEntity> {
        val principal = rbacService.requirePermission("crm.view")
        return campaignRepository.findAllByCampusId(UUID.fromString(principal.campusId))
    }

    @GetMapping("/agents")
    fun listAgents(): List<AgentEntity> {
        val principal = rbacService.requirePermission("crm.view")
        return agentRepository.findAllByCampusId(UUID.fromString(principal.campusId))
    }

    @GetMapping("/referrals")
    fun listReferrals(): List<ReferralEntity> {
        val principal = rbacService.requirePermission("crm.view")
        return referralRepository.findAllByCampusId(UUID.fromString(principal.campusId))
    }
}
