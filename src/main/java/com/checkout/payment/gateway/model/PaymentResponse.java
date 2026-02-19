package com.checkout.payment.gateway.model;

import com.checkout.payment.gateway.enums.PaymentStatus;
import java.math.BigInteger;
import java.util.UUID;

public record PaymentResponse (
    UUID id,
    PaymentStatus status,
    String cardNumberLastFour,
    int expiryMonth,
    int expiryYear,
    String currency,
    BigInteger amount
) {
  public static PaymentResponse of(PaymentDetails paymentDetails) {
    return new PaymentResponse(
        paymentDetails.getId(),
        paymentDetails.getStatus(),
        paymentDetails.getLastFourDigitsOfCardNumber(),
        paymentDetails.getExpiryMonth(),
        paymentDetails.getExpiryYear().getValue(),
        paymentDetails.getCurrency(),
        paymentDetails.getAmount()
    );
  }
}
