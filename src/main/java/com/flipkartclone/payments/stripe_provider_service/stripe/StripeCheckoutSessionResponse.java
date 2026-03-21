package com.flipkartclone.payments.stripe_provider_service.stripe;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StripeCheckoutSessionResponse {

    private String id;
    private String url;
    private String status;

    @JsonProperty("payment_status")
    private String paymentStatus;
}