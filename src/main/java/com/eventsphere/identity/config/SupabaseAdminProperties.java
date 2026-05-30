package com.eventsphere.identity.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "eventsphere.supabase")
public class SupabaseAdminProperties {

    /**
     * Supabase project URL, e.g. {@code https://xyzcompany.supabase.co} (no trailing path).
     */
    private String url = "";

    /**
     * Service role key (secret). Required for server-side Auth Admin endpoints such as invite-by-email.
     * Never expose this to browsers or mobile clients.
     */
    private String serviceRoleKey = "";

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getServiceRoleKey() {
        return serviceRoleKey;
    }

    public void setServiceRoleKey(String serviceRoleKey) {
        this.serviceRoleKey = serviceRoleKey;
    }

    public boolean isConfigured() {
        return url != null
                && !url.isBlank()
                && serviceRoleKey != null
                && !serviceRoleKey.isBlank();
    }

    public String inviteEndpoint() {
        return trimTrailingSlash(url) + "/auth/v1/invite";
    }

    public String generateLinkEndpoint() {
        return trimTrailingSlash(url) + "/auth/v1/admin/generate_link";
    }

    private static String trimTrailingSlash(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        String v = value.trim();
        while (v.endsWith("/")) {
            v = v.substring(0, v.length() - 1);
        }
        return v;
    }
}
