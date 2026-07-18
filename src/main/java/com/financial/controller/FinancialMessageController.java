package com.financial.controller;

import com.financial.service.FinancialMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/messages")
@Tag(name = "Financial Message Controller", description = "Endpoints to process financial messages in XML or ISO20022 formats")
public class FinancialMessageController {

    private final FinancialMessageService messageService;

    public FinancialMessageController(FinancialMessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping(
            value = "/process",
            consumes = {MediaType.APPLICATION_XML_VALUE, MediaType.TEXT_XML_VALUE},
            produces = {MediaType.APPLICATION_XML_VALUE, MediaType.TEXT_XML_VALUE}
    )
    @Operation(
            summary = "Accept financial XML or ISO20022 messages and reply using the same standard",
            description = "Receives a raw payload string, auto-detects if it's general XML or standard ISO20022, persists to storage, and generates a corresponding reply standard payload."
    )
    public ResponseEntity<String> processMessage(@RequestBody String rawPayload) {
        String response = messageService.processMessage(rawPayload);
        return ResponseEntity.ok(response);
    }
}
