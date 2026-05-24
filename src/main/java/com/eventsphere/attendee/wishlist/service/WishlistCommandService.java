package com.eventsphere.attendee.wishlist.service;

import com.eventsphere.attendee.tickets.entity.AttendeeEventView;
import com.eventsphere.attendee.tickets.repository.AttendeeEventViewRepository;
import com.eventsphere.attendee.wishlist.dto.WishlistResponse;
import com.eventsphere.attendee.wishlist.entity.Wishlist;
import com.eventsphere.attendee.wishlist.repository.WishlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Write operations for the wishlist feature.
 */
@Service
@Transactional
public class WishlistCommandService {

    private final WishlistRepository wishlistRepo;
    private final AttendeeEventViewRepository eventRepo;

    public WishlistCommandService(WishlistRepository wishlistRepo,
                                  AttendeeEventViewRepository eventRepo) {
        this.wishlistRepo = wishlistRepo;
        this.eventRepo = eventRepo;
    }

    /**
     * Adds an event to the user's wishlist.
     * Throws if already wishlisted.
     */
    public WishlistResponse addToWishlist(UUID userId, UUID eventId) {
        if (wishlistRepo.existsByUserIdAndEventId(userId, eventId)) {
            throw new IllegalStateException("Event is already in your wishlist");
        }

        AttendeeEventView event = eventRepo.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));

        Wishlist wishlist = new Wishlist();
        wishlist.setUserId(userId);
        wishlist.setEvent(event);

        return WishlistResponse.from(wishlistRepo.save(wishlist));
    }

    /**
     * Removes an event from the user's wishlist.
     */
    public void removeFromWishlist(UUID userId, UUID eventId) {
        Wishlist wishlist = wishlistRepo.findByUserIdAndEventId(userId, eventId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "This event is not in your wishlist"));
        wishlistRepo.delete(wishlist);
    }
}
