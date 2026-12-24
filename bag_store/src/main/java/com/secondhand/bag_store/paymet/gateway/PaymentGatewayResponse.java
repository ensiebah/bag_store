package com.secondhand.bag_store.paymet.gateway;

public class PaymentGatewayResponse {

    private boolean successful;
    private String authority;
    private String transactionId;
    private String paymentUrl;
    private String message;

    public PaymentGatewayResponse() {
    }

    public static PaymentGatewayResponse success(
            String authority,
            String transactionId,
            String paymentUrl,
            String message
    ) {

        PaymentGatewayResponse response =
                new PaymentGatewayResponse();

        response.successful = true;
        response.authority = authority;
        response.transactionId = transactionId;
        response.paymentUrl = paymentUrl;
        response.message = message;

        return response;
    }

    public static PaymentGatewayResponse failure(
            String message
    ) {

        PaymentGatewayResponse response =
                new PaymentGatewayResponse();

        response.successful = false;
        response.message = message;

        return response;
    }

    public boolean isSuccessful() {
        return successful;
    }

    public String getAuthority() {
        return authority;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getPaymentUrl() {
        return paymentUrl;
    }

    public String getMessage() {
        return message;
    }
}