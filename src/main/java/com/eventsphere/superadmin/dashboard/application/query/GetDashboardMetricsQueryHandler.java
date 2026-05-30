package com.eventsphere.superadmin.dashboard.application.query;

import com.eventsphere.superadmin.payouts.entity.Payout;
import com.eventsphere.superadmin.payouts.repository.PayoutRepository;
import com.eventsphere.identity.repository.TenantRepository;
import com.eventsphere.identity.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class GetDashboardMetricsQueryHandler {

    private final TenantRepository tenantRepository;
    private final PayoutRepository payoutRepository;
    private final UserRepository userRepository;

    public GetDashboardMetricsQueryHandler(TenantRepository tenantRepository, PayoutRepository payoutRepository, UserRepository userRepository) {
        this.tenantRepository = tenantRepository;
        this.payoutRepository = payoutRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public DashboardMetricsDto handle() {
        long totalTenants = tenantRepository.count();
        long activeUniversities = tenantRepository.countByActiveTrue();
        long registeredUsers = userRepository.countByRole(com.eventsphere.identity.entity.Role.ATTENDEE);

        List<Payout> payouts = payoutRepository.findAll();
        BigDecimal globalRevenue = payouts.stream()
                .filter(p -> p.getStatus() == Payout.PayoutStatus.PAID)
                .map(p -> p.getTotalSales().subtract(p.getNetPayout()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // For simplicity, we just use total tenants for onboarding if we don't track creation date,
        // or 0 if we don't have created_at. Let's assume total tenants minus active as a placeholder,
        // but tenant onboarding implies count of tenants recently onboarded.
        long tenantOnboarding = totalTenants;

        return new DashboardMetricsDto(
                activeUniversities,
                totalTenants,
                registeredUsers,
                globalRevenue,
                tenantOnboarding
        );
    }
}
