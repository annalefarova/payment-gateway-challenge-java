package com.checkout.payment.gateway.validators;

import com.checkout.payment.gateway.enums.PaymentDetailsValidationError;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import java.time.Year;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Currency;

public class PaymentDetailsValidator {

  /**
   * Validates the provided {@link PostPaymentRequest} for various payment details.
   * Checks for null values, for card number format being between 14-19 numeric characters long,
   * for currency code being a valid ISO currency code 3 characters long,
   * for amount being positive number, for cvv format being between 3-4 numeric characters long.
   *
   * @param request The {@link PostPaymentRequest} containing the payment details to validate.
   * @return A {@link Collection} of {@link PaymentDetailsValidationError}s found during validation.
   *         If the collection is empty, the request is considered valid.
   */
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

  /**
   * Validates the expiry month and year of a payment.
   * Checks for null values, month range validity (1-12), and if the date is in the future.
   *
   * @param expiryMonth The expiry month as an Integer.
   * @param expiryYear The expiry year as a {@link Year} object.
   * @param validationErrors A {@link Collection} to which any validation errors will be added.
   */
  private static void validateExpiryDate(Integer expiryMonth, Year expiryYear, Collection<PaymentDetailsValidationError> validationErrors) {
    if (expiryMonth == null || expiryYear == null) {
      validationErrors.add(PaymentDetailsValidationError.MISSING_EXPIRY_MONTH_OR_YEAR);
      return;
    }
    if (expiryMonth < 1 || expiryMonth > 12) {
      validationErrors.add(PaymentDetailsValidationError.INVALID_EXPIRY_MONTH);
      return;
    }
    YearMonth inputDate = YearMonth.of(expiryYear.getValue(), expiryMonth);
    YearMonth now = YearMonth.now();
    if (!inputDate.isAfter(now)) {
      validationErrors.add(PaymentDetailsValidationError.INVALID_EXPIRY_DATE);
    }
  }

}
