package com.merugu.college.backend.service

import com.merugu.college.backend.domain.AuditLogEntity
import com.merugu.college.backend.domain.UserEntity
import com.merugu.college.backend.repository.*
import com.merugu.college.backend.security.AuthenticatedPrincipal
import org.springframework.http.HttpStatus
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

@Service
class RbacAndAuditService(
    private val permissionRepository: PermissionRepository,
    private val overrideRepository: UserModuleOverrideRepository,
    private val studentRepository: StudentRepository,
    private val parentRepository: ParentRepository,
    private val agentRepository: AgentRepository,
    private val auditLogRepository: AuditLogRepository
) {
    fun currentPrincipal(): AuthenticatedPrincipal {
        val auth = SecurityContextHolder.getContext().authentication
        return (auth?.principal as? AuthenticatedPrincipal)
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required")
    }

    fun resolveEffectivePermissions(user: UserEntity): Set<String> {
        val role = user.role ?: return emptySet()
        val base = permissionRepository.findCodesByRoleId(role.id).toMutableSet()
        overrideRepository.findAllByUserId(user.id).forEach { ov ->
            if (ov.granted) base.add(ov.permissionCode) else base.remove(ov.permissionCode)
        }
        return base
    }

    fun requirePermission(permission: String): AuthenticatedPrincipal {
        val principal = currentPrincipal()
        if (principal.roleCode == "SUPER_ADMIN") return principal
        if (!principal.permissions.contains(permission)) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Missing permission: $permission")
        }
        return principal
    }

    fun resolveScopedStudentIds(principal: AuthenticatedPrincipal): Set<UUID>? {
        val userId = UUID.fromString(principal.userId)
        return when (principal.roleCode) {
            "STUDENT" -> {
                val st = studentRepository.findByUserIdAndDeletedAtIsNull(userId)
                if (st != null) setOf(st.id) else emptySet()
            }
            "PARENT" -> {
                val parent = parentRepository.findByUserId(userId)
                if (parent != null) studentRepository.findAllByParentIdAndDeletedAtIsNull(parent.id).map { it.id }.toSet()
                else emptySet()
            }
            else -> null // unrestricted by student ownership
        }
    }

    fun resolveScopedAgentId(principal: AuthenticatedPrincipal): UUID? {
        if (principal.roleCode != "ADMISSION_AGENT") return null
        if (principal.permissions.contains("crm.assign")) return null
        return agentRepository.findByUserId(UUID.fromString(principal.userId))?.id
    }

    fun audit(
        principal: AuthenticatedPrincipal?,
        moduleName: String,
        actionName: String,
        entityType: String,
        entityId: String?,
        summary: String,
        campusId: UUID? = null
    ) {
        val resolvedCampus = campusId ?: principal?.campusId?.let { runCatching { UUID.fromString(it) }.getOrNull() }
        auditLogRepository.save(
            AuditLogEntity(
                campusId = resolvedCampus,
                actorUserId = principal?.userId?.let { runCatching { UUID.fromString(it) }.getOrNull() },
                actorName = principal?.username ?: "SYSTEM",
                actorRole = principal?.roleCode ?: "SYSTEM",
                moduleName = moduleName,
                actionName = actionName,
                entityType = entityType,
                entityId = entityId,
                summary = summary
            )
        )
    }
}
