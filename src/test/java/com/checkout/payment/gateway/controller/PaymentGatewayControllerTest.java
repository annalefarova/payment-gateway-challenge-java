package com.checkout.payment.gateway.controller;


import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createBankDeclinedResponse;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createBankSuccessResponse;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createSampleAuthorizedPaymentDetails;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createSamplePaymentAmountMissingRequest;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createSamplePaymentAmountNegativeRequest;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createSamplePaymentCardNumberInvalidRequest;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createSamplePaymentCardNumberMissingRequest;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createSamplePaymentCurrencyCodeInvalidRequest;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createSamplePaymentCurrencyMissingRequest;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createSamplePaymentCvvInvalidRequest;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createSamplePaymentCvvMissingRequest;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createSamplePaymentCvvNegativeRequest;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createSamplePaymentInvalidMonthRequest;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createSamplePaymentMonthMissingRequest;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createSamplePaymentNegativeMonthRequest;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createSamplePaymentRequest;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createSamplePaymentYearInPastRequest;
import static com.checkout.payment.gateway.controller.PaymentTestDataFactory.createSamplePaymentYearMissingRequest;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.checkout.payment.gateway.enums.PaymentDetailsValidationError;
import com.checkout.payment.gateway.enums.PaymentProcessingError;
import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.model.PaymentDetails;
import com.checkout.payment.gateway.model.PostPaymentBankResponse;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.checkout.payment.gateway.repository.PaymentsRepository;
import java.net.URI;
import java.util.UUID;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.client.RestTemplate;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentGatewayControllerTest {

  @Value("${bank.simulator.url}")
  private String BANK_URL;
  @Autowired
  private MockMvc mvc;
  @Autowired
  PaymentsRepository paymentsRepository;
  @MockBean
  RestTemplate restTemplate;
  @Autowired
  private ObjectMapper objectMapper;


  @Test
  void whenPaymentWithIdExistThenCorrectPaymentIsReturned() throws Exception {
    PaymentDetails payment = createSampleAuthorizedPaymentDetails();
    paymentsRepository.add(payment);

    mvc.perform(MockMvcRequestBuilders.get("/payment/" + payment.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value(payment.getStatus().getName()))
        .andExpect(jsonPath("$.cardNumberLastFour").value(StringUtils.right(payment.getCardNumber(), 4)))
        .andExpect(jsonPath("$.expiryMonth").value(payment.getExpiryMonth()))
        .andExpect(jsonPath("$.expiryYear").value(payment.getExpiryYear().getValue()))
        .andExpect(jsonPath("$.currency").value(payment.getCurrency()))
        .andExpect(jsonPath("$.amount").value(payment.getAmount()));
  }

  @Test
  void whenPaymentWithIdDoesNotExistThen404IsReturned() throws Exception {
    mvc.perform(MockMvcRequestBuilders.get("/payment/" + UUID.randomUUID()))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message").value(PaymentProcessingError.PAYMENT_NOT_FOUND_ERROR.getName()));
  }

  @Test
  void whenPaymentDataIsValidPaymentProcessedSuccessfully() throws Exception {
    PostPaymentRequest request = createSamplePaymentRequest();
    PaymentDetails payment = createSampleAuthorizedPaymentDetails(request);
    paymentsRepository.add(payment);

    String jsonRequest = objectMapper.writeValueAsString(request);

    PostPaymentBankResponse bankResponse = createBankSuccessResponse();
    when(restTemplate.postForEntity(eq(URI.create(BANK_URL)), any(), eq(PostPaymentBankResponse.class)))
        .thenReturn(ResponseEntity.ok(bankResponse));

    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonRequest))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value(PaymentStatus.AUTHORIZED.getName()));
  }

  @Test
  void whenPaymentDataIsValidButPaymentProcessingDeclinedCorrectStatusReturned() throws Exception {
    PostPaymentRequest request = createSamplePaymentRequest();
    PaymentDetails payment = createSampleAuthorizedPaymentDetails(request);
    paymentsRepository.add(payment);

    String jsonRequest = objectMapper.writeValueAsString(request);

    PostPaymentBankResponse bankResponse = createBankDeclinedResponse();
    when(restTemplate.postForEntity(eq(URI.create(BANK_URL)), any(), eq(PostPaymentBankResponse.class)))
        .thenReturn(ResponseEntity.ok(bankResponse));

    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonRequest))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value(PaymentStatus.DECLINED.getName()));
  }

  @Test
  void whenExpiryMonthIsInvalidPaymentProcessingRejected() throws Exception {
    PostPaymentRequest request = createSamplePaymentInvalidMonthRequest();
    PaymentDetails payment = createSampleAuthorizedPaymentDetails(request);
    paymentsRepository.add(payment);

    String jsonRequest = objectMapper.writeValueAsString(request);

    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonRequest))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
        .andExpect(jsonPath("$.message").value(PaymentDetailsValidationError.INVALID_EXPIRY_MONTH.getName()));
  }

  @Test
  void whenExpiryMonthIsNegativePaymentProcessingRejected() throws Exception {
    PostPaymentRequest request = createSamplePaymentNegativeMonthRequest();
    PaymentDetails payment = createSampleAuthorizedPaymentDetails(request);
    paymentsRepository.add(payment);

    String jsonRequest = objectMapper.writeValueAsString(request);

    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonRequest))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
        .andExpect(jsonPath("$.message").value(PaymentDetailsValidationError.INVALID_EXPIRY_MONTH.getName()));
  }

  @Test
  void whenExpiryDateInPastPaymentProcessingRejected() throws Exception {
    PostPaymentRequest request = createSamplePaymentYearInPastRequest();
    PaymentDetails payment = createSampleAuthorizedPaymentDetails(request);
    paymentsRepository.add(payment);

    String jsonRequest = objectMapper.writeValueAsString(request);

    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonRequest))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
        .andExpect(jsonPath("$.message").value(PaymentDetailsValidationError.INVALID_EXPIRY_DATE.getName()));
  }

  @Test
  void whenExpiryYearIsMissingPaymentProcessingRejected() throws Exception {
    PostPaymentRequest request = createSamplePaymentYearMissingRequest();
    PaymentDetails payment = createSampleAuthorizedPaymentDetails(request);
    paymentsRepository.add(payment);

    String jsonRequest = objectMapper.writeValueAsString(request);

    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonRequest))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
        .andExpect(jsonPath("$.message").value(PaymentDetailsValidationError.MISSING_EXPIRY_MONTH_OR_YEAR.getName()));
  }

  @Test
  void whenExpiryMonthIsMissingPaymentProcessingRejected() throws Exception {
    PostPaymentRequest request = createSamplePaymentMonthMissingRequest();
    PaymentDetails payment = createSampleAuthorizedPaymentDetails(request);
    paymentsRepository.add(payment);

    String jsonRequest = objectMapper.writeValueAsString(request);

    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonRequest))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
        .andExpect(jsonPath("$.message").value(PaymentDetailsValidationError.MISSING_EXPIRY_MONTH_OR_YEAR.getName()));
  }

  @Test
  void whenCardNumberIsMissingPaymentProcessingRejected() throws Exception {
    PostPaymentRequest request = createSamplePaymentCardNumberMissingRequest();
    PaymentDetails payment = createSampleAuthorizedPaymentDetails(request);
    paymentsRepository.add(payment);

    String jsonRequest = objectMapper.writeValueAsString(request);

    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonRequest))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
        .andExpect(jsonPath("$.message").value(PaymentDetailsValidationError.MISSING_CARD_NUMBER.getName()));
  }

  @Test
  void whenCardNumberIsInvalidPaymentProcessingRejected() throws Exception {
    PostPaymentRequest request = createSamplePaymentCardNumberInvalidRequest();
    PaymentDetails payment = createSampleAuthorizedPaymentDetails(request);
    paymentsRepository.add(payment);

    String jsonRequest = objectMapper.writeValueAsString(request);

    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonRequest))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
        .andExpect(jsonPath("$.message").value(PaymentDetailsValidationError.INVALID_CARD_NUMBER.getName()));
  }

  @Test
  void whenAmountIsMissingPaymentProcessingRejected() throws Exception {
    PostPaymentRequest request = createSamplePaymentAmountMissingRequest();
    PaymentDetails payment = createSampleAuthorizedPaymentDetails(request);
    paymentsRepository.add(payment);

    String jsonRequest = objectMapper.writeValueAsString(request);

    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonRequest))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
        .andExpect(jsonPath("$.message").value(PaymentDetailsValidationError.MISSING_AMOUNT.getName()));
  }

  @Test
  void whenAmountIsNegativePaymentProcessingRejected() throws Exception {
    PostPaymentRequest request = createSamplePaymentAmountNegativeRequest();
    PaymentDetails payment = createSampleAuthorizedPaymentDetails(request);
    paymentsRepository.add(payment);

    String jsonRequest = objectMapper.writeValueAsString(request);

    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonRequest))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
        .andExpect(jsonPath("$.message").value(PaymentDetailsValidationError.INVALID_AMOUNT.getName()));
  }

  @Test
  void whenCvvMissingPaymentProcessingRejected() throws Exception {
    PostPaymentRequest request = createSamplePaymentCvvMissingRequest();
    PaymentDetails payment = createSampleAuthorizedPaymentDetails(request);
    paymentsRepository.add(payment);

    String jsonRequest = objectMapper.writeValueAsString(request);

    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonRequest))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
        .andExpect(jsonPath("$.message").value(PaymentDetailsValidationError.MISSING_CVV.getName()));
  }

  @Test
  void whenCvvInvalidPaymentProcessingRejected() throws Exception {
    PostPaymentRequest request = createSamplePaymentCvvInvalidRequest();
    PaymentDetails payment = createSampleAuthorizedPaymentDetails(request);
    paymentsRepository.add(payment);

    String jsonRequest = objectMapper.writeValueAsString(request);

    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonRequest))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
        .andExpect(jsonPath("$.message").value(PaymentDetailsValidationError.INVALID_CVV.getName()));
  }

  @Test
  void whenCvvNegativePaymentProcessingRejected() throws Exception {
    PostPaymentRequest request = createSamplePaymentCvvNegativeRequest();
    PaymentDetails payment = createSampleAuthorizedPaymentDetails(request);
    paymentsRepository.add(payment);

    String jsonRequest = objectMapper.writeValueAsString(request);

    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonRequest))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
        .andExpect(jsonPath("$.message").value(PaymentDetailsValidationError.INVALID_CVV.getName()));
  }

  @Test
  void whenCurrencyMissingPaymentProcessingRejected() throws Exception {
    PostPaymentRequest request = createSamplePaymentCurrencyMissingRequest();
    PaymentDetails payment = createSampleAuthorizedPaymentDetails(request);
    paymentsRepository.add(payment);

    String jsonRequest = objectMapper.writeValueAsString(request);

    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonRequest))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
        .andExpect(jsonPath("$.message").value(PaymentDetailsValidationError.ILLEGAL_CURRENCY_CODE.getName()));
  }

  @Test
  void whenCurrencyInvalidPaymentProcessingRejected() throws Exception {
    PostPaymentRequest request = createSamplePaymentCurrencyCodeInvalidRequest();
    PaymentDetails payment = createSampleAuthorizedPaymentDetails(request);
    paymentsRepository.add(payment);

    String jsonRequest = objectMapper.writeValueAsString(request);

    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonRequest))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
        .andExpect(jsonPath("$.message").value(PaymentDetailsValidationError.ILLEGAL_CURRENCY_CODE.getName()));
  }
}
