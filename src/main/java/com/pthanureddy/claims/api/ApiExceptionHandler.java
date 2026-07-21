package com.pthanureddy.claims.api;

import com.pthanureddy.claims.application.ClaimNotFoundException;
import com.pthanureddy.claims.application.DuplicateClaimException;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
  @ExceptionHandler(ClaimNotFoundException.class)
  ProblemDetail notFound(ClaimNotFoundException exception) {
    return problem(HttpStatus.NOT_FOUND, "Claim not found", exception.getMessage());
  }

  @ExceptionHandler(DuplicateClaimException.class)
  ProblemDetail conflict(DuplicateClaimException exception) {
    return problem(HttpStatus.CONFLICT, "Duplicate claim", exception.getMessage());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ProblemDetail invalid(MethodArgumentNotValidException exception) {
    String detail =
        exception.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .sorted()
            .reduce((left, right) -> left + "; " + right)
            .orElse("Request validation failed");
    return problem(HttpStatus.BAD_REQUEST, "Invalid claim request", detail);
  }

  private ProblemDetail problem(HttpStatus status, String title, String detail) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
    problem.setTitle(title);
    problem.setType(URI.create("urn:industrial-claims:error:" + status.value()));
    return problem;
  }
}
