package com.eventsphere.superadmin.campaigns.web;

import com.eventsphere.superadmin.campaigns.application.command.BroadcastNewsletterCommand;
import com.eventsphere.superadmin.campaigns.application.command.BroadcastNewsletterCommandHandler;
import com.eventsphere.superadmin.campaigns.application.command.PreviewNewsletterCommand;
import com.eventsphere.superadmin.campaigns.application.command.PreviewNewsletterCommandHandler;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/superadmin/campaigns")
public class CampaignController {

    private final PreviewNewsletterCommandHandler previewHandler;
    private final BroadcastNewsletterCommandHandler broadcastHandler;

    public CampaignController(PreviewNewsletterCommandHandler previewHandler, BroadcastNewsletterCommandHandler broadcastHandler) {
        this.previewHandler = previewHandler;
        this.broadcastHandler = broadcastHandler;
    }

    @PostMapping("/preview")
    public CampaignPreviewResponse previewNewsletter(@Valid @RequestBody NewsletterGenerationRequest req) {
        return previewHandler.handle(new PreviewNewsletterCommand(req));
    }

    @PostMapping("/broadcast")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void broadcastNewsletter(@Valid @RequestBody NewsletterGenerationRequest req) {
        broadcastHandler.handle(new BroadcastNewsletterCommand(req));
    }
}
