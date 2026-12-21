package com.eventsphere.superadmin.campaigns.web;

import org.springframework.security.access.prepost.PreAuthorize;
import com.eventsphere.superadmin.campaigns.application.command.BroadcastNewsletterCommand;
import com.eventsphere.superadmin.campaigns.application.command.BroadcastNewsletterCommandHandler;
import com.eventsphere.superadmin.campaigns.application.command.PreviewNewsletterCommand;
import com.eventsphere.superadmin.campaigns.application.command.PreviewNewsletterCommandHandler;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@PreAuthorize("hasRole('SUPER_ADMIN')")
@RequestMapping("/api/v1/superadmin/campaigns")
public class CampaignController {

    private final PreviewNewsletterCommandHandler previewHandler;
    private final BroadcastNewsletterCommandHandler broadcastHandler;
    private final com.eventsphere.superadmin.campaigns.application.command.BroadcastGeneralCampaignCommandHandler generalCampaignHandler;

    private final com.eventsphere.superadmin.campaigns.application.query.GetGeneralCampaignReachQueryHandler reachQueryHandler;

    public CampaignController(PreviewNewsletterCommandHandler previewHandler, BroadcastNewsletterCommandHandler broadcastHandler, com.eventsphere.superadmin.campaigns.application.command.BroadcastGeneralCampaignCommandHandler generalCampaignHandler, com.eventsphere.superadmin.campaigns.application.query.GetGeneralCampaignReachQueryHandler reachQueryHandler) {
        this.previewHandler = previewHandler;
        this.broadcastHandler = broadcastHandler;
        this.generalCampaignHandler = generalCampaignHandler;
        this.reachQueryHandler = reachQueryHandler;
    }

    @GetMapping("/general/reach")
    public long getGeneralCampaignReach(@RequestParam(required = false) String targetRole, @RequestParam(required = false) String targetUniversity) {
        return reachQueryHandler.handle(targetRole, targetUniversity);
    }

    @PostMapping("/general/broadcast")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void broadcastGeneralCampaign(@Valid @RequestBody GeneralCampaignRequest req) {
        generalCampaignHandler.handle(new com.eventsphere.superadmin.campaigns.application.command.BroadcastGeneralCampaignCommand(req));
    }

    @PostMapping("/newsletter/preview")
    public CampaignPreviewResponse previewNewsletter(@Valid @RequestBody NewsletterGenerationRequest req) {
        return previewHandler.handle(new PreviewNewsletterCommand(req));
    }

    @PostMapping("/newsletter/broadcast")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void broadcastNewsletter(@Valid @RequestBody NewsletterGenerationRequest req) {
        broadcastHandler.handle(new BroadcastNewsletterCommand(req));
    }
}
