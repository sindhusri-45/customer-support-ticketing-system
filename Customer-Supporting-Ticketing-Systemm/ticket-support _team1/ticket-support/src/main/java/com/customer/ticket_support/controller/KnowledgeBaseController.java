package com.customer.ticket_support.controller;

import com.customer.ticket_support.dto.KBArticleDto;
import com.customer.ticket_support.dto.PaginationResponse;
import com.customer.ticket_support.entity.AppUser;
import com.customer.ticket_support.service.KnowledgeBaseService;
import com.customer.ticket_support.utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/kb")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class KnowledgeBaseController {

    private final KnowledgeBaseService service;

    @PostMapping("/adkb")
    @PreAuthorize("hasAnyRole('ADMIN','SUPPORT_AGENT')")
    public ResponseEntity<ApiResponse<KBArticleDto>> addArticle(@RequestBody KBArticleDto dto,
                                                                @AuthenticationPrincipal String userMail) {
        KBArticleDto created = service.addArticle(dto, userMail);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Article created successfully!", created));
    }


    @PostMapping("/updkb")
    @PreAuthorize("hasAnyRole('ADMIN','SUPPORT_AGENT')")
    public ResponseEntity<ApiResponse<KBArticleDto>> updateArticle(@RequestBody KBArticleDto dto) {
        KBArticleDto updated = service.updateArticle(dto);
        return ResponseEntity.ok(new ApiResponse<>("Article updated successfully", updated));
    }

    @GetMapping("/gtkbid/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPPORT_AGENT','USER')")
    public ResponseEntity<ApiResponse<KBArticleDto>> getArticleById(@PathVariable Long id) {
        KBArticleDto article = service.getArticleById(id);
        return ResponseEntity.ok(new ApiResponse<>("Article fetched successfully", article));
    }

    @PostMapping("/gtallkb")
    @PreAuthorize("hasAnyRole('ADMIN','SUPPORT_AGENT','USER')")
    public ResponseEntity<ApiResponse<PaginationResponse>> getAllArticles(@RequestBody PaginationResponse pagination) {
        service.getAllArticles(pagination);
        ApiResponse<PaginationResponse> response = new ApiResponse<>("Users Data", pagination);
        return ResponseEntity.status(HttpStatus.OK).body(response);    }

    @DeleteMapping("/delkb/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPPORT_AGENT')")
    public ResponseEntity<ApiResponse<String>> deleteArticle(@PathVariable Long id) {
        service.deleteArticle(id);
        return ResponseEntity.ok(new ApiResponse<>("Article deleted successfully!", null));
    }
}


