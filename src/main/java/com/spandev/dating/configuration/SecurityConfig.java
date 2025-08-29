package com.spandev.dating.configuration;

import com.spandev.dating.security.JwtAuthFilter;
import com.spandev.dating.security.JwtAuthProvider;
import com.spandev.dating.security.UserAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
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
                        .requestMatchers(HttpMethod.POST, "/register/new").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/refresh").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/register/loginAvailable/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/register/emailAvailable/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/register/reserve").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/register/deleteReservedUser").permitAll()
                        .requestMatchers(HttpMethod.POST, "/secure/restorePass").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/secure/restorePass").permitAll()
                        .requestMatchers(HttpMethod.POST, "/secure/confirmRestore").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/citiesUpload").permitAll()
                        .requestMatchers(HttpMethod.GET, "/static/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/allocation/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/files/upload").permitAll()
                        .requestMatchers(HttpMethod.GET, "/users/**").permitAll()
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
}
