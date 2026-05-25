package com.eventsphere.tenantadmin.dashboard.application.query;

import com.eventsphere.organizer.ticketing.entity.Booking;
import com.eventsphere.organizer.ticketing.repository.BookingRepository;
import com.eventsphere.tenantadmin.dashboard.dto.TicketSalesDataPointDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/**
 * CQRS Query: Aggregates confirmed ticket sales by month for the chart widget.
 * Returns data for the trailing 12 months.
 */
@Service
public class GetTicketSalesQueryHandler {

    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("yyyy-MM");

    private final BookingRepository bookingRepository;

    public GetTicketSalesQueryHandler(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public List<TicketSalesDataPointDto> handle(UUID tenantId) {
        LocalDateTime since = LocalDateTime.now().minusMonths(12);

        List<Booking> bookings = bookingRepository.findConfirmedByTenantIdSince(tenantId, since);

        // Aggregate by month string (yyyy-MM)
        Map<String, long[]> monthly = new TreeMap<>(); // [count, amount-cents]
        for (Booking b : bookings) {
            String period = b.getCreatedAt().format(MONTH_FMT);
            monthly.computeIfAbsent(period, k -> new long[]{0, 0});
            monthly.get(period)[0]++;
            monthly.get(period)[1] += b.getTotalAmount()
                    .multiply(BigDecimal.valueOf(100)).longValue();
        }

        List<TicketSalesDataPointDto> result = new ArrayList<>();
        for (Map.Entry<String, long[]> entry : monthly.entrySet()) {
            long[] data = entry.getValue();
            BigDecimal totalSales = BigDecimal.valueOf(data[1]).divide(BigDecimal.valueOf(100));
            result.add(new TicketSalesDataPointDto(entry.getKey(), data[0], totalSales));
        }
        return result;
    }
}
