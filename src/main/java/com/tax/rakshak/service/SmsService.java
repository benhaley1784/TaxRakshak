package com.tax.rakshak.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * SMS Service for sending OTP
 * Ready for Twilio/MSG91 integration
 */
@Slf4j
@Service
public class SmsService {

    @Value("${sms.enabled:false}")
    private boolean smsEnabled;

    @Value("${sms.provider:mock}")
    private String smsProvider;

    @Value("${sms.from.number:+917000000000}")
    private String fromNumber;

    /**
     * Send OTP via SMS
     */
    public void sendOtp(String phoneNumber, String otp) {
        if (!smsEnabled) {
            log.info("SMS disabled - OTP for {}: {}", maskPhoneNumber(phoneNumber), otp);
            return;
        }

        switch (smsProvider.toLowerCase()) {
            case "twilio":
                sendViaTwilio(phoneNumber, otp);
                break;
            case "msg91":
                sendViaMsg91(phoneNumber, otp);
                break;
            default:
                log.info("Mock SMS - OTP for {}: {}", maskPhoneNumber(phoneNumber), otp);
        }
    }

    /**
     * Send OTP via Twilio
     * TODO: Implement actual Twilio integration
     */
    private void sendViaTwilio(String phoneNumber, String otp) {
        log.info("Sending OTP via Twilio to: {}", maskPhoneNumber(phoneNumber));
        
        // TODO: Add Twilio SDK
        // Twilio.init(accountSid, authToken);
        // Message message = Message.creator(
        //     new PhoneNumber("+91" + phoneNumber),
        //     new PhoneNumber(fromNumber),
        //     "Your TaxRakshak OTP is: " + otp + ". Valid for 10 minutes."
        // ).create();
        
        log.info("Mock Twilio - OTP sent: {}", otp);
    }

    /**
     * Send OTP via MSG91
     * TODO: Implement actual MSG91 integration
     */
    private void sendViaMsg91(String phoneNumber, String otp) {
        log.info("Sending OTP via MSG91 to: {}", maskPhoneNumber(phoneNumber));
        
        // TODO: Add MSG91 API integration
        // RestTemplate restTemplate = new RestTemplate();
        // String url = "https://api.msg91.com/api/v5/otp?...";
        // restTemplate.postForEntity(url, request, String.class);
        
        log.info("Mock MSG91 - OTP sent: {}", otp);
    }

    /**
     * Mask phone number for logging
     */
    private String maskPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.length() < 4) {
            return "****";
        }
        return "******" + phoneNumber.substring(phoneNumber.length() - 4);
    }
}

