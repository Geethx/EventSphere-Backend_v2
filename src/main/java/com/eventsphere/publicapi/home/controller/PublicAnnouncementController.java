package com.eventsphere.publicapi.home.controller;

import com.eventsphere.publicapi.home.dto.PublicAnnouncementResponse;
import com.eventsphere.publicapi.home.service.HomeQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PublicAnnouncementController {

    private final HomeQueryService homeQueryService;

    public PublicAnnouncementController(HomeQueryService homeQueryService) {
        this.homeQueryService = homeQueryService;
    }

    @GetMapping("/api/public/home/announcements")
    public ResponseEntity<List<PublicAnnouncementResponse>> getActiveAnnouncements() {
        return ResponseEntity.ok(homeQueryService.getActiveAnnouncements());
    }
}
