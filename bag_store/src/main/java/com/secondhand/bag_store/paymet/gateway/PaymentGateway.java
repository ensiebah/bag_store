package com.secondhand.bag_store.paymet.gateway;

import java.math.BigDecimal;

public interface PaymentGateway {

    PaymentGatewayResponse createPayment(
            BigDecimal amount,
            String orderNumber,
            String callbackUrl
    );

    PaymentGatewayResponse verifyPayment(
            BigDecimal amount,
            String authority
    );

    PaymentGatewayResponse refundPayment(
            BigDecimal amount,
            String authority
    );
}