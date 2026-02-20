package com.checkout.payment.gateway.model;


import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.enums.PaymentDetailsValidationError;
import com.checkout.payment.gateway.validators.PaymentDetailsValidator;
import lombok.Getter;
import java.math.BigInteger;
import java.time.Year;
import java.util.Collection;
import java.util.UUID;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

@Getter
@Setter
public class PaymentDetails {
  private UUID id;
  private String cardNumber;
  private Integer expiryMonth;
  private Year expiryYear;
  private String currency;
  private BigInteger amount;
  private PaymentStatus status;
  private Collection<PaymentDetailsValidationError> validationErrors;

  private PaymentDetails(String cardNumber, Integer expiryMonth, Year expiryYear, String currency,
      BigInteger amount, Collection<PaymentDetailsValidationError> validationErrors) {
    this.id = UUID.randomUUID();
    this.cardNumber = cardNumber;
    this.expiryMonth = expiryMonth;
    this.expiryYear = expiryYear;
    this.currency = currency;
    this.amount = amount;
    this.status = PaymentStatus.UNPROCESSED;
    this.validationErrors = validationErrors;
  }

  public static PaymentDetails of(PostPaymentRequest request) throws IllegalArgumentException {
    Collection<PaymentDetailsValidationError> validationErrors = PaymentDetailsValidator.validatePaymentDetails(request);
    return new PaymentDetails(
        request.getCardNumber(),
        request.getExpiryMonth(),
        request.getExpiryYear(),
        request.getCurrency(),
        request.getAmount(),
        validationErrors
    );

  }

  public String getExpiryDate() {
    return String.format("%d/%d", expiryMonth, expiryYear.getValue());
  }

  public String getLastFourDigitsOfCardNumber() {
    return StringUtils.right(cardNumber, 4);
  }

}
