package com.gameon.api.dto;

import com.gameon.api.constants.PaginationConstants;
import com.gameon.api.model.Genre;
import com.gameon.api.model.Status;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class GameSearchRequest {

    @Size(max = 100, message = "Title search term must not exceed 100 characters")
    private String title;

    @Size(max = 500, message = "Description search term must not exceed 500 characters")
    private String description;

    private Status status;

    @Min(value = 0, message = "Minimum likes must be non-negative")
    private List<Genre> genres;

    @Min(value = 0, message = "Maximum likes must be non-negative")
    private Integer minLikes;

    @Min(value = 0, message = "Page number must be non-negative")
    private Integer maxLikes;

    // Pagination
    @Min(value = 1, message = "Page size must be at least " + PaginationConstants.DEFAULT_SORT_BY)
    @Max(value = 100, message = "Page size must not exceed " + PaginationConstants.MAX_PAGE_SIZE)
    private Integer page = PaginationConstants.DEFAULT_PAGE_NUMBER;
    private Integer size = PaginationConstants.DEFAULT_PAGE_SIZE;

    // Sorting
    private String sortBy = PaginationConstants.DEFAULT_SORT_BY;
    private String sortDirection = PaginationConstants.DEFAULT_SORT_DIRECTION;

}
