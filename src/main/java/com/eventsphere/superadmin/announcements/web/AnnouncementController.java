package com.eventsphere.superadmin.announcements.web;

import org.springframework.security.access.prepost.PreAuthorize;
import com.eventsphere.superadmin.announcements.entity.Announcement;
import com.eventsphere.superadmin.announcements.application.command.CreateAnnouncementCommand;
import com.eventsphere.superadmin.announcements.application.command.CreateAnnouncementCommandHandler;
import com.eventsphere.superadmin.announcements.application.query.GetAnnouncementsQueryHandler;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@PreAuthorize("hasRole('SUPER_ADMIN')")
@RequestMapping("/api/v1/superadmin/announcements")
public class AnnouncementController {

    private final CreateAnnouncementCommandHandler createHandler;
    private final GetAnnouncementsQueryHandler getHandler;

    public AnnouncementController(CreateAnnouncementCommandHandler createHandler, GetAnnouncementsQueryHandler getHandler) {
        this.createHandler = createHandler;
        this.getHandler = getHandler;
    }

    @GetMapping
    public List<Announcement> listAnnouncements() {
        return getHandler.handle();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Announcement createAnnouncement(@Valid @RequestBody CreateAnnouncementRequest body) {
        CreateAnnouncementCommand command = new CreateAnnouncementCommand(
                body.message(),
                body.bannerColor(),
                body.expiryDate()
        );
        return createHandler.handle(command);
    }
}
