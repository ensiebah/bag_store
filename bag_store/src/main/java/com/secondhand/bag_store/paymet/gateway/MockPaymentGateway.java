package com.secondhand.bag_store.paymet.gateway;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class MockPaymentGateway
        implements PaymentGateway {

    @Override
    public PaymentGatewayResponse createPayment(
            BigDecimal amount,
            String orderNumber,
            String callbackUrl
    ) {

        String authority =
                "DEV-"
                        + UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .substring(0, 16)
                        .toUpperCase();

        String paymentUrl =
                "http://localhost:3000/payment/mock?authority="
                        + authority;

        return PaymentGatewayResponse.success(
                authority,
                null,
                paymentUrl,
                "Development payment created"
        );
    }

    @Override
    public PaymentGatewayResponse verifyPayment(
            BigDecimal amount,
            String authority
    ) {

        if (authority == null
                || authority.isBlank()) {

            return PaymentGatewayResponse.failure(
                    "Authority is required"
            );
        }

        String transactionId =
                "DEV-TX-"
                        + UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .toUpperCase();

        return PaymentGatewayResponse.success(
                authority,
                transactionId,
                null,
                "Development payment verified"
        );
    }

    @Override
    public PaymentGatewayResponse refundPayment(
            BigDecimal amount,
            String authority
    ) {

        if (authority == null
                || authority.isBlank()) {

            return PaymentGatewayResponse.failure(
                    "Authority is required"
            );
        }

        String transactionId =
                "DEV-REFUND-"
                        + UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .toUpperCase();

        return PaymentGatewayResponse.success(
                authority,
                transactionId,
                null,
                "Development refund completed"
        );
    }
}