package com.merugu.college.backend.repository

import com.merugu.college.backend.domain.*
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface CampusRepository : JpaRepository<CampusEntity, UUID> {
    fun findByCode(code: String): CampusEntity?
    fun findAllByActiveTrue(): List<CampusEntity>
}

interface RoleRepository : JpaRepository<RoleEntity, UUID> {
    fun findByCode(code: String): RoleEntity?
}

interface PermissionRepository : JpaRepository<PermissionEntity, UUID> {
    @Query(
        value = """
            SELECT p.code FROM permissions p
            JOIN role_permissions rp ON rp.permission_id = p.id
            WHERE rp.role_id = :roleId
        """,
        nativeQuery = true
    )
    fun findCodesByRoleId(@Param("roleId") roleId: UUID): List<String>
}

interface UserRepository : JpaRepository<UserEntity, UUID> {
    fun findByUsernameIgnoreCaseAndDeletedAtIsNull(username: String): UserEntity?
    fun findByEmailIgnoreCaseAndDeletedAtIsNull(email: String): UserEntity?
    fun findByResetToken(resetToken: String): UserEntity?
    fun findAllByCampusIdAndDeletedAtIsNull(campusId: UUID): List<UserEntity>
}

interface UserModuleOverrideRepository : JpaRepository<UserModuleOverrideEntity, UUID> {
    fun findAllByUserId(userId: UUID): List<UserModuleOverrideEntity>
}

interface AcademicYearRepository : JpaRepository<AcademicYearEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<AcademicYearEntity>
}

interface CourseRepository : JpaRepository<CourseEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<CourseEntity>
}

interface AcademicGroupRepository : JpaRepository<AcademicGroupEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<AcademicGroupEntity>
}

interface MediumRepository : JpaRepository<MediumEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<MediumEntity>
}

interface SyllabusRepository : JpaRepository<SyllabusEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<SyllabusEntity>
}

interface SectionRepository : JpaRepository<SectionEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<SectionEntity>
}

interface SubjectRepository : JpaRepository<SubjectEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<SubjectEntity>
}

interface ParentRepository : JpaRepository<ParentEntity, UUID> {
    fun findByUserId(userId: UUID): ParentEntity?
}

interface StudentRepository : JpaRepository<StudentEntity, UUID> {
    fun findAllByCampusIdAndDeletedAtIsNull(campusId: UUID): List<StudentEntity>
    fun findByUserIdAndDeletedAtIsNull(userId: UUID): StudentEntity?
    fun findAllByParentIdAndDeletedAtIsNull(parentId: UUID): List<StudentEntity>
}

interface AdmissionRepository : JpaRepository<AdmissionEntity, UUID> {
    fun findAllByCampusIdOrderByCreatedAtDesc(campusId: UUID): List<AdmissionEntity>
}

interface CampaignRepository : JpaRepository<CampaignEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<CampaignEntity>
}

interface AgentRepository : JpaRepository<AgentEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<AgentEntity>
    fun findByUserId(userId: UUID): AgentEntity?
}

interface LeadRepository : JpaRepository<LeadEntity, UUID> {
    fun findAllByCampusIdOrderByCreatedAtDesc(campusId: UUID): List<LeadEntity>
    fun findAllByCampusIdAndAssignedAgentIdOrderByCreatedAtDesc(campusId: UUID, agentId: UUID): List<LeadEntity>
}

interface LeadFollowupRepository : JpaRepository<LeadFollowupEntity, UUID> {
    fun findAllByLeadIdOrderByCreatedAtDesc(leadId: UUID): List<LeadFollowupEntity>
}

interface ReferralRepository : JpaRepository<ReferralEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<ReferralEntity>
}

interface FeeAssignmentRepository : JpaRepository<FeeAssignmentEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<FeeAssignmentEntity>
    fun findAllByStudentId(studentId: UUID): List<FeeAssignmentEntity>
}

interface PaymentRepository : JpaRepository<PaymentEntity, UUID> {
    fun findAllByCampusIdOrderByPaidAtDesc(campusId: UUID): List<PaymentEntity>
    fun findAllByStudentIdOrderByPaidAtDesc(studentId: UUID): List<PaymentEntity>
    fun findByGatewayOrderId(orderId: String): PaymentEntity?
}

interface AttendanceSettingsRepository : JpaRepository<AttendanceSettingsEntity, UUID> {
    fun findByCampusId(campusId: UUID): AttendanceSettingsEntity?
}

interface StudentAttendanceRepository : JpaRepository<StudentAttendanceEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<StudentAttendanceEntity>
    fun findAllByStudentId(studentId: UUID): List<StudentAttendanceEntity>
}

interface ExamRepository : JpaRepository<ExamEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<ExamEntity>
}

interface MarkRepository : JpaRepository<MarkEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<MarkEntity>
    fun findAllByStudentId(studentId: UUID): List<MarkEntity>
    fun findAllByExamId(examId: UUID): List<MarkEntity>
}

interface EntranceCoachingTestRepository : JpaRepository<EntranceCoachingTestEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<EntranceCoachingTestEntity>
    fun findAllByStudentId(studentId: UUID): List<EntranceCoachingTestEntity>
}

interface StudentCertificateRepository : JpaRepository<StudentCertificateEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<StudentCertificateEntity>
    fun findAllByStudentId(studentId: UUID): List<StudentCertificateEntity>
}

interface TeacherRepository : JpaRepository<TeacherEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<TeacherEntity>
}

interface TeacherLeaveRepository : JpaRepository<TeacherLeaveEntity, UUID> {
    fun findAllByTeacherId(teacherId: UUID): List<TeacherLeaveEntity>
}

interface SalaryStructureRepository : JpaRepository<SalaryStructureEntity, UUID> {
    fun findByTeacherId(teacherId: UUID): SalaryStructureEntity?
}

interface PayslipRepository : JpaRepository<PayslipEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<PayslipEntity>
}

interface AssetRepository : JpaRepository<AssetEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<AssetEntity>
}

interface HostelAllocationRepository : JpaRepository<HostelAllocationEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<HostelAllocationEntity>
}

interface TransportRouteRepository : JpaRepository<TransportRouteEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<TransportRouteEntity>
}

interface LibraryBookRepository : JpaRepository<LibraryBookEntity, UUID> {
    fun findAllByCampusId(campusId: UUID): List<LibraryBookEntity>
}

interface NotificationRepository : JpaRepository<NotificationEntity, UUID> {
    fun findAllByCampusIdOrderByCreatedAtDesc(campusId: UUID): List<NotificationEntity>
}

interface AuditLogRepository : JpaRepository<AuditLogEntity, UUID> {
    fun findTop100ByCampusIdOrderByCreatedAtDesc(campusId: UUID): List<AuditLogEntity>
}

interface AiQueryLogRepository : JpaRepository<AiQueryLogEntity, UUID> {
    fun findTop50ByCampusIdOrderByCreatedAtDesc(campusId: UUID): List<AiQueryLogEntity>
}
