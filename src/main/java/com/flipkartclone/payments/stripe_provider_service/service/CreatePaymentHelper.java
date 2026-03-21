package com.flipkartclone.payments.stripe_provider_service.service;

import com.flipkartclone.payments.stripe_provider_service.constant.Constant;
import com.flipkartclone.payments.stripe_provider_service.http.HttpRequest;


import com.flipkartclone.payments.stripe_provider_service.pojo.CreatePaymentRequest;
import com.flipkartclone.payments.stripe_provider_service.pojo.LineItem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.List;


@Service
@Slf4j
public class CreatePaymentHelper {


    @Value("${stripe.create.session-url}")
    private String stripeCheckoutSessionUrl;


    public HttpRequest prepareStripeCreateSessionRequest(HttpHeaders httpHeaders, CreatePaymentRequest createPaymentReq) {

        MultiValueMap<String, String> formData = getStringStringMultiValueMap(createPaymentReq);
        HttpRequest httpRequest = new HttpRequest();
        httpRequest.setHttpMethod(HttpMethod.POST);
        httpRequest.setUrl(stripeCheckoutSessionUrl);
        httpRequest.setHttpHeaders(httpHeaders);
        httpRequest.setRequestBody(formData);

        log.info("Stripe session request prepared with {} line items",
                createPaymentReq.getLineItems().size());
        
        return httpRequest;
    }


    private MultiValueMap<String, String> getStringStringMultiValueMap(CreatePaymentRequest createPaymentReq) {

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();

        formData.add(Constant.CREATE_SESSION_MODE, Constant.PAYMENT_MODE_VALUE);
        formData.add(Constant.PAYMENT_SUCCESS_URL, createPaymentReq.getSuccessUrl());
        formData.add(Constant.PAYMENT_CANCEL_URL, createPaymentReq.getCancelUrl());

        List<LineItem> items = createPaymentReq.getLineItems();

        for (int i = 0; i < items.size(); i++) {

            LineItem item = items.get(i);

            formData.add(String.format(Constant.LINE_ITEMS_PRICE_DATA_CURRENCY, i), item.getCurrency());
            formData.add(String.format(Constant.LINE_ITEMS_PRICE_DATA_UNIT_AMOUNT, i), String.valueOf(item.getUnitAmount() * Constant.UNIT_AMOUNT_MULTIPLIER));
            formData.add(String.format(Constant.LINE_ITEMS_PRICE_DATA_PRODUCT_NAME, i), item.getProductName());
            formData.add(String.format(Constant.LINE_ITEMS_QUANTITY, i), String.valueOf(item.getQuantity()));
        }

        log.info("Constructed form data for Stripe Create Session: {}", formData);
        return formData;
    }

}
