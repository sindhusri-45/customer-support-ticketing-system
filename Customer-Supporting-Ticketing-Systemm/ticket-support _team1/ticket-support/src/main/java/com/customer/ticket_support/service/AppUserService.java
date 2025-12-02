package com.customer.ticket_support.service;

import com.customer.ticket_support.dto.AppUserDto;
import com.customer.ticket_support.dto.PaginationResponse;



public interface AppUserService {
    AppUserDto addUser(AppUserDto userDto);
    AppUserDto updateUser(AppUserDto userDto);
    void getAllUsers(PaginationResponse paginationRequest);
    AppUserDto getUserById(Long id);
    String deleteUser(Long id);
}
