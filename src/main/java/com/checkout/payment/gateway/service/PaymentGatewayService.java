package com.checkout.payment.gateway.service;

import com.checkout.payment.gateway.enums.PaymentProcessingError;
import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.enums.PaymentDetailsValidationError;
import com.checkout.payment.gateway.exception.EventProcessingException;
import com.checkout.payment.gateway.model.PaymentDetails;
import com.checkout.payment.gateway.model.PostPaymentBankRequest;
import com.checkout.payment.gateway.model.PostPaymentBankResponse;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.checkout.payment.gateway.model.PaymentResponse;
import com.checkout.payment.gateway.repository.PaymentsRepository;
import java.net.URI;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestTemplate;

@Service
public class PaymentGatewayService {

  private static final Logger LOG = LoggerFactory.getLogger(PaymentGatewayService.class);

  private final String BANK_SIMULATOR_URL;
  private final PaymentsRepository paymentsRepository;
  private final RestTemplate restTemplate;


  public PaymentGatewayService(
      PaymentsRepository paymentsRepository,
      RestTemplate restTemplate,
      @Value("${bank.simulator.url}") String bankUrl
  ) {
    this.paymentsRepository = paymentsRepository;
    this.restTemplate = restTemplate;
    this.BANK_SIMULATOR_URL = bankUrl;
  }

  /**
   * Retrieves the details of a specific payment by its unique identifier.
   *
   * @param id The UUID of the payment to retrieve.
   * @return A {@link PaymentResponse} containing the details of the requested payment.
   * @throws EventProcessingException if no payment with the given ID is found,
   *                                  resulting in an HTTP 404 Not Found error.
   */
  public PaymentResponse getPaymentById(UUID id) {
    LOG.debug("Requesting access to to payment with ID {}", id);
    PaymentDetails paymentDetails = paymentsRepository.get(id)
        .orElseThrow(() -> new EventProcessingException(
            PaymentProcessingError.PAYMENT_NOT_FOUND_ERROR.getName(), HttpStatus.NOT_FOUND.value())
        );
    return PaymentResponse.of(paymentDetails);
  }

  /**
   * Processes a new payment request. It performs internal validation,
   * sends the payment details to a bank simulator for processing,
   * and records details itself and processing status.
   *
   * @param paymentRequest The {@link PostPaymentRequest} containing the payment details.
   * @return A {@link PaymentResponse} indicating the outcome of the payment processing.
   * @throws IllegalArgumentException if the provided payment details fail internal validation.
   * @throws org.springframework.web.client.HttpServerErrorException.ServiceUnavailable if bank
   * simulator is not available.
   */
  public PaymentResponse processPayment(PostPaymentRequest paymentRequest) {
    PaymentDetails paymentDetails = PaymentDetails.of(paymentRequest);

    // reject the payment if the input is not valid, store rejected payment details
    if (!CollectionUtils.isEmpty(paymentDetails.getValidationErrors())) {
      paymentDetails.setStatus(PaymentStatus.REJECTED);
      paymentsRepository.add(paymentDetails);
      LOG.error("Payment {} rejected", paymentDetails.getId());

      throw new IllegalArgumentException(
          String.join("; ", paymentDetails.getValidationErrors().stream().map(
              PaymentDetailsValidationError::getName).toList()));
    }
    // send payment to the bank when input data is valid
    try {
      PostPaymentBankResponse response = restTemplate.postForEntity(
          URI.create(BANK_SIMULATOR_URL),
          PostPaymentBankRequest.of(paymentDetails, paymentRequest.getCvv()),
          PostPaymentBankResponse.class
      ).getBody();

      if (response == null || Boolean.FALSE.equals(response.authorized())) {
        paymentDetails.setStatus(PaymentStatus.DECLINED);
        LOG.info("Payment {} declined", paymentDetails.getId());
      }
      if (response != null && Boolean.TRUE.equals(response.authorized())) {
        paymentDetails.setStatus(PaymentStatus.AUTHORIZED);
        LOG.info("Payment {} successful", paymentDetails.getId());
      }

      paymentsRepository.add(paymentDetails);
      return PaymentResponse.of(paymentDetails);

    } catch (Exception e) {
      LOG.error("An error occurred while processing the payment: " + e.getMessage());
      throw e;
    }
  }
}
