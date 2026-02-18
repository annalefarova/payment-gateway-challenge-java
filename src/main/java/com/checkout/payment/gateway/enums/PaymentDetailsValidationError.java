package com.checkout.payment.gateway.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum PaymentDetailsValidationError {
  MISSING_CARD_NUMBER("Card number is required"),
  INVALID_CARD_NUMBER("Card number must be 14-19 digits"),
  MISSING_AMOUNT("Amount is required"),
  INVALID_AMOUNT("Amount must be a positive whole number"),
  MISSING_CVV("CVV code is required"),
  INVALID_CVV("Invalid CVV code"),
  ILLEGAL_CURRENCY_CODE("Illegal ISO currency code"),
  MISSING_EXPIRY_MONTH_OR_YEAR("Expiry month and year must be specified"),
  INVALID_EXPIRY_MONTH("Month must be between 1 and 12"),
  INVALID_EXPIRY_DATE("Expiry month and year must be in the future");

  private final String name;

  PaymentDetailsValidationError(String name) {
    this.name = name;
  }

  @JsonValue
  public String getName() {
    return this.name;
  }
}
