package com.customer.ticket_support.service.impl;

import com.customer.ticket_support.dto.*;
import com.customer.ticket_support.entity.AppUser;
import com.customer.ticket_support.entity.Ticket;
import com.customer.ticket_support.entity.TicketComment;
import com.customer.ticket_support.enums.TicketPriority;
import com.customer.ticket_support.enums.TicketStatus;
import com.customer.ticket_support.enums.UserRole;
import com.customer.ticket_support.exception_config.DatabaseOperationException;
import com.customer.ticket_support.exception_config.InvalidRequestException;
import com.customer.ticket_support.exception_config.ObjectNotFoundException;
import com.customer.ticket_support.repo.AppUserRepo;
import com.customer.ticket_support.repo.TicketCommentRepo;
import com.customer.ticket_support.repo.TicketRepo;
import com.customer.ticket_support.service.TicketService;
import com.customer.ticket_support.utils.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
@EnableScheduling
public class TicketServiceImpl implements TicketService {

    private final TicketRepo ticketRepo;
    private final TicketCommentRepo commentRepo;
    private final AppUserRepo appUserRepo;

    private static final String DEFAULT_PATTERN = "dd-MMM-yyyy HH:mm";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(DEFAULT_PATTERN);


    @Override
    public TicketDto createTicket(TicketDto dto, String userMail) {
        try {
            AppUser requester = appUserRepo.findByEmail(userMail)
                    .orElseThrow(() -> new ObjectNotFoundException("Requester not found"));
            Ticket ticket = ticketDtoToEntity(dto, requester);

            // SLA due date
            ticket.setSlaDueAt(calculateDueDate(TicketPriority.valueOf(dto.getPriority())));
            ticket.setSlaBreached(false);

            Ticket saved = ticketRepo.save(ticket);
            return ticketEntityToDto(saved);
        } catch (ObjectNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseOperationException("Something went wrong while creating ticket!");
        }
    }

    @Override
    public TicketDto updateTicket(TicketDto dto, String userEmail) {
        try {
            AppUser user = appUserRepo.findByEmail(userEmail)
                    .orElseThrow(() -> new ObjectNotFoundException("User not found"));

            Ticket ticket = ticketRepo.findById(dto.getId())
                    .orElseThrow(() -> new ObjectNotFoundException("Ticket not found"));

            if (user.getRole() == UserRole.USER && !ticket.getRequester().getEmail().equals(userEmail)) {
                throw new InvalidRequestException("Not authorized to update this ticket");
            }

            ticket.setSubject(dto.getSubject());
            ticket.setStatus(TicketStatus.valueOf(dto.getStatus()));
            if(TicketStatus.valueOf(dto.getStatus()).equals(TicketStatus.CLOSED)){
                ticket.setResolvedAt(LocalDateTime.now());
            }
            if (ticket.getResolvedAt().isAfter(ticket.getSlaDueAt())) {
                ticket.setSlaBreached(true);
            }
            ticket.setPriority(TicketPriority.valueOf(dto.getPriority()));
            ticket.setUpdatedAt(LocalDateTime.now());
            Ticket updated = ticketRepo.save(ticket);
            return ticketEntityToDto(updated);
        } catch (Exception e) {
            throw new DatabaseOperationException("Something went wrong while updating ticket");
        }
    }

    @Override
    public TicketDto getTicketById(Long id, String userEmail) {
        try {
            AppUser user = appUserRepo.findByEmail(userEmail)
                    .orElseThrow(() -> new ObjectNotFoundException("User not found"));

            Ticket ticket = ticketRepo.findById(id)
                    .orElseThrow(() -> new ObjectNotFoundException("Ticket not found"));

            if (user.getRole() == UserRole.USER && !ticket.getRequester().getEmail().equals(userEmail)) {
                throw new InvalidRequestException("Not authorized to view this ticket");
            }
            if (user.getRole() == UserRole.SUPPORT_AGENT &&
                    ticket.getAssignee() != null &&
                    !ticket.getAssignee().getEmail().equals(userEmail)) {
                throw new InvalidRequestException("Not authorized to view this ticket");
            }
            return ticketEntityToDto(ticket);
        } catch (ObjectNotFoundException | InvalidRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseOperationException("Something went wrong while fetching ticket");
        }
    }

    @Override
    public void getAllTickets(PaginationResponse paginationRequest, String userEmail) {
        try {
            AppUser user = appUserRepo.findByEmail(userEmail).orElseThrow(() -> new ObjectNotFoundException("User not found"));
            int pageNumber = Math.max(paginationRequest.getPageNumber(), 0);
            int pageSize = paginationRequest.getPageSize() <= 0 ? 10 : paginationRequest.getPageSize();
            Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("createdAt").descending());
            Page<Ticket> ticketsPage;
            if (user.getRole() == UserRole.ADMIN) {
                ticketsPage = ticketRepo.findAll(pageable);
            } else if (user.getRole() == UserRole.SUPPORT_AGENT) {
                ticketsPage = ticketRepo.findByAssigneeIsNullOrAssignee(user, pageable);
            } else {
                ticketsPage = ticketRepo.findByRequester(user, pageable);
            }
            if (ticketsPage == null || ticketsPage.isEmpty()) {
                throw new ObjectNotFoundException("No tickets found for the given page");
            }
            setPaginationForTickets(ticketsPage, paginationRequest);

        } catch (ObjectNotFoundException e) {
            throw e;
        } catch (DatabaseOperationException e) {
            throw new DatabaseOperationException("Database error while fetching tickets", e);
        } catch (Exception e) {
            throw new DatabaseOperationException("Unexpected error while fetching tickets", e);
        }
    }

    @Override
    public TicketCommentDto addComment(Long ticketId, TicketCommentDto dto, String userEmail) {
        try {
            AppUser user = appUserRepo.findByEmail(userEmail)
                    .orElseThrow(() -> new ObjectNotFoundException("User not found"));
            Ticket ticket = ticketRepo.findById(ticketId)
                    .orElseThrow(() -> new ObjectNotFoundException("Ticket not found"));

            if (user.getRole() == UserRole.USER &&
                    !ticket.getRequester().getEmail().equals(userEmail)) {
                throw new InvalidRequestException("Not authorized to comment");
            }
            TicketComment comment = new TicketComment();
            comment.setBody(dto.getBody());
            comment.setTicket(ticket);
            comment.setUser(user);
            comment.setCreatedAt(LocalDateTime.now());
            TicketComment saved = commentRepo.save(comment);
            return commentEntityToDto(saved);
        } catch (Exception e) {
            throw new DatabaseOperationException("Something went wrong while adding comment");
        }
    }

    @Override
    public TicketDto assignTicketToAgent(TicketDto dto, String userEmail) {
        try {
            Optional<AppUser> assignee = appUserRepo.findById(dto.getAssigneeId());
            if (assignee.isEmpty()) {
                throw new ObjectNotFoundException("Support Agent not found");
            }
            Optional<Ticket> optionalTicket = ticketRepo.findById(dto.getId());
            if (optionalTicket.isEmpty()) {
                throw new ObjectNotFoundException("Ticket not found");
            }
            optionalTicket.get().setAssignee(assignee.get());
            Ticket assignedTicket = ticketRepo.save(optionalTicket.get());
            return ticketEntityToDto(assignedTicket);
        } catch (ObjectNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseOperationException("Something went Wrong!");
        }
    }

    @Override
    public PaginationResponse getAllBreachedTickets(PaginationResponse pagination) {
        try {
            int pageNumber = (!Validator.isValid(pagination.getPageNumber())) ? 0 : pagination.getPageNumber();
            int pageSize = (!Validator.isValid(pagination.getPageSize())) ? 10 : pagination.getPageSize();

            Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("id").descending());
            Page<Ticket> ticketPage = ticketRepo.findBySlaBreachedTrue(pageable);

            if (ticketPage == null || ticketPage.isEmpty()) {
                throw new ObjectNotFoundException("No breached tickets found!");
            }

            List<TicketSLADto> dtos = ticketPage.getContent().stream()
                    .map(this::mapToSlaDto)
                    .toList();

            pagination.setTotalElements(ticketPage.getTotalElements());
            pagination.setTotalPages(ticketPage.getTotalPages());
            pagination.setLast(ticketPage.isLast());
            pagination.setTicketsSla(dtos);
            return pagination;

        } catch (ObjectNotFoundException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw new InvalidRequestException("Invalid pagination request: " + e.getMessage());
        } catch (DataAccessException e) {
            throw new DatabaseOperationException("Something went wrong while fetching breached tickets", e);
        } catch (Exception e) {
            throw new DatabaseOperationException("Unexpected error while fetching breached tickets", e);
        }
    }


    /**
     * Method which returns Breached TicketSLA Object
     * @param ticket
     * @return TicketSLADto
     */
    private TicketSLADto mapToSlaDto(Ticket ticket) {
        return new TicketSLADto(
                ticket.getId(),
                ticket.getPriority(),
                ticket.getStatus(),
                dateToStringFormat(ticket.getCreatedAt()),
                dateToStringFormat(ticket.getSlaDueAt()),
                dateToStringFormat(ticket.getResolvedAt()),
                ticket.isSlaBreached()
        );
    }

    /**
     * Method which will set the data of pageable to PaginationResponse
     *
     * @param ticketsPage
     * @param paginationResponse
     */
    private void setPaginationForTickets(Page<Ticket> ticketsPage, PaginationResponse paginationResponse) {
        paginationResponse.setPageNumber(ticketsPage.getNumber());
        paginationResponse.setPageSize(ticketsPage.getSize());
        paginationResponse.setTotalElements(ticketsPage.getTotalElements());
        paginationResponse.setTotalPages(ticketsPage.getTotalPages());
        paginationResponse.setLast(ticketsPage.isLast());

        List<TicketDto> ticketDtos = ticketsPage.getContent().stream()
                .map(this::ticketEntityToDto)
                .toList();

        paginationResponse.setTicketDtos(ticketDtos);
    }


    /**
     * Method which converts Ticket Entity to TicketDto
     *
     * @param ticket
     * @return TicketDto
     */
    private TicketDto ticketEntityToDto(Ticket ticket) {
        TicketDto dto = new TicketDto();
        dto.setId(ticket.getId());
        dto.setSubject(ticket.getSubject());
        dto.setStatus(ticket.getStatus().name());
        dto.setPriority(ticket.getPriority().name());
        dto.setRequester(appUserEntityToDto(ticket.getRequester()));
        if (ticket.getAssignee() != null) {
            dto.setAssignee(appUserEntityToDto(ticket.getAssignee()));
        }
        List<TicketCommentDto> comments = ticket.getComments().stream()
                .map(this::commentEntityToDto).toList();
        dto.setComments(comments);
        dto.setCreatedAt(dateToStringFormat(ticket.getCreatedAt()));
        dto.setUpdatedAt(dateToStringFormat(ticket.getUpdatedAt()));
        return dto;
    }


    /**
     * Method which converts TicketDto to Ticket Entity while raising a ticket
     *
     * @param dto
     * @param requester
     * @return Ticket
     */
    private Ticket ticketDtoToEntity(TicketDto dto, AppUser requester) {
        Ticket ticket = new Ticket();
        ticket.setSubject(dto.getSubject());
        ticket.setStatus(TicketStatus.valueOf(dto.getStatus()));
        ticket.setPriority(TicketPriority.valueOf(dto.getPriority()));
        ticket.setRequester(requester);
        ticket.setCreatedAt(LocalDateTime.now());
        ticket.setUpdatedAt(LocalDateTime.now());
        return ticket;
    }


    /**
     * Method which converts TicketComment to TicketCommentDto
     *
     * @param comment
     * @return TicketCommentDto
     */
    private TicketCommentDto commentEntityToDto(TicketComment comment) {
        TicketCommentDto dto = new TicketCommentDto();
        dto.setId(comment.getId());
        dto.setBody(comment.getBody());
        dto.setUser(appUserEntityToDto(comment.getUser()));
        dto.setCreatedAt(dateToStringFormat(comment.getCreatedAt()));
        return dto;
    }

    /**
     * Method to convert AppUser to AppUserDto
     *
     * @param appUser
     * @return AppUserDto
     */
    private AppUserDto appUserEntityToDto(AppUser appUser) {
        AppUserDto dto = new AppUserDto();
        if (Validator.isValid(appUser.getId())) {
            dto.setId(appUser.getId());
        }
        if (Validator.isValid(appUser.getEmail())) {
            dto.setEmail(appUser.getEmail());
        }
        if (Validator.isValid(appUser.getName())) {
            dto.setName(appUser.getName());
        }
        if (Validator.isValid(appUser.getRole())) {
            dto.setRole(appUser.getRole().name());
        }
        return dto;
    }

    /**
     * Method which converts LocalDateTime to String Format
     *
     * @param dateTime
     * @return String
     */
    public String dateToStringFormat(LocalDateTime dateTime) {
        if (dateTime == null) return null;
        return dateTime.format(FORMATTER);
    }

    /**
     * Method which returns Time SLA Due date based on priority
     * @param priority
     * @return LocalDateTime
     */
    private LocalDateTime calculateDueDate(TicketPriority priority) {
        LocalDateTime now = LocalDateTime.now();
        return switch (priority) {
            case HIGH -> now.plusHours(5);
            case MEDIUM -> now.plusHours(8);
            case LOW -> now.plusHours(24);
        };
    }
    /**
     * Job which Monitor all tickets raised by users and if the due date exceeds then will mark as Breached Tickets
     */
    @Scheduled(fixedRate = 600000) // every 10 minutes
    public void checkSlaBreaches() {
        List<Ticket> openTickets = ticketRepo.findBySlaBreachedFalseAndStatusNot(TicketStatus.CLOSED);
        LocalDateTime now = LocalDateTime.now();

        for (Ticket ticket : openTickets) {
            if (ticket.getSlaDueAt().isBefore(now)) {
                ticket.setSlaBreached(true);
                ticketRepo.save(ticket);
            }
        }
    }

}
