package com.project.reflash.backend.exception_handling;

import com.project.reflash.backend.exception.UserDoesNotExistException;
import com.project.reflash.backend.response.ApiResponse;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponse> status(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).body(new ApiResponse(ex.getReason()));
    }
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse> denied(AccessDeniedException ex) {
        return ResponseEntity.status(403).body(new ApiResponse("Access denied"));
    }
    @ExceptionHandler(UserDoesNotExistException.class)
    public ResponseEntity<ApiResponse> missing(UserDoesNotExistException ex) {
        return ResponseEntity.status(404).body(new ApiResponse("User not found"));
    }
    @ExceptionHandler({MethodArgumentNotValidException.class, IllegalArgumentException.class,
            org.springframework.http.converter.HttpMessageNotReadableException.class})
    public ResponseEntity<ApiResponse> badRequest(Exception ex) {
        return ResponseEntity.badRequest().body(new ApiResponse("Invalid request. Check the submitted fields."));
    }
    @ExceptionHandler({org.springframework.web.servlet.resource.NoResourceFoundException.class,
            org.springframework.web.servlet.NoHandlerFoundException.class})
    public ResponseEntity<ApiResponse> notFound(Exception ex) {
        return ResponseEntity.status(404).body(new ApiResponse("Resource not found"));
    }
    @ExceptionHandler(org.springframework.web.HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse> method(Exception ex) {
        return ResponseEntity.status(405).body(new ApiResponse("Method not allowed"));
    }
    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse> tooLarge(Exception ex) {
        return ResponseEntity.status(413).body(new ApiResponse("Choose an image smaller than 2 MB."));
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> unexpected(Exception ex) {
        // Do not log upstream bodies, credentials, prompts or student content.
        org.slf4j.LoggerFactory.getLogger(getClass()).error("Request failed: {}", ex.getClass().getSimpleName());
        return ResponseEntity.status(500).body(new ApiResponse("Request could not be completed. Please try again."));
    }
}
