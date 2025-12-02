package com.customer.ticket_support.service.impl;

import com.customer.ticket_support.dto.KBArticleDto;
import com.customer.ticket_support.dto.PaginationResponse;
import com.customer.ticket_support.entity.AppUser;
import com.customer.ticket_support.entity.KnowledgeBaseArticle;
import com.customer.ticket_support.exception_config.DatabaseOperationException;
import com.customer.ticket_support.exception_config.InvalidRequestException;
import com.customer.ticket_support.exception_config.ObjectNotFoundException;
import com.customer.ticket_support.repo.AppUserRepo;
import com.customer.ticket_support.repo.KnowledgeBaseRepo;
import com.customer.ticket_support.service.KnowledgeBaseService;
import com.customer.ticket_support.utils.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
public class KnowledgeBaseServiceImpl implements KnowledgeBaseService {

    private final KnowledgeBaseRepo articleRepo;
    private final AppUserRepo appUserRepo;

    private static final String DEFAULT_PATTERN = "dd-MMM-yyyy HH:mm";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(DEFAULT_PATTERN);


    @Override
    public KBArticleDto addArticle(KBArticleDto dto, String userMail) {
        try {
            KnowledgeBaseArticle article = dtoToEntity(dto);
            AppUser user = appUserRepo.findByEmail(userMail)
                    .orElseThrow(() -> new ObjectNotFoundException("User not found"));
            article.setCreatedBy(user);
            KnowledgeBaseArticle saved = articleRepo.save(article);
            return entityToDto(saved);
        }catch (ObjectNotFoundException e){
            throw e;
        }catch (Exception e) {
            throw new DatabaseOperationException("Error creating article, please try again!");
        }
    }

    @Override
    public KBArticleDto updateArticle(KBArticleDto dto) {
        try {
            KnowledgeBaseArticle article = articleRepo.findById(dto.getId())
                    .orElseThrow(() -> new ObjectNotFoundException("Article not found"));
            KnowledgeBaseArticle updated = updateEntity(article, dto);
            return entityToDto(articleRepo.save(updated));
        }catch (ObjectNotFoundException e){
            throw e;
        }
        catch (Exception e){
            throw new DatabaseOperationException("Something went wrong, Try again");
        }
    }

    @Override
    public KBArticleDto getArticleById(Long id) {
        try {
            KnowledgeBaseArticle article = articleRepo.findById(id)
                    .orElseThrow(() -> new ObjectNotFoundException("Article not found"));
            return entityToDto(article);
        }catch (ObjectNotFoundException e){
            throw e;
        }
        catch (Exception e){
            throw new DatabaseOperationException("Something went wrong, Try again");
        }
    }

    @Override
    public void getAllArticles(PaginationResponse pagination) {
        try {
            int pageNumber = (!Validator.isValid(pagination.getPageNumber())) ? 0 : pagination.getPageNumber();
            int pageSize = (!Validator.isValid(pagination.getPageSize())) ? 10 : pagination.getPageSize();

            Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("id").descending());
            Page<KnowledgeBaseArticle> page = articleRepo.findAllByOrderByIdDesc(pageable);

            if (page == null || page.isEmpty()) {
                throw new ObjectNotFoundException("No articles found in the Knowledge Base!");
            }

            List<KBArticleDto> dtos = page.getContent().stream()
                    .map(this::entityToDto)
                    .collect(Collectors.toList());

            pagination.setTotalElements(page.getTotalElements());
            pagination.setTotalPages(page.getTotalPages());
            pagination.setLast(page.isLast());
            pagination.setArticles(dtos);
        } catch (ObjectNotFoundException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw new InvalidRequestException("Invalid pagination request: " + e.getMessage());
        } catch (DataAccessException e) {
            throw new DatabaseOperationException("Something went wrong while fetching articles", e);
        } catch (Exception e) {
            throw new DatabaseOperationException("Unexpected error while fetching Knowledge Base articles", e);
        }
    }
    @Override
    public void deleteArticle(Long id) {
        try {
            KnowledgeBaseArticle article = articleRepo.findById(id)
                    .orElseThrow(() -> new ObjectNotFoundException("Article not found with ID: " + id));

            articleRepo.delete(article);

        } catch (ObjectNotFoundException e) {
            throw e;
        } catch (DataAccessException e) {
            throw new DatabaseOperationException("Error occurred while deleting the article from database", e);
        } catch (Exception e) {
            throw new DatabaseOperationException("Unexpected error while deleting article", e);
        }
    }


    /**
     * Method which sets the updated values while updating article
     * @param article
     * @param dto
     * @return KnowledgeBaseArticle
     */
    private KnowledgeBaseArticle updateEntity(KnowledgeBaseArticle article, KBArticleDto dto) {
        if (dto.getTitle() != null) article.setTitle(dto.getTitle());
        if (dto.getContent() != null) article.setContent(dto.getContent());
        if (dto.getCategory() != null) article.setCategory(dto.getCategory());
        return article;
    }


    /**
     * Method which converts Entity to Dto
     * @param article
     * @return KBArticleDto
     */
    private KBArticleDto entityToDto(KnowledgeBaseArticle article) {
        KBArticleDto dto = new KBArticleDto();
        dto.setId(article.getId());
        dto.setTitle(article.getTitle());
        dto.setContent(article.getContent());
        dto.setCategory(article.getCategory());
        dto.setCreatedAt(article.getCreatedAt() != null ? dateToStringFormat(article.getCreatedAt()) : null);
        dto.setUpdatedAt(article.getUpdatedAt() != null ? dateToStringFormat(article.getUpdatedAt()) : null);
        dto.setCreatedById(article.getCreatedBy() != null ? article.getCreatedBy().getId() : null);
        return dto;
    }

    /**
     * Method which converts Dto to Entity
     * @param dto
     * @return KnowledgeBaseArticle
     */
    private KnowledgeBaseArticle dtoToEntity(KBArticleDto dto) {
        KnowledgeBaseArticle article = new KnowledgeBaseArticle();
        article.setTitle(dto.getTitle());
        article.setContent(dto.getContent());
        article.setCategory(dto.getCategory());
        return article;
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
}
