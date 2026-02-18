package com.checkout.payment.gateway.model;


import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.enums.PaymentDetailsValidationError;
import lombok.Getter;
import java.math.BigInteger;
import java.time.Year;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Currency;
import java.util.UUID;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

@Getter
@Setter
@NoArgsConstructor
public class PaymentDetails {
  private UUID id;
  private String cardNumber;
  private Integer expiryMonth;
  private Year expiryYear;
  private String currency;
  private BigInteger amount;
  private Integer cvv;
  private boolean valid;
  PaymentStatus status;
  Collection<PaymentDetailsValidationError> validationErrors;

  public PaymentDetails(PostPaymentRequest request) throws IllegalArgumentException {
    this.id = UUID.randomUUID();
    this.validationErrors = new ArrayList<>();
    validatePaymentDetails(request);
    this.cardNumber = request.getCardNumber();
    this.expiryMonth = request.getExpiryMonth();
    this.expiryYear = request.getExpiryYear();
    this.currency = request.getCurrency();
    this.amount = request.getAmount();
    this.cvv = request.getCvv();
  }

  public String getExpiryDate() {
    return String.format("%d/%d", expiryMonth, expiryYear.getValue());
  }

  public String getLastFourDigitsOfCardNumber() {

    return StringUtils.right(cardNumber, 4);
  }

  private void validatePaymentDetails(PostPaymentRequest request) {
    String VALID_CARD_NUMBER_PATTERN = "^\\d{14,19}$";
    String VALID_AMOUNT_PATTERN = "^[1-9]\\d*$"; // should 0 be allowed?
    String VALID_CVV_PATTERN = "^\\d{3,4}$";
    valid = true;

    validateExpiryDate(request.getExpiryMonth(), request.getExpiryYear());

    if (request.getCardNumber() == null) {
      valid = false;
      validationErrors.add(PaymentDetailsValidationError.MISSING_CARD_NUMBER);
    }
    if (request.getCardNumber() != null && !request.getCardNumber().matches(VALID_CARD_NUMBER_PATTERN)) {
      valid = false;
      validationErrors.add(PaymentDetailsValidationError.INVALID_CARD_NUMBER);
    }
    if (request.getAmount() == null) {
      valid = false;
      validationErrors.add(PaymentDetailsValidationError.MISSING_AMOUNT);
    }
    if (request.getAmount() != null && !request.getAmount().toString().matches(VALID_AMOUNT_PATTERN)) {
      valid = false;
      validationErrors.add(PaymentDetailsValidationError.INVALID_AMOUNT);
    }
    if (request.getCvv() == null) {
      valid = false;
      validationErrors.add(PaymentDetailsValidationError.MISSING_CVV);
    }
    if (request.getCvv() != null && !request.getCvv().toString().matches(VALID_CVV_PATTERN)) {
      valid = false;
      validationErrors.add(PaymentDetailsValidationError.INVALID_CVV);
    }

    try {
      Currency.getInstance(request.getCurrency());
    } catch (Exception e) {
      valid = false;
      validationErrors.add(PaymentDetailsValidationError.ILLEGAL_CURRENCY_CODE);
    }
  }

  private void validateExpiryDate(Integer expiryMonth, Year expiryYear) {
    boolean skipFutureDataValidation = false;
    if (expiryMonth == null || expiryYear == null) {
      valid = false;
      skipFutureDataValidation = true;
      validationErrors.add(PaymentDetailsValidationError.MISSING_EXPIRY_MONTH_OR_YEAR);
      return;
    }
    if (expiryMonth < 1 || expiryMonth > 12) {
      valid = false;
      skipFutureDataValidation = true;
      validationErrors.add(PaymentDetailsValidationError.INVALID_EXPIRY_MONTH);
    }
    if (skipFutureDataValidation) {
      return;
    }
    YearMonth inputDate = YearMonth.of(expiryYear.getValue(), expiryMonth);
    YearMonth now = YearMonth.now();
    if (!inputDate.isAfter(now)) {
      valid = false;
      validationErrors.add(PaymentDetailsValidationError.INVALID_EXPIRY_DATE);
    }
  }

}
