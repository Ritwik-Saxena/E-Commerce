package com.example.backendspringproject.controller;

import com.example.backendspringproject.dto.PaymentRequestDto;
import com.example.backendspringproject.service.PaymentService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.net.Webhook;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PaymentController {

    private PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/payments")
    public ResponseEntity<String> createPaymentLink(@RequestBody PaymentRequestDto paymentRequestDto) throws StripeException {
        String paymentLink = paymentService.makePayment(paymentRequestDto.getOrderId(), paymentRequestDto.getAmount());

        return new ResponseEntity<>(paymentLink, HttpStatus.OK);
    }

    @PostMapping("/common-webhook")
    public void handleWebhook(@RequestBody String payload, @RequestHeader("Stripe-Signature") String sigHeader) {
        // Based on the event that triggers the payment gateway, this webhook endpoint contains the logic to make use of that change and perform relevant operations
        // We have to register this endpoint for Stripe to forward the changes to it

        String endpointSecret = "****";

        try {
            Event event = Webhook.constructEvent(payload, sigHeader, endpointSecret);
            System.out.println("Webhook triggered, with type: " + event.getType());
        } catch (SignatureVerificationException e) {
            System.out.println("Webhook signature verification failed");
        }
    }
}
