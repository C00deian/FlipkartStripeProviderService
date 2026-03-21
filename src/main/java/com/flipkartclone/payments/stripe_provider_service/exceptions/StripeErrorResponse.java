package com.flipkartclone.payments.stripe_provider_service.exceptions;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
public class StripeErrorResponse {

    private StripeError error;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class StripeError {

        private String message;
        private String param;
        private String type;
        private String code;

    }
}