package com.customer.ticket_support.service;

import com.customer.ticket_support.dto.AppUserDto;
import com.customer.ticket_support.dto.LoginRequest;
import com.customer.ticket_support.dto.PasswordChangeRequest;
import com.customer.ticket_support.dto.SignUpRequest;



public interface AuthenticationService {
    AppUserDto signUp(SignUpRequest request);
    String login(LoginRequest request);
    void changePassword(PasswordChangeRequest request);
}
