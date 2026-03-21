package com.flipkartclone.payments.stripe_provider_service.util;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.flipkartclone.payments.stripe_provider_service.exceptions.ErrorCodeEnum;
import com.flipkartclone.payments.stripe_provider_service.exceptions.custom.StripeProviderException;
import org.springframework.http.HttpStatus;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class JsonUtil {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static <T> T convertJsonToObject(String json, Class<T> clazz) {

        if (json == null || json.isBlank()) {
            log.error("JSON payload is empty for class {}", clazz.getSimpleName());
            throw new StripeProviderException(
                    ErrorCodeEnum.INVALID_API_RESPONSE.getErrorCode(),
                    "Empty response received from upstream payment service",
                    HttpStatus.BAD_GATEWAY
            );
        }

        try {
            return mapper.readValue(json, clazz);
        } catch (Exception e) {
            log.error("JSON conversion failed for class {}", clazz.getSimpleName(), e);
            throw new StripeProviderException(
                    ErrorCodeEnum.INVALID_API_RESPONSE.getErrorCode(),
                    "Failed to parse payment service response",
                    HttpStatus.BAD_GATEWAY
            );
        }
    }
}