package com.checkout.payment.gateway.controller;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.exception.EventProcessingException;
import com.checkout.payment.gateway.model.PaymentDetails;
import com.checkout.payment.gateway.model.PaymentResponse;
import com.checkout.payment.gateway.model.PostPaymentBankResponse;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.checkout.payment.gateway.repository.PaymentsRepository;
import com.checkout.payment.gateway.service.PaymentGatewayService;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createBankDeclinedResponse;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createBankSuccessResponse;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createSampleAuthorizedPaymentDetails;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createSamplePaymentRequest;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@SpringBootTest
public class PaymentGatewayServiceTest {

  @Value("${bank.simulator.url}")
  private String BANK_URL;
  @MockBean
  RestTemplate restTemplate;
  @MockBean
  PaymentsRepository paymentsRepository;
  PaymentGatewayService paymentGatewayService;


  @BeforeEach
  void setUp() {
    paymentGatewayService = new PaymentGatewayService(paymentsRepository, restTemplate, BANK_URL);
  }

  private static Stream<PostPaymentRequest> invalidPaymentProvider() {
    return Stream.of(
        PaymentTestDataFactory.createSamplePaymentInvalidMonthRequest(),
        PaymentTestDataFactory.createSamplePaymentNegativeMonthRequest(),
        PaymentTestDataFactory.createSamplePaymentYearInPastRequest(),
        PaymentTestDataFactory.createSamplePaymentYearMissingRequest(),
        PaymentTestDataFactory.createSamplePaymentMonthMissingRequest(),
        PaymentTestDataFactory.createSamplePaymentCardNumberMissingRequest(),
        PaymentTestDataFactory.createSamplePaymentCardNumberInvalidRequest(),
        PaymentTestDataFactory.createSamplePaymentAmountMissingRequest(),
        PaymentTestDataFactory.createSamplePaymentAmountNegativeRequest(),
        PaymentTestDataFactory.createSamplePaymentCvvMissingRequest(),
        PaymentTestDataFactory.createSamplePaymentCvvInvalidRequest(),
        PaymentTestDataFactory.createSamplePaymentCvvNegativeRequest(),
        PaymentTestDataFactory.createSamplePaymentCurrencyMissingRequest(),
        PaymentTestDataFactory.createSamplePaymentCurrencyCodeInvalidRequest()
    );
  }

  @Test
  void whenPaymentWithIdExistThenCorrectPaymentIsReturned() {
    PaymentDetails paymentDetails = createSampleAuthorizedPaymentDetails();

    when(paymentsRepository.get(paymentDetails.getId())).thenReturn(Optional.of(paymentDetails));

    PaymentResponse response = paymentGatewayService.getPaymentById(paymentDetails.getId());
    assertEquals(paymentDetails.getId(), response.id());
  }

  @Test
  void whenPaymentWithIdDoesNotExistThenExceptionThrown() {
    assertThrows(EventProcessingException.class, () -> paymentGatewayService.getPaymentById(UUID.randomUUID()));
  }

  @Test
  void whenRequestIsValidPaymentProcessedSuccessfully() {
    PostPaymentRequest request = createSamplePaymentRequest();

    PostPaymentBankResponse bankResponse = createBankSuccessResponse();
    when(restTemplate.postForEntity(eq(URI.create(BANK_URL)), any(), eq(PostPaymentBankResponse.class)))
        .thenReturn(ResponseEntity.ok(bankResponse));

    PaymentResponse response = paymentGatewayService.processPayment(request);
    assertEquals(PaymentStatus.AUTHORIZED, response.status());
    assertEquals(StringUtils.right(request.getCardNumber(), 4), response.cardNumberLastFour());
  }

  @Test
  void whenRequestIsValidButPaymentDeclinedStatusUpdated() {
    PostPaymentRequest request = createSamplePaymentRequest();

    PostPaymentBankResponse bankResponse = createBankDeclinedResponse();
    when(restTemplate.postForEntity(eq(URI.create(BANK_URL)), any(), eq(PostPaymentBankResponse.class)))
        .thenReturn(ResponseEntity.ok(bankResponse));

    PaymentResponse response = paymentGatewayService.processPayment(request);
    assertEquals(PaymentStatus.DECLINED, response.status());
    assertEquals(StringUtils.right(request.getCardNumber(), 4), response.cardNumberLastFour());
  }

  @ParameterizedTest
  @MethodSource("invalidPaymentProvider")
  void whenRequestIsInvalidPaymentIsNotProcessed(PostPaymentRequest invalidRequest) {
    assertThrows(IllegalArgumentException.class, () -> paymentGatewayService.processPayment(invalidRequest));
  }
}
