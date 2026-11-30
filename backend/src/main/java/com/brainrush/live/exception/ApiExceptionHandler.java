package com.brainrush.live.exception;

import org.slf4j.Logger;import org.slf4j.LoggerFactory;
import org.springframework.http.*;import org.springframework.web.bind.annotation.*;
import java.time.Instant;import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    private static final Logger log=LoggerFactory.getLogger(ApiExceptionHandler.class);
    @ExceptionHandler(Exception.class) ResponseEntity<Map<String,Object>> handle(Exception ex){log.error("Unhandled API error",ex);return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("timestamp",Instant.now().toString(),"error","INTERNAL_ERROR"));}
}
