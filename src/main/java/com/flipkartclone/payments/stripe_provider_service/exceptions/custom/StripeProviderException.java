package com.flipkartclone.payments.stripe_provider_service.exceptions.custom;


import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class StripeProviderException extends RuntimeException {

    private final String errorCode;
    private final HttpStatus httpStatus;

    public StripeProviderException(
            String errorCode,
            String message,
            HttpStatus httpStatus
    ) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }
}
