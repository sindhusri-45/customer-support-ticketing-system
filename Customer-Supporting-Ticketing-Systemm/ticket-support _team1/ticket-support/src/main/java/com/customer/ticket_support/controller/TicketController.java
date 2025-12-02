package com.customer.ticket_support.controller;

import com.customer.ticket_support.dto.PaginationResponse;
import com.customer.ticket_support.dto.TicketCommentDto;
import com.customer.ticket_support.dto.TicketDto;
import com.customer.ticket_support.service.TicketService;
import com.customer.ticket_support.utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;




@RestController
@RequestMapping("/api/tckts")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TicketController {

    private final TicketService ticketService;

    @PostMapping("/rstckt")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<TicketDto>> createTicket(
            @RequestBody TicketDto dto,
            @AuthenticationPrincipal String userMail) {
        TicketDto created = ticketService.createTicket(dto, userMail);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Ticket raised successfully!", created));
    }


    @PostMapping("/updt")
    @PreAuthorize("hasAnyRole('ADMIN','SUPPORT_AGENT','USER')")
    public ResponseEntity<ApiResponse<TicketDto>> updateTicket(@RequestBody TicketDto dto, @AuthenticationPrincipal String userEmail) {
        TicketDto updated = ticketService.updateTicket(dto, userEmail);
        return ResponseEntity.ok(new ApiResponse<>("Ticket updated successfully!", updated));
    }

    @GetMapping("/gtckt/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPPORT_AGENT','USER')")
    public ResponseEntity<ApiResponse<TicketDto>> getTicketById(@PathVariable Long id, @AuthenticationPrincipal String userEmail) {
        TicketDto dto = ticketService.getTicketById(id, userEmail);
        return ResponseEntity.ok(new ApiResponse<>("Ticket Data", dto));
    }

    @PostMapping("/asgntckt")
    @PreAuthorize("hasAnyRole('ADMIN','SUPPORT_AGENT','USER')")
    public ResponseEntity<ApiResponse<TicketDto>> assignTicketToAgent(@RequestBody TicketDto dto, @AuthenticationPrincipal String userEmail) {
        TicketDto updated = ticketService.assignTicketToAgent(dto, userEmail);
        return ResponseEntity.ok(new ApiResponse<>("Ticket Assigned to Agent Successfully!", updated));
    }

    @PostMapping("/get-tickets")
    @PreAuthorize("hasAnyRole('ADMIN','SUPPORT_AGENT','USER')")
    public ResponseEntity<ApiResponse<PaginationResponse>> getAllTickets(
            @RequestBody PaginationResponse paginationRequest,
            @AuthenticationPrincipal String userEmail) {
        ticketService.getAllTickets(paginationRequest, userEmail);
        ApiResponse<PaginationResponse> response =
                new ApiResponse<>("Tickets fetched successfully", paginationRequest);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/adcmnt/{tcktd}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPPORT_AGENT','USER')")
    public ResponseEntity<ApiResponse<TicketCommentDto>> addComment(@PathVariable(value = "tcktd") Long ticketId, @RequestBody TicketCommentDto dto, @AuthenticationPrincipal String userEmail) {
        TicketCommentDto added = ticketService.addComment(ticketId, dto, userEmail);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Comment added successfully!", added));
    }

    @GetMapping("/breached")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public ResponseEntity<ApiResponse<PaginationResponse>> getAllBreachedTickets(
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "10") int pageSize) {

        PaginationResponse pagination = new PaginationResponse();
        pagination.setPageNumber(pageNumber);
        pagination.setPageSize(pageSize);

        PaginationResponse response = ticketService.getAllBreachedTickets(pagination);
        return ResponseEntity.ok(new ApiResponse<>("Fetched breached tickets successfully", response));
    }


}
