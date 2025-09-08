package com.ecom.cartmanagementservice.util;


import com.ecom.cartmanagementservice.exception.CartAlreadyExistsException;
import com.ecom.cartmanagementservice.exception.CartNotFoundException;
import com.ecom.cartmanagementservice.exception.OrderItemNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ControllerException {

    private static final Log logger = LogFactory.getLog(ControllerException.class);

    @ExceptionHandler(Exception.class)
    public ResponseEntity< Error> genericException(Exception e){
         Error error = new  Error();
        List<String> messages = new ArrayList<>();
        messages.add(e.getMessage());
        error.setMessage(messages);
        error.setTimeStamp(LocalDateTime.now());
        error.setStatusCode(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()));
        return new ResponseEntity<>(error,HttpStatus.INTERNAL_SERVER_ERROR);
    }
    @ExceptionHandler(CartAlreadyExistsException.class)
    public ResponseEntity<Error> customException(CartAlreadyExistsException e){
        Error error = new  Error();
        List<String> messages = new ArrayList<>();
        messages.add(e.getMessage());
        error.setMessage(messages);
        error.setTimeStamp(LocalDateTime.now());
        error.setStatusCode(String.valueOf(HttpStatus.BAD_REQUEST.value()));
        return new ResponseEntity<>(error,HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(CartNotFoundException.class)
    public ResponseEntity<Error> customException(CartNotFoundException e){
        Error error = new  Error();
        List<String> messages = new ArrayList<>();
        messages.add(e.getMessage());
        error.setMessage(messages);
        error.setTimeStamp(LocalDateTime.now());
        error.setStatusCode(String.valueOf(HttpStatus.NOT_FOUND.value()));
        return new ResponseEntity<>(error,HttpStatus.NOT_FOUND);
    }
    @ExceptionHandler(OrderItemNotFoundException.class)
    public ResponseEntity<Error> customException(OrderItemNotFoundException e){
        Error error = new  Error();
        List<String> messages = new ArrayList<>();
        messages.add(e.getMessage());
        error.setMessage(messages);
        error.setTimeStamp(LocalDateTime.now());
        error.setStatusCode(String.valueOf(HttpStatus.NOT_FOUND.value()));
        return new ResponseEntity<>(error,HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Error> validationException(MethodArgumentNotValidException ex) {
        Error error = new  Error();
        List<String> errMessages = new ArrayList<>();
        errMessages.addAll(ex.getBindingResult().getAllErrors().stream()
                .map(e -> "RequestBody : " + e.getDefaultMessage())
                .collect(Collectors.toList()));

        error.setMessage(errMessages);
        error.setStatusCode(String.valueOf(HttpStatus.BAD_REQUEST.value()));
        error.setTimeStamp(LocalDateTime.now());
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Error> validationException(ConstraintViolationException ex) {
        Error error = new Error();

        List<String> errMessages = new ArrayList<>();
        errMessages.addAll(ex.getConstraintViolations().stream()
                .map(e -> "PathVariable : " + e.getMessage())
                .collect(Collectors.toList()));

        error.setMessage(errMessages);
        error.setStatusCode(String.valueOf(HttpStatus.BAD_REQUEST.value()));
        error.setTimeStamp(LocalDateTime.now());
        
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }
}
