package com.customer.ticket_support.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;



@Data
@AllArgsConstructor
@NoArgsConstructor
public class TicketDto {
    private Long id;
    private AppUserDto requester;
    private Long requesterId;
    private AppUserDto assignee;
    private Long assigneeId;
    private String subject;
    private String status;
    private String priority;
    private String createdAt;
    private String updatedAt;
    private List<TicketCommentDto> comments = new ArrayList<>();
    private TicketSLADto sla;
}
