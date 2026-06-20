package com.eventsphere.identity.repository;

import com.eventsphere.identity.entity.User;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, UUID> {

    boolean existsByEmailIgnoreCase(String email);

    Optional<User> findByEmailIgnoreCase(String email);

    @Query(
            """
            SELECT DISTINCT u FROM User u
            LEFT JOIN FETCH u.tenant
            LEFT JOIN FETCH u.attendeeProfile
            LEFT JOIN FETCH u.organizerProfile
            WHERE u.id = :id
            """)
    Optional<User> findWithDetailsById(@Param("id") UUID id);

    long countByTenantIdAndRole(UUID tenantId, com.eventsphere.identity.entity.Role role);
    long countByTenantIdAndRoleAndStatus(UUID tenantId, com.eventsphere.identity.entity.Role role, com.eventsphere.identity.entity.UserStatus status);
    
    java.util.List<User> findByTenantIdAndRoleAndStatus(UUID tenantId, com.eventsphere.identity.entity.Role role, com.eventsphere.identity.entity.UserStatus status);

    java.util.List<User> findByRoleAndStatus(com.eventsphere.identity.entity.Role role, com.eventsphere.identity.entity.UserStatus status);
    long countByRoleAndStatus(com.eventsphere.identity.entity.Role role, com.eventsphere.identity.entity.UserStatus status);

    java.util.List<User> findByStatus(com.eventsphere.identity.entity.UserStatus status);
    long countByStatus(com.eventsphere.identity.entity.UserStatus status);

    java.util.List<User> findByTenantIdAndStatus(UUID tenantId, com.eventsphere.identity.entity.UserStatus status);
    long countByTenantIdAndStatus(UUID tenantId, com.eventsphere.identity.entity.UserStatus status);

    java.util.List<User> findByStatusAndNotificationPreferencesMarketingEmailsEnabledTrue(com.eventsphere.identity.entity.UserStatus status);

    long countByRole(com.eventsphere.identity.entity.Role role);
}
