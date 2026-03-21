package com.flipkartclone.payments.stripe_provider_service.exceptions;

import com.flipkartclone.payments.stripe_provider_service.constant.Constant;
import com.flipkartclone.payments.stripe_provider_service.exceptions.custom.StripeProviderException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private ErrorResponseDto buildError(
            String message,
            String errorCode,
            HttpServletRequest request) {

        return ErrorResponseDto.builder()
                .message(message)
                .errorCode(errorCode)
                .service(Constant.SERVICE_NAME)
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * DTO validation errors (@Valid)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        String errorMessage = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> err.getField() + " : " + err.getDefaultMessage())
                .collect(Collectors.joining("\n"));


        ErrorResponseDto errorResponse = buildError(
                errorMessage,
                ErrorCodeEnum.INVALID_REQUEST.getErrorCode(),
                request
        );

        log.error("Error Occurred while validating the input fields : errorMessage : {}  errorCode : {}", errorMessage, ErrorCodeEnum.INVALID_REQUEST.getErrorCode());


        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }


    /**
     * Stripe provider errors (custom exception)
     */
    @ExceptionHandler(StripeProviderException.class)
    public ResponseEntity<ErrorResponseDto> handleStripeProviderException(
            StripeProviderException ex,
            HttpServletRequest request
    ) {

        log.error("StripeProviderException occurred: {}", ex.getMessage());

        ErrorResponseDto errorResponse = buildError(
                ex.getMessage(),
                ex.getErrorCode(),
                request
        );

        return ResponseEntity
                .status(ex.getHttpStatus())
                .body(errorResponse);
    }

    /**
     * Fallback for unexpected runtime errors
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGenericException(
            Exception ex,
            HttpServletRequest request
    ) {
        log.error("Unhandled exception occurred", ex);

        ErrorResponseDto errorResponse = buildError(
                ErrorCodeEnum.GENERIC_ERROR.getErrorMessage(),
                ErrorCodeEnum.GENERIC_ERROR.getErrorCode(),
                request
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorResponse);
    }
}