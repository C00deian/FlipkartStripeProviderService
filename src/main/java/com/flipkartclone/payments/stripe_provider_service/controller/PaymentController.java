package com.flipkartclone.payments.stripe_provider_service.controller;

import com.flipkartclone.payments.stripe_provider_service.stripe.PaymentResponse;
import com.flipkartclone.payments.stripe_provider_service.pojo.CreatePaymentRequest;
import com.flipkartclone.payments.stripe_provider_service.service.interfaces.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/v1/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {



    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayments( @Valid @RequestBody CreatePaymentRequest createPaymentRequest) {
        log.info("this log is just for testing purpose");
        var response = paymentService.createPayment(createPaymentRequest);
        log.info("Payment created successfully. sessionId={}", response.getSessionId());
        return  ResponseEntity.ok(response);
    }

}
