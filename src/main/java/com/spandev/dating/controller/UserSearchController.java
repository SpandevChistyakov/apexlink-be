package com.spandev.dating.controller;

import com.spandev.dating.entity.User;
import com.spandev.dating.model.InteractionUserResponse;
import com.spandev.dating.search.UserSearchRequest;
import com.spandev.dating.search.UserSearchResponse;
import com.spandev.dating.service.iface.AdmirersService;
import com.spandev.dating.service.iface.GuestService;
import com.spandev.dating.service.iface.UserSearchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/discovery")
@RequiredArgsConstructor
public class UserSearchController {

    private final UserSearchService userSearchService;

    private final GuestService guestService;

    private final AdmirersService admirersService;

    @PostMapping("/a-search")
    public ResponseEntity<UserSearchResponse> aSearchUsers(
            @RequestBody @Valid UserSearchRequest request,
            @RequestParam(required = false) String cursor, // Курсор для пагинации
            @RequestParam(defaultValue = "30") int size,   // Размер страницы
            @AuthenticationPrincipal User currentUser) {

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

    @GetMapping("/guests")
    public ResponseEntity<InteractionUserResponse> searchGuests(
            @RequestParam(defaultValue = "0") int cursor, // Курсор для пагинации
            @RequestParam(defaultValue = "30") int size,  // Размер страницы
            @AuthenticationPrincipal User currentUser) {

        InteractionUserResponse response = guestService.handleViewsQuery(currentUser, cursor, size);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/admirers")
    public ResponseEntity<InteractionUserResponse> searchAdmirers(
            @RequestParam(defaultValue = "0") int cursor, // Курсор для пагинации
            @RequestParam(defaultValue = "30") int size,  // Размер страницы
            @AuthenticationPrincipal User currentUser) {

        InteractionUserResponse response = admirersService.handleAdmirersQuery(currentUser, cursor, size);

        return ResponseEntity.ok(response);
    }
}