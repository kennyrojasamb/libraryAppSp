package com.example.biblioteca.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

        @Bean
        public SecurityFilterChain filterChain(
                        HttpSecurity http) throws Exception {
                http
                                .csrf(csrf -> csrf.disable())
                                .authorizeHttpRequests(auth -> auth

                                                // pagine pubbliche — nessun login
                                                .requestMatchers(
                                                                "/swagger-ui/**",
                                                                "/swagger-ui.html",
                                                                "/v3/api-docs/**",
                                                                "/login",
                                                                "/registrati",
                                                                "/catalogo",
                                                                "/catalogo/**",
                                                                "/lista-autori",
                                                                "/css/**",
                                                                "/js/**",
                                                                "/images/**",
                                                                "/home",
                                                                "/", // questo permete de intrare in home/ e no ha /login
                                                                "/catalogoAut",
                                                                "/home.html")
                                                .permitAll()

                                                // solo ADMIN
                                                .requestMatchers("/admin/**")
                                                .hasRole("ADMIN")

                                                // ADMIN e USER (bibliotecari)
                                                .requestMatchers(
                                                                "/autori/**",
                                                                "/libri/**",
                                                                "/utenti/**",
                                                                "/prestiti/**")
                                                .hasAnyRole("ADMIN", "USER")

                                                // ADMIN, USER e UTENTE
                                                .requestMatchers(
                                                                "/",
                                                                "/miei-prestiti/**",
                                                                "/prenota/**",
                                                                "/profilo/**",
                                                                "/libri/**",
                                                                "/utenti/**")
                                                .hasAnyRole("ADMIN", "USER", "UTENTE")

                                                .anyRequest().authenticated())
                                .formLogin(form -> form
                                                .loginPage("/login")
                                                .defaultSuccessUrl("/", true)
                                                .failureUrl("/login?error=true")
                                                .permitAll())
                                .logout(logout -> logout
                                                .logoutUrl("/logout")
                                                .logoutSuccessUrl("/login?logout=true")
                                                .permitAll())
                                .exceptionHandling(ex -> ex
                                                .accessDeniedPage("/accesso-negato"));

                return http.build();
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }
}