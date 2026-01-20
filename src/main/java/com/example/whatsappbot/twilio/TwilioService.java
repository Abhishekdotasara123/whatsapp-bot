package com.example.whatsappbot.twilio;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import com.example.whatsappbot.config.BotConfigProperties;

@Slf4j
@Service
public class TwilioService {

    private final BotConfigProperties config;

    public TwilioService(BotConfigProperties config) {
        log.info("Initializing TwilioService bean");
        this.config = config;
    }

    public void sendMessage(String to, String message) {

        log.info("Preparing to send WhatsApp message via Twilio");
        log.debug("Recipient number: {}", to);
        log.debug("Message content: {}", message);

        if (to == null || to.isBlank()) {
            log.error("Recipient number is null or empty. Aborting send.");
            return;
        }

        if (message == null || message.isBlank()) {
            log.error("Message body is empty. Aborting send.");
            return;
        }

        String sender = config.getTwilio().getWhatsappNumber();
        log.debug("Configured Twilio WhatsApp sender: {}", sender);

        try {
            log.info("Calling Twilio API to send WhatsApp message");

            Message.creator(
                    new PhoneNumber("whatsapp:" + to),
                    new PhoneNumber(sender),
                    message
            ).create();

            log.info("WhatsApp message successfully sent to {}", to);

        } catch (Exception ex) {
            log.error("Twilio API failed while sending WhatsApp message to {}", to, ex);
        }
    }
}
