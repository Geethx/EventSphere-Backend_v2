package com.eventsphere.identity.service;

import java.util.UUID;

/**
 * Server-side integration with Supabase Auth Admin to invite users by email.
 *
 * <p>Production flow (GoTrue REST):
 *
 * <pre>
 * POST {SUPABASE_URL}/auth/v1/invite
 * apikey: {SERVICE_ROLE_KEY}
 * Authorization: Bearer {SERVICE_ROLE_KEY}
 * Content-Type: application/json
 *
 * { "email": "user@example.com", "data": { ... optional app_metadata ... } }
 * </pre>
 *
 * <p>The response includes the new {@code auth.users} row, including {@code id}. That UUID must be used as
 * {@link com.eventsphere.identity.entity.User#getId()} so it stays aligned with Supabase Auth. The user receives
 * an email to set a password (or complete signup) depending on your Supabase Auth templates.
 *
 * <p>Equivalent JS: {@code supabase.auth.admin.inviteUserByEmail(email, options)} — always run with the service
 * role on the server, never from the client.
 *
 * @see <a href="https://supabase.com/docs/reference/javascript/auth-admin-inviteuserbyemail">Supabase inviteUserByEmail</a>
 */
public interface SupabaseInviteClient {

    /**
     * Invites {@code email} via Supabase Admin API and returns the Auth user id and the magic action link.
     */
    SupabaseInviteResult inviteUserByEmail(String email);
}
