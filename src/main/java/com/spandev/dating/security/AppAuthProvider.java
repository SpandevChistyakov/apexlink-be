//package com.spandev.dating.security;
//
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.security.authentication.AuthenticationProvider;
//import org.springframework.security.authentication.BadCredentialsException;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.AuthenticationException;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Component;
//
//import java.util.Arrays;
//
//@Component
//@RequiredArgsConstructor
//@Slf4j
//public class AppAuthProvider implements AuthenticationProvider {
//
//    private final AppUserDetailsService userDetailsService;
//
//    private final PasswordEncoder passwordEncoder;
//
//    @Override
//    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
//
//        UserDetails user = userDetailsService.loadUserByUsername(authentication.getName());
//        log.info("user.getAuthorities() {}", user.getAuthorities());
//
//        return auth(authentication, user);
//    }
//
//    @Override
//    public boolean supports(Class<?> authentication) {
//
//        return UsernamePasswordAuthenticationToken
//                .class
//                .isAssignableFrom(authentication);
//    }
//
//    private UsernamePasswordAuthenticationToken auth(Authentication authentication, UserDetails user) {
//
//        boolean passMatches = passwordEncoder.matches((CharSequence) authentication.getCredentials(), user.getPassword());
//
//        boolean uNameMatches = user.getUsername().equals(authentication.getName());
//
//        if (uNameMatches && passMatches) {
//
//            return new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword(), user.getAuthorities());
//        } else {
//
//            throw new BadCredentialsException("Неверное имя пользователя или пароль!");
//        }
//    }
//}
//
//
