package com.flipkartclone.payments.stripe_provider_service.http;

import com.flipkartclone.payments.stripe_provider_service.stripe.StripeCheckoutSessionResponse;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;

@Slf4j
@RequiredArgsConstructor
@Component
public class HttpServiceEngine {

    private final RestClient restClient;

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    public ResponseEntity<String> makeHttpCall(HttpRequest httpRequest) {

        try {
            var httpResponse = restClient.method(httpRequest.getHttpMethod())
                    .uri(httpRequest.getUrl())
                    .headers(headers -> {
                        headers.addAll(httpRequest.getHttpHeaders());
                        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
                        headers.setBasicAuth(stripeApiKey, "");
                    })
                    .body(httpRequest.getRequestBody())
                    .retrieve()
                    .toEntity(String.class);

            log.info("HTTP call completed. statusCode={} responseBody={}",
                    httpResponse.getStatusCode(),
                    httpResponse.getBody());
            return httpResponse;

        } catch (HttpClientErrorException | HttpServerErrorException ex) {

            log.error("Stripe API returned error status={} body={}",
                    ex.getStatusCode(),
                    ex.getResponseBodyAsString(), ex);

            return ResponseEntity.status(ex.getStatusCode())
                    .body(ex.getResponseBodyAsString());
        } catch (Exception ex) {
            log.error("Unexpected error occurred while calling Stripe API", ex);

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    @PostConstruct
    public void init() {
        log.info("HttpServiceEngine initialized successfully {}", restClient);
    }
}