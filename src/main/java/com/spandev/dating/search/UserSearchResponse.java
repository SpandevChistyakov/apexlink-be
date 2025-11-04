package com.spandev.dating.search;

import com.spandev.dating.dto.user.UserGalleryDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSearchResponse {

    private List<UserGalleryDto> users;

    private String nextCursor;

    private boolean hasMore;
}