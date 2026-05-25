package com.eventsphere.tenantadmin.shared;

import com.eventsphere.identity.entity.User;
import com.eventsphere.identity.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/**
 * Resolves the {@code tenantId} associated with the currently authenticated
 * {@code TENANT_ADMIN} user from the Supabase JWT subject claim.
 *
 * <p>All Tenant Admin CQRS handlers should call {@link #resolveTenantId(JwtAuthenticationToken)}
 * at the start of every operation to enforce tenant isolation.
 */
@Service
public class TenantAdminContextService {

    private final UserRepository userRepository;

    public TenantAdminContextService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Extracts the authenticated user's UUID from the JWT subject claim,
     * loads the {@link User} record, and returns their associated tenant UUID.
     *
     * @param token the Spring Security JWT token from the current request
     * @return the UUID of the tenant this admin belongs to
     * @throws ResponseStatusException 404 if the user or tenant is not found
     */
    @Transactional(readOnly = true)
    public UUID resolveTenantId(JwtAuthenticationToken token) {
        UUID userId = UUID.fromString(token.getName());

        User user = userRepository.findWithDetailsById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Authenticated user not found in the system"));

        if (user.getTenant() == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "This user is not associated with any tenant");
        }

        return user.getTenant().getId();
    }

    /**
     * Returns the full {@link User} record of the currently authenticated admin.
     */
    @Transactional(readOnly = true)
    public User resolveUser(JwtAuthenticationToken token) {
        UUID userId = UUID.fromString(token.getName());
        return userRepository.findWithDetailsById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Authenticated user not found in the system"));
    }
}
