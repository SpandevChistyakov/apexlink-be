package com.spandev.dating.controller;

import com.spandev.dating.helper.add_users.AddUsers;
import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.dto.user.UserEntityDto;
import com.spandev.dating.dto.user.UserGalleryDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.dto.user.UserUpdDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.Status;
import com.spandev.dating.service.iface.PortraitService;
import com.spandev.dating.service.iface.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    private final PortraitService portraitService;

    private final AddUsers addUsersService;

    @GetMapping("/{login}")
    public ResponseEntity<UserEntityDto> getUserByLogin(@PathVariable String login) {

        UserEntityDto user = userService.buildUserEntityDto(login);

        return new ResponseEntity<>(user, user != null ? HttpStatus.OK : HttpStatus.NOT_FOUND);
    }

    @GetMapping("/gallery")
    public ResponseEntity<List<UserGalleryDto>> getUsersGallery() {

        List<UserGalleryDto> users = userService.buildGalleryUsersList();

        return new ResponseEntity<>(users, HttpStatus.OK);
    }

    @PutMapping
    public ResponseEntity<UserProfileDto> updUser(@RequestBody UserUpdDto userUpdDto, Principal principal) {

        UserProfileDto updated = userService.updateUser(userUpdDto, principal.getName());

        return new ResponseEntity<>(updated, HttpStatus.OK);
    }

    @GetMapping("/profileData/{login}")
    public ResponseEntity<UserProfileDto> getUser(@PathVariable String login, Principal principal) {


        String currentUserLogin = principal != null ? ((User) ((UsernamePasswordAuthenticationToken) principal).getPrincipal()).getLogin() : "undefined";

        UserProfileDto user = userService.buildUserProfileDto(login, currentUserLogin);

        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @PutMapping("/portrait/{userId}")
    public ResponseEntity<Status> updPortrait(@PathVariable Long userId, @RequestBody PortraitDto portraitDto) {

        Status res = portraitService.updPortrait(userId, portraitDto);

        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @PostMapping("/{cnt}/{city}")
//    @PreAuthorize("")
    public ResponseEntity<Void> addUsers(@PathVariable Long cnt, @PathVariable Long city) {

        addUsersService.add(cnt, city);

        return new ResponseEntity<>(HttpStatus.OK);
    }
}
