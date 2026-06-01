package com.eventsphere.tenantadmin.disputes.web;

import com.eventsphere.tenantadmin.disputes.application.command.SubmitDisputeCommandHandler;
import com.eventsphere.tenantadmin.disputes.dto.SubmitDisputeRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/public/disputes")
public class PublicDisputeController {

    private final SubmitDisputeCommandHandler submitHandler;

    public PublicDisputeController(SubmitDisputeCommandHandler submitHandler) {
        this.submitHandler = submitHandler;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> submitDispute(@Valid @RequestBody SubmitDisputeRequest request) {
        UUID id = submitHandler.handle(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Dispute submitted successfully.",
                "disputeId", id.toString()
        ));
    }
}
