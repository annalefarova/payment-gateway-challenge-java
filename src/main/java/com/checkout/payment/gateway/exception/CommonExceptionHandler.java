package com.checkout.payment.gateway.exception;

import com.checkout.payment.gateway.enums.PaymentProcessingError;
import com.checkout.payment.gateway.model.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.HttpServerErrorException.ServiceUnavailable;

@ControllerAdvice
public class CommonExceptionHandler {

  private static final Logger LOG = LoggerFactory.getLogger(CommonExceptionHandler.class);

  @ExceptionHandler(EventProcessingException.class)
  public ResponseEntity<ErrorResponse> handleException(EventProcessingException ex) {
    LOG.error("Exception happened", ex);
    ErrorResponse error = new ErrorResponse(
        ex.getStatusCode(),
        PaymentProcessingError.EVENT_PROCESSING_ERROR.getName(),
        ex.getMessage()
    );
    return ResponseEntity.status(ex.getStatusCode()).body(error);
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
    LOG.error("Exception happened", ex);
    ErrorResponse error = new ErrorResponse(
        HttpStatus.BAD_REQUEST.value(),
        PaymentProcessingError.VALIDATION_ERROR.getName(),
        ex.getMessage()
    );
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
  }

  @ExceptionHandler(ServiceUnavailable.class)
  public ResponseEntity<ErrorResponse> handleIllegalArgument(ServiceUnavailable ex) {
    LOG.error("Exception happened", ex);
    ErrorResponse error = new ErrorResponse(
        HttpStatus.SERVICE_UNAVAILABLE.value(),
        PaymentProcessingError.EVENT_PROCESSING_ERROR.getName(),
        ex.getMessage()
    );
    return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
  }
}
