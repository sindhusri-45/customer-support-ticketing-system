package com.customer.ticket_support.repo;

import com.customer.ticket_support.entity.TicketComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;



@Repository
public interface TicketCommentRepo extends JpaRepository<TicketComment, Long> {
}

















































