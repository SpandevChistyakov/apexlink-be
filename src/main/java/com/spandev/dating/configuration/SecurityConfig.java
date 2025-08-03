package com.spandev.dating.configuration;

import com.spandev.dating.security.AppAuthProvider;
import com.spandev.dating.security.JwtAuthFilter;
import com.spandev.dating.security.JwtAuthProvider;
import com.spandev.dating.security.UserAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final AppAuthProvider authenticationProvider;

    private final JwtAuthProvider jwtAuthProvider;

    private final UserAuthenticationEntryPoint entryPoint;

    @Bean
    SecurityFilterChain configure(HttpSecurity http) throws Exception {

        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .exceptionHandling(e -> e.authenticationEntryPoint(entryPoint))
                .addFilterBefore(new JwtAuthFilter(jwtAuthProvider), BasicAuthenticationFilter.class)
                .authenticationProvider(authenticationProvider)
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
                        .requestMatchers(HttpMethod.GET, "/user-photos/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/allocation/**").permitAll()
                        .requestMatchers("/ws/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/swagger-ui/**", "/v3/api-docs/**", "/swagger-resources/**", "/webjars/**").permitAll()
                        .anyRequest().authenticated()
                );

        return http.build();
    }
}
