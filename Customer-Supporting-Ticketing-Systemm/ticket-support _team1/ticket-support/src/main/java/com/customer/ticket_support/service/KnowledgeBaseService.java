package com.customer.ticket_support.service;

import com.customer.ticket_support.dto.KBArticleDto;
import com.customer.ticket_support.dto.PaginationResponse;
import com.customer.ticket_support.entity.AppUser;



public interface KnowledgeBaseService {
    KBArticleDto addArticle(KBArticleDto dto, String userMail);
    KBArticleDto updateArticle(KBArticleDto dto);
    KBArticleDto getArticleById(Long id);
    void getAllArticles(PaginationResponse pagination);
    void deleteArticle(Long id);

}
