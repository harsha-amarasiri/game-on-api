package com.gameon.api.util;

import com.gameon.api.constants.PaginationConstants;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PaginationUtil {

    private PaginationUtil() {
        throw new IllegalStateException("Utility class" + this.getClass().getName() + " cannot be instantiated");
    }

    public static Pageable getPageable(int pageNumber, int pageSize, String sortBy, String sortDirection) {

        return PageRequest.of(
                pageNumber,
                pageSize,
                Sort.Direction.valueOf(sortDirection),
                sortBy
        );
    }

}
