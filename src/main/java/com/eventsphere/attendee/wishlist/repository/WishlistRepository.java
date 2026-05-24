package com.eventsphere.attendee.wishlist.repository;

import com.eventsphere.attendee.wishlist.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for wishlist entries.
 */
public interface WishlistRepository extends JpaRepository<Wishlist, UUID> {

    @Query("SELECT w FROM Wishlist w JOIN FETCH w.event WHERE w.userId = :userId ORDER BY w.createdAt DESC")
    List<Wishlist> findByUserIdWithEvent(@Param("userId") UUID userId);

    Optional<Wishlist> findByUserIdAndEventId(UUID userId, UUID eventId);

    boolean existsByUserIdAndEventId(UUID userId, UUID eventId);

    void deleteByUserIdAndEventId(UUID userId, UUID eventId);
}
