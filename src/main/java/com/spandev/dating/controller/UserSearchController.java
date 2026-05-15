package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.entity.User;
import com.spandev.dating.model.InteractionUserResponse;
import com.spandev.dating.search.UserSearchRequest;
import com.spandev.dating.search.UserSearchResponse;
import com.spandev.dating.service.iface.*;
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

    private final ULikeService uLikeService;

    private final MutualLikeService mutualLikeService;

    private final FetchFavoriteService favoriteService;

    @RequireAppUser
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

    @RequireAppUser
    @GetMapping("/guests")
    public ResponseEntity<InteractionUserResponse> searchGuests(
            @RequestParam(defaultValue = "0") int cursor, // Курсор для пагинации
            @RequestParam(defaultValue = "30") int size,  // Размер страницы
            @AuthenticationPrincipal User currentUser) {

        InteractionUserResponse response = guestService.handleViewsQuery(currentUser, cursor, size);

        return ResponseEntity.ok(response);
    }

    @RequireAppUser
    @GetMapping("/admirers")
    public ResponseEntity<InteractionUserResponse> searchAdmirers(
            @RequestParam(defaultValue = "0") int cursor, // Курсор для пагинации
            @RequestParam(defaultValue = "30") int size,  // Размер страницы
            @AuthenticationPrincipal User currentUser) {

        InteractionUserResponse response = admirersService.handleAdmirersQuery(currentUser, cursor, size);

        return ResponseEntity.ok(response);
    }

    @RequireAppUser
    @GetMapping("/u-like")
    public ResponseEntity<InteractionUserResponse> searchULike(
            @RequestParam(defaultValue = "0") int cursor, // Курсор для пагинации
            @RequestParam(defaultValue = "30") int size,  // Размер страницы
            @AuthenticationPrincipal User currentUser) {

        InteractionUserResponse response = uLikeService.handleULikeQuery(currentUser, cursor, size);

        return ResponseEntity.ok(response);
    }

    @RequireAppUser
    @GetMapping("/mutual-like")
    public ResponseEntity<InteractionUserResponse> searchMutualLike(
            @RequestParam(defaultValue = "0") int cursor, // Курсор для пагинации
            @RequestParam(defaultValue = "30") int size,  // Размер страницы
            @AuthenticationPrincipal User currentUser) {

        InteractionUserResponse response = mutualLikeService.handleMutualLikeQuery(currentUser, cursor, size);

        return ResponseEntity.ok(response);
    }

    @RequireAppUser
    @GetMapping("/favorites")
    public ResponseEntity<InteractionUserResponse> searchFavorites(
            @AuthenticationPrincipal User currentUser) {

        InteractionUserResponse response = favoriteService.handleFavoriteQuery(currentUser);

        return ResponseEntity.ok(response);
    }
}