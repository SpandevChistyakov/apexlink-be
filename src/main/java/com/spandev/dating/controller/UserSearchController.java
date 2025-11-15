package com.spandev.dating.controller;

import com.spandev.dating.entity.User;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.search.UserSearchRequest;
import com.spandev.dating.search.UserSearchResponse;
import com.spandev.dating.service.iface.UserSearchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserSearchController {

    private final UserRepository userRepository;

    private final UserSearchService userSearchService;

    @PostMapping("/a-search")
    public ResponseEntity<UserSearchResponse> aSearchUsers(
            @RequestBody @Valid UserSearchRequest request,
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = "30") int size,
            Authentication authentication) {

        // authentication.getPrincipal() - это уже User!
        User currentUser = (User) authentication.getPrincipal();

        UserSearchResponse result = userSearchService.search(
                request.getFilters(),
                cursor,
                size,
                currentUser
        );

        return ResponseEntity.ok(result);
    }

    @PostMapping("/search")
    public ResponseEntity<UserSearchResponse> searchUsers(
            @RequestBody @Valid UserSearchRequest request,
            @RequestParam(required = false) String cursor, // Курсор для пагинации
            @RequestParam(defaultValue = "30") int size) { // Размер страницы

        UserSearchResponse result = userSearchService.search(
                request.getFilters(),
                cursor,
                size,
                null
        );

        return ResponseEntity.ok(result);
    }
}