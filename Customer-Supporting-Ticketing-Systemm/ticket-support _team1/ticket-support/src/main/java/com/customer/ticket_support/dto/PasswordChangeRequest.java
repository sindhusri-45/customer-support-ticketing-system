package com.customer.ticket_support.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class PasswordChangeRequest {
    private String email;
    private String oldPassword;
    private String newPassword;
}
