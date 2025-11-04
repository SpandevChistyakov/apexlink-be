package com.spandev.dating.controller;

import com.spandev.dating.search.UserSearchRequest;
import com.spandev.dating.search.UserSearchResponse;
import com.spandev.dating.service.iface.UserSearchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserSearchController {

    private final UserSearchService userSearchService;

    @PostMapping("/search")
    public ResponseEntity<UserSearchResponse> searchUsers(
            @RequestBody @Valid UserSearchRequest request,
            @RequestParam(required = false) String cursor, // Курсор для пагинации
            @RequestParam(defaultValue = "30") int size) { // Размер страницы

        UserSearchResponse result = userSearchService.search(
                request.getFilters(),
                cursor,
                size
        );

        return ResponseEntity.ok(result);
    }
}