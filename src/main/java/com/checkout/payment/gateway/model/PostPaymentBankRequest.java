package com.checkout.payment.gateway.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigInteger;

public record PostPaymentBankRequest(
  @JsonProperty("card_number")
  String cardNumber,
  @JsonProperty("expiry_date")
  String expiryDate,
  String currency,
  BigInteger amount,
  Integer cvv
){
  public static PostPaymentBankRequest of(PaymentDetails paymentDetails) {
    return new PostPaymentBankRequest(paymentDetails.getCardNumber(), paymentDetails.getExpiryDate(), paymentDetails.getCurrency(), paymentDetails.getAmount(), paymentDetails.getCvv());
  }
}
