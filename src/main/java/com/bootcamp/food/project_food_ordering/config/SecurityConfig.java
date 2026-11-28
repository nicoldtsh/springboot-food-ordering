package com.bootcamp.food.project_food_ordering.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  private final JwtDecoder jwtDecoder;
  private final CorsConfigurationSource corsConfigurationSource;

  public SecurityConfig(JwtDecoder jwtDecoder,
      CorsConfigurationSource corsConfigurationSource) {
    this.jwtDecoder = jwtDecoder;
    this.corsConfigurationSource = corsConfigurationSource;
  }

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http.cors(c -> c.configurationSource(corsConfigurationSource))
        .csrf(csrf -> csrf.disable())
        .sessionManagement(
            sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth
            .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
            .requestMatchers("/api/auth/register", "/api/auth/login",
                "/api/auth/logout", "/uploads/**")
            .permitAll().anyRequest().authenticated())
        .oauth2ResourceServer(
            rs -> rs.bearerTokenResolver(cookieBearerTokenResolver())
                .jwt(jwt -> jwt.decoder(jwtDecoder)));
    return http.build();
  }

  @Bean
  BearerTokenResolver cookieBearerTokenResolver() {
    return request -> {
      String auth = request.getHeader("Authorization");
      if (auth != null && auth.startsWith("Bearer ")) {
        return auth.substring(7);
      }
      if (request.getCookies() != null) {
        for (jakarta.servlet.http.Cookie c : request.getCookies()) {
          if ("token".equals(c.getName())) {
            return c.getValue();
          }
        }
      }
      return null;
    };
  }
}
