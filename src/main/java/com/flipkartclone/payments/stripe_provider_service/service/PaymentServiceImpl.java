package com.flipkartclone.payments.stripe_provider_service.service;


import com.flipkartclone.payments.stripe_provider_service.exceptions.ErrorCodeEnum;
import com.flipkartclone.payments.stripe_provider_service.exceptions.StripeErrorResponse;
import com.flipkartclone.payments.stripe_provider_service.exceptions.custom.StripeProviderException;
import com.flipkartclone.payments.stripe_provider_service.http.HttpServiceEngine;
import com.flipkartclone.payments.stripe_provider_service.pojo.CreatePaymentRequest;
import com.flipkartclone.payments.stripe_provider_service.service.interfaces.PaymentService;
import com.flipkartclone.payments.stripe_provider_service.stripe.PaymentResponse;
import com.flipkartclone.payments.stripe_provider_service.stripe.StripeCheckoutSessionResponse;
import com.flipkartclone.payments.stripe_provider_service.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final HttpServiceEngine httpServiceEngine;
    private final CreatePaymentHelper createPaymentHelper;

    @Override
    public PaymentResponse createPayment(CreatePaymentRequest createPaymentRequest) {

        var httpHeaders = new HttpHeaders();

        var httpRequest = createPaymentHelper.prepareStripeCreateSessionRequest(httpHeaders, createPaymentRequest);

        var stripeResponse = httpServiceEngine.makeHttpCall(httpRequest);
        log.info("Received response from HttpServiceEngine: {}", stripeResponse);

        var checkoutSession = processStripeResponse(stripeResponse);
        log.info("Processed stripe response and Obtained CheckoutSession: {}", checkoutSession);


        var paymentResponse  =  PaymentResponse.builder()
                .sessionId(checkoutSession.getId())
                .checkoutUrl(checkoutSession.getUrl())
                .build();

        log.info("Mapped to PaymentResponse: {}", paymentResponse);

        return paymentResponse;
    }

    private static StripeCheckoutSessionResponse processStripeResponse(ResponseEntity<String> stripeHttpResponse) {

        if (stripeHttpResponse.getStatusCode().is2xxSuccessful()) {

            log.info("Stripe API call successful. Status code: {}", stripeHttpResponse.getStatusCode());

            if (stripeHttpResponse.getBody() == null || stripeHttpResponse.getBody().isBlank()) {
                throw new StripeProviderException(
                        ErrorCodeEnum.INVALID_API_RESPONSE.getErrorCode(),
                        "Stripe returned empty successful response",
                        HttpStatus.BAD_GATEWAY
                );
            }

            StripeCheckoutSessionResponse checkoutResponse =
                    JsonUtil.convertJsonToObject(
                            stripeHttpResponse.getBody(),
                            StripeCheckoutSessionResponse.class
                    );

            log.info("Stripe session response parsed: {}", checkoutResponse);

            if (checkoutResponse != null && checkoutResponse.getUrl() != null) {

                log.info(
                        "Stripe checkout session created successfully. Session ID: {}, Hosted URL: {}",
                        checkoutResponse.getId(),
                        checkoutResponse.getUrl()
                );

                return checkoutResponse;
            }
        }

//       handle 4XX and 5XX errors from Stripe API
        if (stripeHttpResponse.getStatusCode().is4xxClientError()
                || stripeHttpResponse.getStatusCode().is5xxServerError()) {

            log.error(
                    "Stripe API call failed with status code: {} and response body: {}",
                    stripeHttpResponse.getStatusCode(),
                    stripeHttpResponse.getBody()
            );

            String stripeConcatenatedErrorMessage;
            if (stripeHttpResponse.getBody() == null || stripeHttpResponse.getBody().isBlank()) {
                stripeConcatenatedErrorMessage = "Stripe API error with empty response body";
            } else {
                StripeErrorResponse stripeError =
                        JsonUtil.convertJsonToObject(
                                stripeHttpResponse.getBody(),
                                StripeErrorResponse.class
                        );
                stripeConcatenatedErrorMessage = buildStripeErrorMessage(stripeError);
            }

            log.error("Prepared Stripe error message: {}", stripeConcatenatedErrorMessage);

            throw new StripeProviderException(
                    ErrorCodeEnum.STRIPE_API_ERROR.getErrorCode(),
                    stripeConcatenatedErrorMessage,
                    HttpStatus.valueOf(stripeHttpResponse.getStatusCode().value())
            );

        }

        log.error("Unexpected error from Stripe API. Status code: {}, Response body: {}",
                stripeHttpResponse.getStatusCode(),
                stripeHttpResponse.getBody());

        throw new StripeProviderException(
                ErrorCodeEnum.INVALID_API_RESPONSE.getErrorCode(),
                ErrorCodeEnum.INVALID_API_RESPONSE.getErrorMessage(),
                HttpStatus.BAD_GATEWAY
        );
    }

    private static String buildStripeErrorMessage(StripeErrorResponse stripeErrorResponse) {

        if (stripeErrorResponse == null || stripeErrorResponse.getError() == null) {
            return "Unknown Stripe error";
        }

        StripeErrorResponse.StripeError error = stripeErrorResponse.getError();

        return Stream.of(
                        error.getType(),
                        error.getMessage(),
                        error.getParam(),
                        error.getCode()
                )
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(" | "));
    }
}
