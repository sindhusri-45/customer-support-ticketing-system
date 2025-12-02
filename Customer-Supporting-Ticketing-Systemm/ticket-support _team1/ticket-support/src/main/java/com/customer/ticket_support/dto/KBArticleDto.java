package com.customer.ticket_support.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@AllArgsConstructor
@NoArgsConstructor
public class KBArticleDto {
    private Long id;
    private String title;
    private String content;
    private String category;
    private String createdAt;
    private String updatedAt;
    private Long createdById;
}
