package com.spandev.dating.configuration;

import com.spandev.dating.security.JwtAuthFilter;
import com.spandev.dating.security.JwtAuthProvider;
import com.spandev.dating.security.SessionValidationFilter;
import com.spandev.dating.security.UserAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthProvider jwtAuthProvider;

    private final JwtAuthFilter jwtAuthFilter;

    private final UserAuthenticationEntryPoint entryPoint;

    private final SessionValidationFilter sessionValidationFilter;

    @Bean
    SecurityFilterChain configure(HttpSecurity http) throws Exception {

        AuthenticationManager authManager = authenticationManager(http);

        http
                .authenticationManager(authManager)
                .cors(Customizer.withDefaults()) // Будет использовать corsConfigurationSource бин
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .exceptionHandling(e -> e.authenticationEntryPoint(entryPoint))
                // Правильный порядок фильтров:
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(sessionValidationFilter, JwtAuthFilter.class)
                .authorizeHttpRequests(auth -> auth
                        // разрешаем OPTIONS запросы для всех эндпоинтов !!!
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // === ПУБЛИЧНЫЕ ЭНДПОИНТЫ ===
                        .requestMatchers(HttpMethod.POST,
                                "/register/**",
                                "/auth/login",
                                "/api/secure/restorePasswordQuery",
                                "/api/secure/restorePassword",
                                "/api/secure/confirmRestore",
                                "/api/secure/changePassword",
                                "/api/secure/validateRestorePasswordToken",
                                "/api/email/completeChange",
                                "/api/promo/**"
                        ).permitAll()

                        .requestMatchers(HttpMethod.GET,
                                "/register/**",
                                "/allocation/**",
                                "/api/util/filters",
                                "/files/url/**",
                                "/api/discovery/feed",
                                "/api/promo/**"
                        ).permitAll()

                        .requestMatchers(HttpMethod.DELETE,
                                "/register/deleteReservedUser"
                        ).permitAll()

                        .requestMatchers(HttpMethod.POST,
                                "/auth/refresh",
                                "/api/discovery/search"
                        ).permitAll()

                        // === АУТЕНТИФИЦИРОВАННЫЕ (любой авторизованный) ===
                        .requestMatchers(HttpMethod.POST,
                                "/api/email",
                                "/api/secure/changePassRequest",
                                "/api/email/confirmationCode",
                                "/api/blackList/**",
                                "/api/moderator/changeFieldStatus",
                                "/api/moderator/blockPhoto/**",
                                "/api/moderator/unblockPhoto/**",
                                "/api/messages",
                                "/files/**",
                                "/api/staffChat",
                                "/api/tickets",
                                "/auth/logout",
                                "/api/support",
                                "/api/messageReaction"
                        ).authenticated()

                        .requestMatchers(HttpMethod.GET,
                                "/api/users/a-profileData/**",
                                "/api/sessions",
                                "/api/discovery/guests/**",
                                "/api/discovery/a-search/**",
                                "/api/discovery/admirers/**",
                                "/api/profiles",
                                "/api/messages/chatPreview",
                                "/api/moderate/**",
                                "/api/moderation/**",
                                "/api/tickets/**",
                                "/api/moderator/userData/**",
                                "/api/notifications",
                                "/api/cache/videoUrls/**"
                        ).authenticated()

                        .requestMatchers(HttpMethod.PUT,
                                "/api/users/personalData",
                                "/api/users/mainData"
                        ).authenticated()

                        .requestMatchers(HttpMethod.PATCH,
                                "/api/users/profileVisibility"
                        ).authenticated()

                        .requestMatchers(HttpMethod.DELETE,
                                "/api/photo/**",
                                "/api/video/**",
                                "/api/restriction/**",
                                "/api/messageReaction"
                        ).authenticated()

                        // === WebSocket ===
                        .requestMatchers("/ws/**", "/ws/info/**").permitAll()

                        // === Swagger/Actuator ===
                        .requestMatchers(
                                HttpMethod.GET,
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger-resources/**",
                                "/api/users/profileData/**",
                                "/webjars/**"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/cache/**",
                                "/api/users/addTest/**"
                        ).authenticated()

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/cache/**"
                        ).authenticated()

                        // === ВСЕ ОСТАЛЬНЫЕ ===
                        .anyRequest().authenticated()
                );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {

        return http.getSharedObject(AuthenticationManagerBuilder.class)
                .authenticationProvider(jwtAuthProvider)
                .build();
    }

    @Bean
    public RoleHierarchy roleHierarchy() {

        return RoleHierarchyImpl.withDefaultRolePrefix()
                .role("SUPER_ADMIN").implies("ADMIN")
                .role("ADMIN").implies("MODERATOR")
                .role("ADMIN").implies("SUPPORT")
                .build();
    }
}