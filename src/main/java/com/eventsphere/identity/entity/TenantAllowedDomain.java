package com.eventsphere.identity.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import java.util.UUID;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "tenant_allowed_domains")
@IdClass(TenantAllowedDomain.TenantAllowedDomainId.class)
public class TenantAllowedDomain {

    @Id
    @Column(name = "tenant_id")
    private UUID tenantId;

    @Id
    @Column(name = "domain")
    private String domain;

    public UUID getTenantId() {
        return tenantId;
    }

    public void setTenantId(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public static class TenantAllowedDomainId implements Serializable {
        private UUID tenantId;
        private String domain;

        public TenantAllowedDomainId() {}

        public TenantAllowedDomainId(UUID tenantId, String domain) {
            this.tenantId = tenantId;
            this.domain = domain;
        }

        public UUID getTenantId() {
            return tenantId;
        }

        public void setTenantId(UUID tenantId) {
            this.tenantId = tenantId;
        }

        public String getDomain() {
            return domain;
        }

        public void setDomain(String domain) {
            this.domain = domain;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            TenantAllowedDomainId that = (TenantAllowedDomainId) o;
            return Objects.equals(tenantId, that.tenantId) && Objects.equals(domain, that.domain);
        }

        @Override
        public int hashCode() {
            return Objects.hash(tenantId, domain);
        }
    }
}
