package com.customer.ticket_support.dto;

import com.customer.ticket_support.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppUserDto {
    private Long id;
    private String email;
    private String name;
    private String role;
}
