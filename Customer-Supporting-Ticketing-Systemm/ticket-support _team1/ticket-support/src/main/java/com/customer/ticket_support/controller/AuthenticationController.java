package com.customer.ticket_support.controller;

import com.customer.ticket_support.dto.AppUserDto;
import com.customer.ticket_support.dto.LoginRequest;
import com.customer.ticket_support.dto.PasswordChangeRequest;
import com.customer.ticket_support.dto.SignUpRequest;
import com.customer.ticket_support.service.AuthenticationService;
import com.customer.ticket_support.utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/api/ath")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping("/sgnp")
    public ResponseEntity<ApiResponse<AppUserDto>> signUp(@RequestBody SignUpRequest request){
        AppUserDto userDto = authenticationService.signUp(request);
        ApiResponse<AppUserDto> response = new ApiResponse<>("Signup successful", userDto);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/lgn")
    public ResponseEntity<ApiResponse<String>> login(@RequestBody LoginRequest request) {
        String token = authenticationService.login(request);
        ApiResponse<String> response = new ApiResponse<>("Login successful", token);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/chngpswrd")
    public ResponseEntity<ApiResponse<String>> changePassword(@RequestBody PasswordChangeRequest request) {
        authenticationService.changePassword(request);
        ApiResponse<String> response = new ApiResponse<>("Password changed successfully", null);
        return ResponseEntity.ok(response);
    }

}
