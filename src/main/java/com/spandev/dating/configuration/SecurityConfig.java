package com.spandev.dating.configuration;

import com.spandev.dating.security.JwtAuthFilter;
import com.spandev.dating.security.JwtAuthProvider;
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
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthProvider jwtAuthProvider;

    private final JwtAuthFilter jwtAuthFilter;

    private final UserAuthenticationEntryPoint entryPoint;

    @Bean
    SecurityFilterChain configure(HttpSecurity http) throws Exception {

        AuthenticationManager authManager = authenticationManager(http);

        http
                .authenticationManager(authManager)
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .exceptionHandling(e -> e.authenticationEntryPoint(entryPoint))
                .addFilterBefore(jwtAuthFilter, BasicAuthenticationFilter.class)
                .authorizeHttpRequests(auth -> auth
                                .requestMatchers(HttpMethod.POST, "/register/**").permitAll()
                                .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                                .requestMatchers(HttpMethod.GET, "/register/**").permitAll()
                                .requestMatchers(HttpMethod.DELETE, "/register/deleteReservedUser").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/secure/restorePasswordQuery").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/secure/restorePassword").permitAll()
//                        .requestMatchers(HttpMethod.DELETE, "/secure/restorePassQuery").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/secure/confirmRestore").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/secure/changePassword").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/secure/validateRestorePasswordToken").permitAll()
                                .requestMatchers(HttpMethod.GET, "/allocation/**").permitAll()
//                                .requestMatchers(HttpMethod.GET, "/error").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/email/completeChange").permitAll()
                                .requestMatchers(HttpMethod.GET, "/users/offer/**").permitAll()
                                .requestMatchers(HttpMethod.POST, "/auth/refresh").permitAll()
                                .requestMatchers(HttpMethod.GET, "/files/url/**").permitAll()
                                .requestMatchers(HttpMethod.POST, "/auth/logout").authenticated()
                                .requestMatchers(HttpMethod.GET, "/users/a-offer/**").authenticated()
                                .requestMatchers(HttpMethod.POST, "/files/**").authenticated()
                                .requestMatchers(HttpMethod.GET, "/users/profileData/**").authenticated()
                                .requestMatchers(HttpMethod.PUT, "/users/personalData").authenticated()
                                .requestMatchers(HttpMethod.PUT, "/users/profileStatus").authenticated()
                                .requestMatchers(HttpMethod.PUT, "/users/mainData").authenticated()
                                .requestMatchers(HttpMethod.POST, "/users/**").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/users/search").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/users/a-search").authenticated()
                                .requestMatchers(HttpMethod.POST, "/api/email").authenticated()
                                .requestMatchers(HttpMethod.POST, "/api/secure/changePassRequest").authenticated()
                                .requestMatchers(HttpMethod.POST, "/api/email/confirmationCode").authenticated()
                                .requestMatchers(HttpMethod.PATCH, "/api/users/profileVisibility").authenticated()
                                .requestMatchers(HttpMethod.DELETE, "/api/photo/**").authenticated()
                                .requestMatchers(HttpMethod.DELETE, "/api/video/**").authenticated()
                                //************************ тестовые
                                //************************ тестовые
                                // изменение главного фото

                                //*********************************
                                //*********************************
                                .requestMatchers(HttpMethod.GET, "/api/cache/**").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/cache/**").permitAll()
                                .requestMatchers(HttpMethod.DELETE, "/api/cache/**").permitAll()
                                .requestMatchers(HttpMethod.PUT, "/users/portrait/**").hasRole("SIMPLE")
                                .requestMatchers("/ws/**").permitAll()
                                .requestMatchers(HttpMethod.GET, "/swagger-ui/**", "/v3/api-docs/**", "/swagger-resources/**", "/webjars/**").permitAll()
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

        RoleHierarchyImpl roleHierarchy = new RoleHierarchyImpl();
        String hierarchy =
                "ROLE_SUPER > ROLE_ADMIN " +
                        "ROLE_ADMIN > ROLE_MODER " +
                        "ROLE_MODER > ROLE_PREMIUM " +
                        "ROLE_PREMIUM > ROLE_SIMPLE ";
        roleHierarchy.setHierarchy(hierarchy);
        return roleHierarchy;
    }
}
