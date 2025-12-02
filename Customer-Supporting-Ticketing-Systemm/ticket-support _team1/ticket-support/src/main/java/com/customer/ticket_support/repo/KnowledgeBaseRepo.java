package com.customer.ticket_support.repo;

import com.customer.ticket_support.entity.KnowledgeBaseArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;



@Repository
public interface KnowledgeBaseRepo extends JpaRepository<KnowledgeBaseArticle, Long> {
    Page<KnowledgeBaseArticle> findAllByOrderByIdDesc(Pageable pageable);
}
