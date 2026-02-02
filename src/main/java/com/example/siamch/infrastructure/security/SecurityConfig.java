package com.example.siamch.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
      .csrf(csrf -> csrf.disable())
      .authorizeHttpRequests(auth -> auth

        // Static
        .requestMatchers("/", "/index.html", "/styles.css", "/app.js", "/favicon.ico", "/webjars/**").permitAll()

        // WebSocket/SockJS/STOMP
        .requestMatchers("/ws/**", "/topic/**", "/app/**").permitAll()

        // REST (IMPORTANTE: incluir la ruta exacta /measurements)
        .requestMatchers(HttpMethod.POST, "/measurements").permitAll()
        .requestMatchers("/measurements/**").permitAll()

        // Alerts + Audit + Admin (para demo)
        .requestMatchers("/alerts", "/alerts/**").permitAll()
        .requestMatchers("/audit", "/audit/**").permitAll()
        .requestMatchers("/admin", "/admin/**").permitAll()

        // lo demás (DEV)
        .anyRequest().permitAll()
      )
      .httpBasic(Customizer.withDefaults())
      .formLogin(form -> form.disable())
      .build();
  }
}
