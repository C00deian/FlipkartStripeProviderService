package com.flipkartclone.payments.stripe_provider_service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication
public class StripeProviderServiceApplication {

    public static void main(String[] args) {
         SpringApplication.run(StripeProviderServiceApplication.class, args);
		 log.info("Stripe Provider Service is up and running");
    }

}
