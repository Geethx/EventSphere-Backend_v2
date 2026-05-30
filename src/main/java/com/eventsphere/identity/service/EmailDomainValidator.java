package com.eventsphere.identity.service;

import com.eventsphere.identity.entity.Tenant;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class EmailDomainValidator {

    public void validateEmailDomain(String email, Tenant tenant) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email format");
        }

        String domain = email.substring(email.lastIndexOf('@') + 1).toLowerCase(Locale.ROOT);
        boolean isValid = false;

        if (tenant.getDomain() != null && domain.equalsIgnoreCase(tenant.getDomain())) {
            isValid = true;
        } else if (tenant.getAllowedDomains() != null) {
            isValid = tenant.getAllowedDomains().stream().anyMatch(d -> d.equalsIgnoreCase(domain));
        }

        if (!isValid) {
            throw new IllegalArgumentException("Please use your official university email address associated with the selected campus");
        }
    }
}
