package com.checkout.payment.gateway.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import java.io.Serializable;
import java.math.BigInteger;
import java.time.Year;

@Setter
@Getter
public class PostPaymentRequest implements Serializable {

  @JsonProperty("card_number")
  private String cardNumber;
  @JsonProperty("expiry_month")
  private Integer expiryMonth;
  @JsonProperty("expiry_year")
  private Year expiryYear;
  private String currency;
  private BigInteger amount;
  private Integer cvv;
}
