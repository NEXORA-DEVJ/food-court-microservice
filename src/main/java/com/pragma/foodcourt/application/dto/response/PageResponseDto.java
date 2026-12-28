package com.pragma.foodcourt.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PageResponseDto<T> {

    @Schema(description = "Items of the requested page")
    private List<T> content;

    @Schema(description = "Zero-based number of the returned page", example = "0")
    private int pageNumber;

    @Schema(description = "Maximum number of items per page", example = "10")
    private int pageSize;

    @Schema(description = "Total number of items in all pages", example = "25")
    private long totalElements;

    @Schema(description = "Total number of pages", example = "3")
    private int totalPages;
}