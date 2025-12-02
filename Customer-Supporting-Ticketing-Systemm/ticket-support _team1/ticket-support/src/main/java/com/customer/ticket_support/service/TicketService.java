package com.customer.ticket_support.service;

import com.customer.ticket_support.dto.PaginationResponse;
import com.customer.ticket_support.dto.TicketCommentDto;
import com.customer.ticket_support.dto.TicketDto;
import com.customer.ticket_support.entity.AppUser;




public interface TicketService {
    TicketDto createTicket(TicketDto dto, String userMail);
    TicketDto updateTicket(TicketDto dto, String userEmail);
    TicketDto getTicketById(Long id, String userEmail);
    void getAllTickets(PaginationResponse paginationRequest, String userEmail);
    TicketCommentDto addComment(Long ticketId, TicketCommentDto dto, String userEmail);
    TicketDto assignTicketToAgent(TicketDto dto, String userEmail);
    PaginationResponse getAllBreachedTickets(PaginationResponse pagination);
}
