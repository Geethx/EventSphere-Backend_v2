package com.eventsphere.attendee.wishlist.service;

import com.eventsphere.attendee.wishlist.dto.WishlistResponse;
import com.eventsphere.attendee.wishlist.repository.WishlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Read-only queries for the wishlist (CQRS query side).
 */
@Service
@Transactional(readOnly = true)
public class WishlistQueryService {

    private final WishlistRepository wishlistRepo;

    public WishlistQueryService(WishlistRepository wishlistRepo) {
        this.wishlistRepo = wishlistRepo;
    }

    public List<WishlistResponse> getWishlist(UUID userId) {
        return wishlistRepo.findByUserIdWithEvent(userId)
                .stream()
                .map(WishlistResponse::from)
                .toList();
    }
}
