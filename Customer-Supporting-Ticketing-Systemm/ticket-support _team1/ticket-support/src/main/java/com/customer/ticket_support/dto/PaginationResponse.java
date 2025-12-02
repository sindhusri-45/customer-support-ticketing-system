package com.customer.ticket_support.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;



@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaginationResponse {
    private int pageNumber;
    private int pageSize;
    private long totalElements;
    private int totalPages;
    private boolean last;
    private List<AppUserDto> userDtos;
    private List<TicketDto> ticketDtos;
    private List<KBArticleDto> articles;
    private List<TicketSLADto> ticketsSla;
}
