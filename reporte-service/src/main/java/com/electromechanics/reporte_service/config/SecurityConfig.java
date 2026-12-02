package com.electromechanics.reporte_service.config;

import com.electromechanics.reporte_service.service.JwtService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .headers(h -> h.frameOptions(f -> f.sameOrigin()))
            .exceptionHandling(e -> e.authenticationEntryPoint((request, response, ex) ->
<<<<<<< HEAD
                    response.setStatus(401)))
=======
                    response.setStatus(401))
            .accessDeniedHandler((request, response, ex) ->
                    response.setStatus(403)))
>>>>>>> 4cded81 (control de imagenes en db)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/reportes").hasRole("TRABAJADOR")
                .requestMatchers(HttpMethod.GET, "/api/v1/reportes/mios").hasRole("TRABAJADOR")
<<<<<<< HEAD
=======
                .requestMatchers(HttpMethod.POST, "/api/v1/reportes/imagenes").hasRole("TRABAJADOR")
                .requestMatchers(HttpMethod.GET, "/api/v1/reportes/imagenes/**").hasAnyRole("TRABAJADOR", "SUPERVISOR")
>>>>>>> 4cded81 (control de imagenes en db)
                .requestMatchers("/api/v1/reportes/**").hasRole("SUPERVISOR")
                .anyRequest().authenticated())
            .addFilterBefore(new JwtAuthenticationFilter(jwtService),
                    UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}