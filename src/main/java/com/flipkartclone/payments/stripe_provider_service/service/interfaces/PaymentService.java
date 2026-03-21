package com.flipkartclone.payments.stripe_provider_service.service.interfaces;

import com.flipkartclone.payments.stripe_provider_service.stripe.PaymentResponse;
import com.flipkartclone.payments.stripe_provider_service.pojo.CreatePaymentRequest;

public interface PaymentService {
      PaymentResponse createPayment(CreatePaymentRequest createPaymentRequest);
}
