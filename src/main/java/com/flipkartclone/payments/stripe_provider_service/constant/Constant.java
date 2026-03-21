package com.flipkartclone.payments.stripe_provider_service.constant;


public class Constant {
    private Constant() {
    }

    // Service Name
    public static final String SERVICE_NAME = "Stripe Provider Service";

    public static final String CREATE_SESSION_MODE = "mode";
    public static final String PAYMENT_SUCCESS_URL = "success_url";
    public static final String PAYMENT_CANCEL_URL = "cancel_url";

    // Payment Mode Constants
    public static final String PAYMENT_MODE_VALUE = "payment";

    // Line Items Form Data Constants
    public static final String LINE_ITEMS_PRICE_DATA_CURRENCY = "line_items[%d][price_data][currency]";
    public static final String LINE_ITEMS_PRICE_DATA_UNIT_AMOUNT = "line_items[%d][price_data][unit_amount]";
    public static final String LINE_ITEMS_PRICE_DATA_PRODUCT_NAME = "line_items[%d][price_data][product_data][name]";
    public static final String LINE_ITEMS_QUANTITY = "line_items[%d][quantity]";

    // Unit Amount Multiplier
    public static final int UNIT_AMOUNT_MULTIPLIER = 100;
}
