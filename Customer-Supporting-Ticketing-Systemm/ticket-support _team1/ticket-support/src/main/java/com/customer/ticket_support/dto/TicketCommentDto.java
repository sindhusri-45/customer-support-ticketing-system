package com.customer.ticket_support.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class TicketCommentDto {
    private Long id;
    private TicketDto ticket;
    private AppUserDto user;
    private Long userId;
    private String body;
    private String createdAt;
}
