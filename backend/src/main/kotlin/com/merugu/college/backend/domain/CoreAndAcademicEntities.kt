package com.merugu.college.backend.domain

import jakarta.persistence.*
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(name = "campuses")
class CampusEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(nullable = false, unique = true) var code: String = "",
    @Column(nullable = false) var name: String = "",
    @Column(nullable = false) var city: String = "",
    @Column(nullable = false) var district: String = "",
    @Column(nullable = false) var state: String = "",
    @Column(name = "board_affiliation") var boardAffiliation: String = "BIEAP / TSBIE / CBSE",
    var phone: String? = null,
    var email: String? = null,
    @Column(name = "deployment_mode") var deploymentMode: String = "ON_PREM",
    var active: Boolean = true
)

@Entity
@Table(name = "roles")
class RoleEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(nullable = false, unique = true) var code: String = "",
    @Column(nullable = false) var name: String = "",
    @Column(name = "portal_type", nullable = false) var portalType: String = "ADMIN",
    var description: String? = null
)

@Entity
@Table(name = "permissions")
class PermissionEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(nullable = false, unique = true) var code: String = "",
    @Column(name = "module_name", nullable = false) var moduleName: String = "",
    @Column(name = "action_name", nullable = false) var actionName: String = "",
    var description: String? = null
)

@Entity
@Table(name = "users")
class UserEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(nullable = false, unique = true) var username: String = "",
    @Column(nullable = false, unique = true) var email: String = "",
    var mobile: String? = null,
    @Column(name = "password_hash", nullable = false) var passwordHash: String = "",
    @Column(name = "full_name", nullable = false) var fullName: String = "",
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id", nullable = false)
    var role: RoleEntity? = null,
    var active: Boolean = true,
    @Column(name = "reset_token") var resetToken: String? = null,
    @Column(name = "reset_token_expires_at") var resetTokenExpiresAt: Instant? = null,
    @Column(name = "last_login_at") var lastLoginAt: Instant? = null,
    @Column(name = "created_at") var createdAt: Instant = Instant.now(),
    @Column(name = "updated_at") var updatedAt: Instant = Instant.now(),
    @Column(name = "deleted_at") var deletedAt: Instant? = null
)

@Entity
@Table(name = "user_module_overrides")
class UserModuleOverrideEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "user_id", nullable = false) var userId: UUID = UUID.randomUUID(),
    @Column(name = "permission_code", nullable = false) var permissionCode: String = "",
    var granted: Boolean = true
)

@Entity
@Table(name = "academic_years")
class AcademicYearEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(nullable = false) var name: String = "",
    @Column(name = "start_date", nullable = false) var startDate: LocalDate = LocalDate.now(),
    @Column(name = "end_date", nullable = false) var endDate: LocalDate = LocalDate.now().plusMonths(10),
    @Column(name = "is_current") var isCurrent: Boolean = false,
    var status: String = "ACTIVE"
)

@Entity
@Table(name = "courses")
class CourseEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(nullable = false) var code: String = "",
    @Column(nullable = false) var name: String = "",
    @Column(name = "duration_years") var durationYears: Int = 1,
    var active: Boolean = true
)

@Entity
@Table(name = "academic_groups")
class AcademicGroupEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(nullable = false) var code: String = "",
    @Column(nullable = false) var name: String = "",
    @Column(name = "stream_category", nullable = false) var streamCategory: String = "Science",
    var active: Boolean = true
)

@Entity
@Table(name = "mediums")
class MediumEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(nullable = false) var code: String = "",
    @Column(nullable = false) var name: String = "",
    var active: Boolean = true
)

@Entity
@Table(name = "syllabi")
class SyllabusEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(nullable = false) var code: String = "",
    @Column(nullable = false) var name: String = "",
    @Column(name = "board_name", nullable = false) var boardName: String = "",
    var active: Boolean = true
)

@Entity
@Table(name = "sections")
class SectionEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(name = "academic_year_id", nullable = false) var academicYearId: UUID = UUID.randomUUID(),
    @Column(name = "course_id", nullable = false) var courseId: UUID = UUID.randomUUID(),
    @Column(name = "group_id", nullable = false) var groupId: UUID = UUID.randomUUID(),
    @Column(name = "medium_id", nullable = false) var mediumId: UUID = UUID.randomUUID(),
    @Column(name = "syllabus_id", nullable = false) var syllabusId: UUID = UUID.randomUUID(),
    @Column(nullable = false) var name: String = "",
    @Column(name = "batch_code") var batchCode: String? = null,
    @Column(name = "room_number") var roomNumber: String? = null,
    var capacity: Int = 60,
    var active: Boolean = true
)

@Entity
@Table(name = "subjects")
class SubjectEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id", nullable = false) var campusId: UUID = UUID.randomUUID(),
    @Column(nullable = false) var code: String = "",
    @Column(nullable = false) var name: String = "",
    @Column(name = "subject_type", nullable = false) var subjectType: String = "THEORY",
    @Column(name = "max_marks") var maxMarks: Int = 100,
    @Column(name = "pass_marks") var passMarks: Int = 35,
    var active: Boolean = true
)

@Entity
@Table(name = "audit_logs")
class AuditLogEntity(
    @Id val id: UUID = UUID.randomUUID(),
    @Column(name = "campus_id") var campusId: UUID? = null,
    @Column(name = "actor_user_id") var actorUserId: UUID? = null,
    @Column(name = "actor_name") var actorName: String? = null,
    @Column(name = "actor_role") var actorRole: String? = null,
    @Column(name = "module_name", nullable = false) var moduleName: String = "",
    @Column(name = "action_name", nullable = false) var actionName: String = "",
    @Column(name = "entity_type", nullable = false) var entityType: String = "",
    @Column(name = "entity_id") var entityId: String? = null,
    @Column(nullable = false) var summary: String = "",
    @Column(name = "ip_address") var ipAddress: String? = null,
    @Column(name = "created_at") var createdAt: Instant = Instant.now()
)
