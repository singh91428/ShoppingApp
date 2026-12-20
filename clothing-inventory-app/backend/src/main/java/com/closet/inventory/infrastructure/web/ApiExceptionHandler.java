package com.closet.inventory.infrastructure.web;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(IllegalArgumentException.class) @ResponseStatus(HttpStatus.BAD_REQUEST) public Map<String,String> badRequest(IllegalArgumentException ex) { return Map.of("message",ex.getMessage()); }
    @ExceptionHandler(MethodArgumentNotValidException.class) @ResponseStatus(HttpStatus.BAD_REQUEST) public Map<String,String> invalid(MethodArgumentNotValidException ex) { return Map.of("message",ex.getBindingResult().getFieldErrors().isEmpty()?"Invalid request":ex.getBindingResult().getFieldErrors().get(0).getDefaultMessage()); }
    @ExceptionHandler(DataIntegrityViolationException.class) @ResponseStatus(HttpStatus.CONFLICT) public Map<String,String> conflict() { return Map.of("message","A product with this SKU already exists in this shop"); }
}