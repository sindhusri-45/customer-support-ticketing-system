package com.customer.ticket_support.repo;

import com.customer.ticket_support.entity.AppUser;
import com.customer.ticket_support.entity.Ticket;
import com.customer.ticket_support.enums.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;




public interface TicketRepo extends JpaRepository<Ticket, Long> {
    Page<Ticket> findByAssigneeIsNullOrAssignee(AppUser user, Pageable pageable);
    Page<Ticket> findByRequester(AppUser user, Pageable pageable);
    List<Ticket> findBySlaBreachedFalseAndStatusNot(TicketStatus ticketStatus);
    Page<Ticket> findBySlaBreachedTrue(Pageable pageable);
}
