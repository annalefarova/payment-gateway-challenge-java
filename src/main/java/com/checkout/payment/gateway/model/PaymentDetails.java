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
  private Integer cvv;
  private PaymentStatus status;
  Collection<PaymentDetailsValidationError> validationErrors;

  public PaymentDetails(PostPaymentRequest request) throws IllegalArgumentException {
    this.id = UUID.randomUUID();
    this.validationErrors = PaymentDetailsValidator.validatePaymentDetails(request);
    this.cardNumber = request.getCardNumber();
    this.expiryMonth = request.getExpiryMonth();
    this.expiryYear = request.getExpiryYear();
    this.currency = request.getCurrency();
    this.amount = request.getAmount();
    this.cvv = request.getCvv();
    this.status = PaymentStatus.UNPROCESSED;
  }

  public String getExpiryDate() {
    return String.format("%d/%d", expiryMonth, expiryYear.getValue());
  }

  public String getLastFourDigitsOfCardNumber() {
    return StringUtils.right(cardNumber, 4);
  }

}
