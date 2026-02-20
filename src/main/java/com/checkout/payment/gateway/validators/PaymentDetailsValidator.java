package com.checkout.payment.gateway.validators;

import com.checkout.payment.gateway.enums.PaymentDetailsValidationError;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import java.time.Year;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Currency;
import java.util.Optional;
import java.util.regex.Pattern;

import static com.checkout.payment.gateway.enums.PaymentDetailsValidationError.INVALID_AMOUNT;
import static com.checkout.payment.gateway.enums.PaymentDetailsValidationError.INVALID_CARD_NUMBER;
import static com.checkout.payment.gateway.enums.PaymentDetailsValidationError.INVALID_CVV;
import static com.checkout.payment.gateway.enums.PaymentDetailsValidationError.MISSING_AMOUNT;
import static com.checkout.payment.gateway.enums.PaymentDetailsValidationError.MISSING_CARD_NUMBER;
import static com.checkout.payment.gateway.enums.PaymentDetailsValidationError.MISSING_CVV;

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

    Pattern VALID_CARD_NUMBER_PATTERN = Pattern.compile("^\\d{14,19}$");
    Pattern VALID_AMOUNT_PATTERN = Pattern.compile("^[1-9]\\d*$"); // should 0 be allowed?
    Pattern VALID_CVV_PATTERN = Pattern.compile("^\\d{3,4}$");

    validateExpiryDate(request.getExpiryMonth(), request.getExpiryYear(), validationErrors);

    Optional.ofNullable(request.getCardNumber())
        .ifPresentOrElse(
            card -> {
              if (!VALID_CARD_NUMBER_PATTERN.matcher(card).matches()) validationErrors.add(INVALID_CARD_NUMBER);
              },
            () -> validationErrors.add(MISSING_CARD_NUMBER)
        );

    Optional.ofNullable(request.getAmount())
        .ifPresentOrElse(
            amount -> {
              if (!VALID_AMOUNT_PATTERN.matcher(amount.toString()).matches()) validationErrors.add(INVALID_AMOUNT);
            },
            () -> validationErrors.add(MISSING_AMOUNT)
        );

    Optional.ofNullable(request.getCvv())
        .ifPresentOrElse(
            cvv -> {
              if (!VALID_CVV_PATTERN.matcher(cvv.toString()).matches()) validationErrors.add(INVALID_CVV);
            },
            () -> validationErrors.add(MISSING_CVV)
        );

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
