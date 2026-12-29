package edu.sst.volunteershifthub.exception;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidNullException;
import edu.sst.volunteershifthub.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.*;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  private ResponseEntity<ErrorResponse> response(
      int status, String message, HttpServletRequest request, Map<String, String> errors) {
    return ResponseEntity.status(status)
        .body(new ErrorResponse(status, message, request.getRequestURI(), errors));
  }

  @ExceptionHandler(OrganizerProfileNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleOrganizerProfileNotFound(
      OrganizerProfileNotFoundException ex, HttpServletRequest request) {
    return response(404, ex.getMessage(), request, Map.of());
  }

  @ExceptionHandler(VolunteerShiftNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleVolunteerShiftNotFound(
      VolunteerShiftNotFoundException ex, HttpServletRequest request) {
    return response(404, ex.getMessage(), request, Map.of());
  }

  @ExceptionHandler(DuplicateOrganizerProfileEmailException.class)
  public ResponseEntity<ErrorResponse> handleDuplicateOrganizerProfileEmail(
      DuplicateOrganizerProfileEmailException ex, HttpServletRequest request) {
    return response(409, ex.getMessage(), request, Map.of());
  }

  @ExceptionHandler(InvalidRequestException.class)
  public ResponseEntity<ErrorResponse> handleInvalidRequest(
      InvalidRequestException ex, HttpServletRequest request) {
    return response(400, ex.getMessage(), request, Map.of());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleBodyValidation(
      MethodArgumentNotValidException ex, HttpServletRequest request) {
    Map<String, String> errors = new TreeMap<>();
    ex.getBindingResult()
        .getFieldErrors()
        .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
    return response(400, "Validation failed", request, errors);
  }

  @ExceptionHandler({ConstraintViolationException.class, HandlerMethodValidationException.class})
  public ResponseEntity<ErrorResponse> handleParameterValidation(
      Exception ex, HttpServletRequest request) {
    Map<String, String> errors = new TreeMap<>();
    if (ex instanceof ConstraintViolationException violations)
      violations
          .getConstraintViolations()
          .forEach(v -> errors.put(v.getPropertyPath().toString(), v.getMessage()));
    if (ex instanceof HandlerMethodValidationException validation) {
      if (validation.isForReturnValue()) return catchAll(ex, request);
      validation
          .getAllValidationResults()
          .forEach(
              result -> {
                if (result
                    instanceof org.springframework.validation.method.ParameterErrors fieldErrors) {
                  fieldErrors
                      .getFieldErrors()
                      .forEach(
                          error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
                  return;
                }
                String name = result.getMethodParameter().getParameterName();
                result
                    .getResolvableErrors()
                    .forEach(
                        error ->
                            errors.putIfAbsent(
                                name == null ? "parameter" : name, error.getDefaultMessage()));
              });
    }
    return response(400, "Validation failed", request, errors);
  }

  @ExceptionHandler({
    HttpMessageNotReadableException.class,
    MethodArgumentTypeMismatchException.class,
    MissingServletRequestParameterException.class
  })
  public ResponseEntity<ErrorResponse> handleMalformedRequest(
      Exception ex, HttpServletRequest request) {
    Map<String, String> errors = new TreeMap<>();
    if (ex instanceof MethodArgumentTypeMismatchException mismatch)
      errors.put(mismatch.getName(), "Invalid parameter type");
    else if (ex instanceof MissingServletRequestParameterException missing)
      errors.put(missing.getParameterName(), "Parameter is required");
    else {
      Throwable cause = ex;
      while (cause.getCause() != null && !(cause instanceof JsonMappingException))
        cause = cause.getCause();
      if (cause instanceof JsonMappingException mapping) {
        String field =
            mapping.getPath().stream()
                .map(
                    ref ->
                        ref.getFieldName() != null
                            ? ref.getFieldName()
                            : "[" + ref.getIndex() + "]")
                .reduce((a, b) -> a + "." + b)
                .orElse("body");
        if (cause instanceof InvalidNullException invalid && invalid.getPropertyName() != null)
          field = invalid.getPropertyName().getSimpleName();
        errors.put(
            field,
            cause instanceof InvalidNullException
                ? "Explicit null is not allowed"
                : "Invalid field value or type");
      } else errors.put("body", "Malformed or missing JSON body");
    }
    return response(400, "Invalid request", request, errors);
  }

  @ExceptionHandler({
    HttpRequestMethodNotSupportedException.class,
    HttpMediaTypeNotSupportedException.class,
    HttpMediaTypeNotAcceptableException.class,
    NoResourceFoundException.class,
    ErrorResponseException.class
  })
  public ResponseEntity<ErrorResponse> handleFrameworkError(
      Exception ex, HttpServletRequest request) {
    var error = (org.springframework.web.ErrorResponse) ex;
    int status = error.getStatusCode().value();
    return ResponseEntity.status(status)
        .headers(error.getHeaders())
        .body(
            new ErrorResponse(
                status,
                HttpStatus.valueOf(status).getReasonPhrase(),
                request.getRequestURI(),
                Map.of()));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> catchAll(Exception ex, HttpServletRequest request) {
    log.error("Unexpected error for {}", request.getRequestURI(), ex);
    return response(500, "Internal server error", request, Map.of());
  }
}
