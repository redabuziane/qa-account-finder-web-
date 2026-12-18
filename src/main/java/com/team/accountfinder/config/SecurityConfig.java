package com.team.accountfinder.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth

                // Public login page and static resources
                .requestMatchers(
    "/login",
    "/register",
    "/css/**",
    "/js/**",
    "/images/**",
    "/favicon.ico"
).permitAll()

                // Admin pages and APIs
                .requestMatchers(
                    "/admin",
                    "/admin/**",
                    "/api/admin",
                    "/api/admin/**"
                ).hasRole("ADMIN")

                // QA and Admin can read account information
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/**"
                ).hasAnyRole("ADMIN", "QA")

                // Temporarily block all other API operations
                // until we classify their permissions
                .requestMatchers(
                    "/api/**"
                ).denyAll()

                // Other application pages require login
                .anyRequest().authenticated()
            )

            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", false)
                .failureUrl("/login?error")
                .permitAll()
            )

            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .permitAll()
            );

        return http.build();
    }
}