package com.checkout.payment.gateway.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum PaymentProcessingError {
  EVENT_PROCESSING_ERROR("Event Processing Error"),
  VALIDATION_ERROR("Validation Error"),
  PAYMENT_NOT_FOUND_ERROR("Payment was not found");

  private final String name;

  PaymentProcessingError(String name) {
    this.name = name;
  }

  @JsonValue
  public String getName() {
    return this.name;
  }
}
