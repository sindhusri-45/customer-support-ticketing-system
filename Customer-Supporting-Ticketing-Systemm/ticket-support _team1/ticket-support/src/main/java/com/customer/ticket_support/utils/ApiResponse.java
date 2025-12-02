package com.customer.ticket_support.utils;

import lombok.*;


@Getter
@Setter
public class ApiResponse<T> {
    private String message;
    private T data;

    public ApiResponse() {
    }

    public ApiResponse(String message, T data) {
        this.data = data;
        this.message = message;
    }

    public ApiResponse(String message) {
        this.message = message;
    }
}
