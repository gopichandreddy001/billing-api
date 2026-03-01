package com.billing.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

import java.math.BigDecimal;

@Service
public class SmsService {

    @Value("${twilio.account-sid}")
    private String accountSid;

    @Value("${twilio.auth-token}")
    private String authToken;

    @Value("${twilio.from-number}")
    private String fromNumber;

    @Value("${app.base-url}")
    private String baseUrl;

    public void sendBillSms(String toNumber, String customerName, String billNumber, BigDecimal grandTotal) {
        Twilio.init(accountSid, authToken);
        String billLink = baseUrl + "/bill/" + billNumber;
        String messageBody = String.format(
        "Dear %s, your bill %s from Om Sai Services has been created. Total amount: %.2f. View your bill: %s. Thank you for shopping with us!",
        customerName, billNumber, grandTotal, billLink
        );

        Message.creator(
            new PhoneNumber(toNumber),
            new PhoneNumber(fromNumber),
            messageBody
        ).create();
    }
}
