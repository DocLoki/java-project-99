package hexlet.code.app.controllers;

import hexlet.code.app.exceptions.ResourceConflictException;
import hexlet.code.app.exceptions.ResourceNotFoundException;
import hexlet.code.app.exceptions.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
  public ResponseEntity<String> handleInvalidRequest(
      Exception exception, HttpServletRequest request) {

    boolean isLoginRequest = "/api/login".equals(request.getRequestURI());

    HttpStatus status = isLoginRequest ? HttpStatus.UNAUTHORIZED : HttpStatus.BAD_REQUEST;
    String message = isLoginRequest ? "Invalid email or password" : "Invalid request";

    return ResponseEntity.status(status).contentType(MediaType.TEXT_PLAIN).body(message);
  }

  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<String> handleNotFound(ResourceNotFoundException exception) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .contentType(MediaType.TEXT_PLAIN)
        .body(exception.getMessage());
  }

  @ExceptionHandler({ResourceConflictException.class, DataIntegrityViolationException.class})
  public ResponseEntity<String> handleConflict(Exception exception) {
    String message =
        exception instanceof ResourceConflictException
            ? exception.getMessage()
            : "Resource conflict";

    return ResponseEntity.status(HttpStatus.CONFLICT)
        .contentType(MediaType.TEXT_PLAIN)
        .body(message);
  }

  @ExceptionHandler(UnauthorizedException.class)
  public ResponseEntity<String> handleUnauthorized(UnauthorizedException exception) {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .contentType(MediaType.TEXT_PLAIN)
        .body(exception.getMessage());
  }
}
