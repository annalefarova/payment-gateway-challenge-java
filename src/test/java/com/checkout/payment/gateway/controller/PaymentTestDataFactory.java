package com.checkout.payment.gateway.controller;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.model.PaymentDetails;
import com.checkout.payment.gateway.model.PostPaymentBankResponse;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import java.math.BigInteger;
import java.time.Year;

public class PaymentTestDataFactory {

  static PostPaymentRequest createSamplePaymentRequest() {
    PostPaymentRequest p = new PostPaymentRequest();
    p.setAmount(BigInteger.valueOf(10));
    p.setCurrency("USD");
    p.setExpiryMonth(12);
    p.setCvv(123);
    p.setExpiryYear(Year.of(2026));
    p.setCardNumber("1234561234567890");
    return p;
  }

  static PostPaymentRequest createSamplePaymentInvalidMonthRequest() {
    PostPaymentRequest paymentRequest = createSamplePaymentRequest();
    paymentRequest.setExpiryMonth(13);
    return paymentRequest;
  }

  static PostPaymentRequest createSamplePaymentNegativeMonthRequest() {
    PostPaymentRequest paymentRequest = createSamplePaymentRequest();
    paymentRequest.setExpiryMonth(-1);
    return paymentRequest;
  }

  static PostPaymentRequest createSamplePaymentYearInPastRequest() {
    PostPaymentRequest paymentRequest = createSamplePaymentRequest();
    paymentRequest.setExpiryYear(Year.of(2000));
    return paymentRequest;
  }

  static PostPaymentRequest createSamplePaymentYearMissingRequest() {
    PostPaymentRequest paymentRequest = createSamplePaymentRequest();
    paymentRequest.setExpiryYear(null);
    return paymentRequest;
  }

  static PostPaymentRequest createSamplePaymentMonthMissingRequest() {
    PostPaymentRequest paymentRequest = createSamplePaymentRequest();
    paymentRequest.setExpiryMonth(null);
    return paymentRequest;
  }

  static PostPaymentRequest createSamplePaymentCardNumberMissingRequest() {
    PostPaymentRequest paymentRequest = createSamplePaymentRequest();
    paymentRequest.setCardNumber(null);
    return paymentRequest;
  }

  static PostPaymentRequest createSamplePaymentCardNumberInvalidRequest() {
    PostPaymentRequest paymentRequest = createSamplePaymentRequest();
    paymentRequest.setCardNumber("000");
    return paymentRequest;
  }

  static PostPaymentRequest createSamplePaymentAmountMissingRequest() {
    PostPaymentRequest paymentRequest = createSamplePaymentRequest();
    paymentRequest.setAmount(null);
    return paymentRequest;
  }

  static PostPaymentRequest createSamplePaymentAmountNegativeRequest() {
    PostPaymentRequest paymentRequest = createSamplePaymentRequest();
    paymentRequest.setAmount(BigInteger.valueOf(-1));
    return paymentRequest;
  }

  static PostPaymentRequest createSamplePaymentCvvMissingRequest() {
    PostPaymentRequest paymentRequest = createSamplePaymentRequest();
    paymentRequest.setCvv(null);
    return paymentRequest;
  }

  static PostPaymentRequest createSamplePaymentCvvInvalidRequest() {
    PostPaymentRequest paymentRequest = createSamplePaymentRequest();
    paymentRequest.setCvv(1);
    return paymentRequest;
  }

  static PostPaymentRequest createSamplePaymentCvvNegativeRequest() {
    PostPaymentRequest paymentRequest = createSamplePaymentRequest();
    paymentRequest.setCvv(-1);
    return paymentRequest;
  }

  static PostPaymentRequest createSamplePaymentCurrencyMissingRequest() {
    PostPaymentRequest paymentRequest = createSamplePaymentRequest();
    paymentRequest.setCurrency(null);
    return paymentRequest;
  }

  static PostPaymentRequest createSamplePaymentCurrencyCodeInvalidRequest() {
    PostPaymentRequest paymentRequest = createSamplePaymentRequest();
    paymentRequest.setCurrency("111");
    return paymentRequest;
  }

  static PaymentDetails createSampleAuthorizedPaymentDetails() {
    PostPaymentRequest paymentRequest = createSamplePaymentRequest();
    PaymentDetails p = new PaymentDetails(paymentRequest);
    p.setStatus(PaymentStatus.AUTHORIZED);
    return p;
  }

  static PaymentDetails createSampleAuthorizedPaymentDetails(PostPaymentRequest request) {
    PaymentDetails p = new PaymentDetails(request);
    p.setStatus(PaymentStatus.AUTHORIZED);
    return p;
  }

  static PaymentDetails createSamplePaymentDetailsInvalidMonth() {
    PaymentDetails p = createSampleAuthorizedPaymentDetails();
    p.setExpiryMonth(13);
    return p;
  }

  static PostPaymentBankResponse createBankSuccessResponse() {
    return new PostPaymentBankResponse(true, "123");
  }

  static PostPaymentBankResponse createBankDeclinedResponse() {
    return new PostPaymentBankResponse(false, "");
  }


}
