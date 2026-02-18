package com.checkout.payment.gateway.validators;

import com.checkout.payment.gateway.enums.PaymentDetailsValidationError;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import java.time.Year;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Currency;

public class PaymentDetailsValidator {

  public static Collection<PaymentDetailsValidationError> validatePaymentDetails(PostPaymentRequest request) {
    Collection<PaymentDetailsValidationError> validationErrors = new ArrayList<>();
    String VALID_CARD_NUMBER_PATTERN = "^\\d{14,19}$";
    String VALID_AMOUNT_PATTERN = "^[1-9]\\d*$"; // should 0 be allowed?
    String VALID_CVV_PATTERN = "^\\d{3,4}$";

    validateExpiryDate(request.getExpiryMonth(), request.getExpiryYear(), validationErrors);

    if (request.getCardNumber() == null) {
      validationErrors.add(PaymentDetailsValidationError.MISSING_CARD_NUMBER);
    }
    if (request.getCardNumber() != null && !request.getCardNumber().matches(VALID_CARD_NUMBER_PATTERN)) {
      validationErrors.add(PaymentDetailsValidationError.INVALID_CARD_NUMBER);
    }
    if (request.getAmount() == null) {
      validationErrors.add(PaymentDetailsValidationError.MISSING_AMOUNT);
    }
    if (request.getAmount() != null && !request.getAmount().toString().matches(VALID_AMOUNT_PATTERN)) {
      validationErrors.add(PaymentDetailsValidationError.INVALID_AMOUNT);
    }
    if (request.getCvv() == null) {
      validationErrors.add(PaymentDetailsValidationError.MISSING_CVV);
    }
    if (request.getCvv() != null && !request.getCvv().toString().matches(VALID_CVV_PATTERN)) {
      validationErrors.add(PaymentDetailsValidationError.INVALID_CVV);
    }

    try {
      Currency.getInstance(request.getCurrency());
    } catch (Exception e) {
      validationErrors.add(PaymentDetailsValidationError.ILLEGAL_CURRENCY_CODE);
    }
    return validationErrors;
  }

  private static void validateExpiryDate(Integer expiryMonth, Year expiryYear, Collection<PaymentDetailsValidationError> validationErrors) {
    boolean skipFutureDataValidation = false;
    if (expiryMonth == null || expiryYear == null) {
      skipFutureDataValidation = true;
      validationErrors.add(PaymentDetailsValidationError.MISSING_EXPIRY_MONTH_OR_YEAR);
      return;
    }
    if (expiryMonth < 1 || expiryMonth > 12) {
      skipFutureDataValidation = true;
      validationErrors.add(PaymentDetailsValidationError.INVALID_EXPIRY_MONTH);
    }
    if (skipFutureDataValidation) {
      return;
    }
    YearMonth inputDate = YearMonth.of(expiryYear.getValue(), expiryMonth);
    YearMonth now = YearMonth.now();
    if (!inputDate.isAfter(now)) {
      validationErrors.add(PaymentDetailsValidationError.INVALID_EXPIRY_DATE);
    }
  }

}
