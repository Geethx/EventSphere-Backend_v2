package com.eventsphere.domain;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RefundRequestRepository extends JpaRepository<RefundRequest, UUID> {
    
    @Query("SELECT r FROM RefundRequest r WHERE r.booking.event.organizer.id = :organizerId AND r.status = :status ORDER BY r.requestDate DESC")
    List<RefundRequest> findByOrganizerIdAndStatus(@Param("organizerId") UUID organizerId, @Param("status") String status);
}
