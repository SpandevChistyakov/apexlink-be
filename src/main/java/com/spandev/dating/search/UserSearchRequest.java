package com.spandev.dating.search;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class UserSearchRequest {

    private SearchFilters filters;

    private Pagination pagination;

    private SortOptions sort;
}
