package com.fintech.invoice.service;

import com.fintech.invoice.event.InvoiceCreatedEvent;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    @Value("${twilio.account-sid}")
    private String accountSid;

    @Value("${twilio.auth-token}")
    private String authToken;

    @Value("${twilio.phone-number}")
    private String fromPhoneNumber;

    @Value("${twilio.default-country-code:+91}")
    private String defaultCountryCode;

    @PostConstruct
    public void initTwilio() {
        Twilio.init(accountSid, authToken);
        log.info("Twilio initialized with Account SID: {}", accountSid);
    }

    @Async
    @EventListener
    public void handleInvoiceCreated(InvoiceCreatedEvent event) {
        // Parallel Task 1: SMS Notification
        sendSmsToCustomer(event);

        // Parallel Task 2: WebSocket Notification to Store Owner
        notifyStoreOwner(event);
    }

    private void sendSmsToCustomer(InvoiceCreatedEvent event) {
        String customerPhone = event.getInvoice().getCustomerPhone();
        // Format phone number to E.164
        String formattedPhone = formatPhoneNumber(customerPhone);
        if (formattedPhone == null) {
            log.error("Invalid phone number format: {}. SMS will not be sent.", customerPhone);
            return;
        }
        
    
        String messageBody = String.format("Dear %s, your invoice #%d of $%s is created. Payment Type: %s. Thank you!",
                event.getInvoice().getCustomerName(),
                event.getInvoice().getId(),
                event.getInvoice().getTotalAmount(),
                event.getInvoice().getPaymentType());

        try {
            log.info("Sending SMS to {} from {}", formattedPhone, fromPhoneNumber);
            Message message = Message.creator(
                    new PhoneNumber(formattedPhone),
                    new PhoneNumber(fromPhoneNumber),
                    messageBody
            ).create();
            log.info("SMS Sent Successfully! SID: {}", message.getSid());
        }
        catch (Exception e) {
            log.error("Failed to send SMS to {}: {}", formattedPhone, e.getMessage(), e);
        }
    }

    private void notifyStoreOwner(InvoiceCreatedEvent event) {
        log.info("Notifying store owner via WebSocket...");
        // Push to topic /topic/invoices
        messagingTemplate.convertAndSend("/topic/invoices", event.getInvoice());
    }

    private String formatPhoneNumber(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        String cleanPhone = phone.trim().replaceAll("\\s+", "");
        
        // Check if already in E.164 format (starts with +)
        if (cleanPhone.startsWith("+")) {
            return cleanPhone;
        }
        
        // If 10 digits, prepend default country code
        if (cleanPhone.matches("\\d{10}")) {
            return defaultCountryCode + cleanPhone;
        }
        
        // If it looks like a number but no country code, try prepending (risky but better than nothing)
        // Or just return null if we want to be strict. Let's return null for anything not 10 digits or E.164
        return null; 
    }
}
