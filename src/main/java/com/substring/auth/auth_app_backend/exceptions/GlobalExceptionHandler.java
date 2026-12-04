package com.substring.auth.auth_app_backend.exceptions;

import com.substring.auth.auth_app_backend.dtos.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    //Resource not found exception
//    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException exception)
//    {
//       ErrorResponse internalServerError= new ErrorResponse(exception.getMessage(),404,"Internal server error");
//       return ResponseEntity.status(404).body(internalServerError);
//    }
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex, HttpServletRequest request)
    {
        ErrorResponse internalServerError=new ErrorResponse(ex.getMessage(), HttpStatus.NOT_FOUND.value(),"Resource Not found", request.getServletPath());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(internalServerError);
    }

}
