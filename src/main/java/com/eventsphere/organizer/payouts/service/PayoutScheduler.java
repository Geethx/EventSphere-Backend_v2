package com.eventsphere.organizer.payouts.service;

import com.eventsphere.organizer.events.entity.Event;
import com.eventsphere.organizer.events.entity.EventStatus;
import com.eventsphere.organizer.events.repository.EventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class PayoutScheduler {

    private static final Logger log = LoggerFactory.getLogger(PayoutScheduler.class);

    private final EventRepository eventRepository;
    private final PayoutCommandService payoutCommandService;

    public PayoutScheduler(EventRepository eventRepository, PayoutCommandService payoutCommandService) {
        this.eventRepository = eventRepository;
        this.payoutCommandService = payoutCommandService;
    }

    // Run every 5 minutes
    @Scheduled(fixedRate = 300000)
    public void generatePayoutsForCompletedEvents() {
        log.info("Starting scheduled job: generatePayoutsForCompletedEvents");
        List<Event> completedEvents = eventRepository.findByStatusAndEventDateBefore(EventStatus.PUBLISHED, LocalDateTime.now());

        for (Event event : completedEvents) {
            try {
                payoutCommandService.requestPayout(event.getTenantId(), event.getId());
                log.info("Successfully generated payout for event ID: {}", event.getId());
            } catch (IllegalStateException e) {
                // Payout already requested, no unaccounted revenue, or missing bank profile
                log.debug("Skipped payout for event ID {}: {}", event.getId(), e.getMessage());
            } catch (Exception e) {
                log.error("Failed to generate payout for event ID {}: {}", event.getId(), e.getMessage());
            }
        }
        log.info("Finished scheduled job: generatePayoutsForCompletedEvents");
    }
}
