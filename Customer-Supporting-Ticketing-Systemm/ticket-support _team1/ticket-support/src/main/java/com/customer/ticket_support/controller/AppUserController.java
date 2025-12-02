package com.customer.ticket_support.controller;

import com.customer.ticket_support.dto.AppUserDto;
import com.customer.ticket_support.dto.PaginationResponse;
import com.customer.ticket_support.service.AppUserService;
import com.customer.ticket_support.utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/api/usr")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AppUserController {

    private final AppUserService appUserService;

    @PostMapping("/sv")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AppUserDto>> addUser(@RequestBody AppUserDto userDto){
        AppUserDto addedUser = appUserService.addUser(userDto);
        ApiResponse<AppUserDto> response = new ApiResponse<>("User added successfully!", addedUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/updt")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AppUserDto>> updateUser(@RequestBody AppUserDto userDto){
        AppUserDto addedUser = appUserService.updateUser(userDto);
        ApiResponse<AppUserDto> response = new ApiResponse<>("User Updated successfully!", addedUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/gtusrs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PaginationResponse>> getAllUsers(@RequestBody PaginationResponse paginationRequest){
        appUserService.getAllUsers(paginationRequest);
        ApiResponse<PaginationResponse> response = new ApiResponse<>("Users Data", paginationRequest);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/gt/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AppUserDto>> getUserById(@PathVariable(value = "id") Long id){
        AppUserDto appUser = appUserService.getUserById(id);
        ApiResponse<AppUserDto> response = new ApiResponse<>("User Data!", appUser);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/dlusr/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable(value = "id") Long id){
        String response = appUserService.deleteUser(id);
        ApiResponse<String> apiResponse = new ApiResponse<>("User Deleted Successfully");
        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }

}
