package com.customer.ticket_support.exception_config;

import com.customer.ticket_support.utils.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;



@ControllerAdvice
public class GlobalExceptionHelper {

    @ExceptionHandler(DatabaseOperationException.class)
    public ResponseEntity<ApiResponse<Object>> handleDatabaseError(DatabaseOperationException ex) {
        ApiResponse<Object> response = new ApiResponse<>();
        response.setMessage(ex.getMessage());
        response.setData(null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    @ExceptionHandler(ObjectNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleObjectNotFound(ObjectNotFoundException ex) {
        ApiResponse<Object> response = new ApiResponse<>();
        response.setMessage(ex.getMessage());
        response.setData(null);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArg(IllegalArgumentException ex) {
        ApiResponse<Object> response = new ApiResponse<>();
        response.setMessage(ex.getMessage());
        response.setData(null);
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGeneralError(Exception ex) {
        ApiResponse<Object> response = new ApiResponse<>();
        response.setMessage("Unexpected error occurred, please try again later.");
        response.setData(null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ApiResponse<Object>> handleInvalidRequest(InvalidRequestException ex) {
        ApiResponse<Object> response = new ApiResponse<>();
        response.setMessage(ex.getMessage());
        response.setData(null);
        return ResponseEntity.badRequest().body(response);
    }

}
