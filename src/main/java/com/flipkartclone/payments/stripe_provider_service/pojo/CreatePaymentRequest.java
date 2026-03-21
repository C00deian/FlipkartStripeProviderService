package com.flipkartclone.payments.stripe_provider_service.pojo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class CreatePaymentRequest {
    @NotBlank(message = "success URL is missing in the CreatePaymentRequest")
    private String successUrl;
    @NotBlank(message = "cancel URL is missing in the CreatePaymentRequest")
    private String cancelUrl;
    @Valid
    private  List<LineItem> lineItems;
}
