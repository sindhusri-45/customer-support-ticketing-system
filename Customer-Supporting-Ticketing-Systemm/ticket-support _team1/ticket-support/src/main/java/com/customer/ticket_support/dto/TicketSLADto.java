package com.customer.ticket_support.dto;

import com.customer.ticket_support.enums.TicketPriority;
import com.customer.ticket_support.enums.TicketStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@AllArgsConstructor
@NoArgsConstructor
public class TicketSLADto {
    private Long ticketId;
    private TicketPriority priority;
    private TicketStatus status;
    private String createdAt;
    private String dueAt;
    private String resolvedAt;
    private boolean breached;
}
