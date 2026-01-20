package com.example.whatsappbot.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.example.whatsappbot.config.BotConfigProperties;
import com.example.whatsappbot.ai.AIService;
import com.example.whatsappbot.staticreply.StaticReplyService;
import com.example.whatsappbot.twilio.TwilioService;

/**
 * Main service to process incoming messages and send replies.
 */
@Slf4j
@Service
public class WhatsAppService {

    private final BotConfigProperties config;
    private final AIService aiService;
    private final StaticReplyService staticService;
    private final TwilioService twilioService;

    public WhatsAppService(BotConfigProperties config,
                           AIService aiService,
                           StaticReplyService staticService,
                           TwilioService twilioService) {

        log.info("Initializing WhatsAppService bean");
        this.config = config;
        this.aiService = aiService;
        this.staticService = staticService;
        this.twilioService = twilioService;
    }

    /**
     * Handle an incoming message: decide reply and send it.
     */
    public void handleMessage(String fromPhone, String messageBody) {

        log.info("Processing incoming WhatsApp message");
        log.debug("Sender Phone: {}", fromPhone);
        log.debug("Message Body: {}", messageBody);

        String reply;

        try {
            log.info("Bot operating mode: {}", config.getMode());

            if ("ai".equalsIgnoreCase(config.getMode())) {
                log.info("Using AI responder to generate reply");
                reply = aiService.getReply(messageBody);
                log.debug("AI generated reply: {}", reply);
            } else {
                log.info("Using Static responder to generate reply");
                reply = staticService.getReply(messageBody);
                log.debug("Static generated reply: {}", reply);
            }

            log.info("Sending reply via TwilioService");
            twilioService.sendMessage(fromPhone, reply);
            log.info("Reply successfully sent to user");

        } catch (Exception ex) {
            log.error("Error occurred while processing WhatsApp message", ex);
        }
    }
}
