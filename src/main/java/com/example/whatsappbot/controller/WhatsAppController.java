package com.example.whatsappbot.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.whatsappbot.service.WhatsAppService;
import com.example.whatsappbot.model.FlexibleMessageRequest;
import com.example.whatsappbot.twilio.TwilioService;

/**
 * Combined controller for:
 * 1. Incoming WhatsApp webhook from Twilio
 * 2. Manual outbound flexible messaging API
 */
@Slf4j
@CrossOrigin
@RestController
public class WhatsAppController {

    private final WhatsAppService whatsAppService;
    private final TwilioService twilioService;

    public WhatsAppController(WhatsAppService whatsAppService,
                              TwilioService twilioService) {
        log.info("Initializing Combined WhatsAppController bean");
        this.whatsAppService = whatsAppService;
        this.twilioService = twilioService;
    }

    /**
     * Webhook for incoming WhatsApp messages.
     */
    @PostMapping("/webhook")
    public ResponseEntity<Void> receiveMessage(@RequestParam("Body") String body,
                                               @RequestParam("WaId") String from) {

        log.info("Incoming webhook received from Twilio");
        log.debug("Sender WhatsApp ID: {}", from);
        log.debug("Message Body: {}", body);

        try {
            log.info("Delegating incoming message to WhatsAppService");
            whatsAppService.handleMessage(from, body);
            log.info("Incoming message processed successfully");
        } catch (Exception ex) {
            log.error("Error while processing incoming WhatsApp message", ex);
        }

        log.info("Returning HTTP 200 to Twilio");
        return ResponseEntity.ok().build();
    }

    /**
     * Manual flexible outbound messaging API.
     */
    @PostMapping("/api/send")
    public ResponseEntity<String> sendFlexible(@RequestBody FlexibleMessageRequest request) {

        log.info("Manual flexible send API triggered");
        log.debug("Request payload: {}", request);

        try {

            // Broadcast same message to multiple numbers
            if (request.getPhoneNumbers() != null && request.getMessage() != null) {
                log.info("Broadcast mode detected");

                request.getPhoneNumbers().forEach(number -> {
                    log.info("Sending broadcast message to {}", number);
                    twilioService.sendMessage(number, request.getMessage());
                    log.debug("Broadcast sent to {}", number);
                });
            }

            // Personalized messages
            if (request.getPersonalized() != null) {
                log.info("Personalized mode detected");

                request.getPersonalized().forEach(p -> {
                    log.info("Sending personalized message to {}", p.getPhoneNumber());
                    log.debug("Message: {}", p.getMessage());
                    twilioService.sendMessage(p.getPhoneNumber(), p.getMessage());
                    log.debug("Personalized message sent to {}", p.getPhoneNumber());
                });
            }

        } catch (Exception ex) {
            log.error("Error while sending flexible messages", ex);
            return ResponseEntity.internalServerError().body("Failed to send messages");
        }

        log.info("All outbound messages processed successfully");
        return ResponseEntity.ok("Messages sent successfully");
    }
}
