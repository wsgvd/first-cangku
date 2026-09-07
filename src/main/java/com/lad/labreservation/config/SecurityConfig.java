package com.lad.labreservation.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf().disable()
                .cors().and()
                .authorizeHttpRequests(auth -> auth
                        .antMatchers("/api/user/login", "/api/user/register").permitAll()
                        .antMatchers("/api/user/list", "/api/user/*/status").hasRole("ADMIN")
                        .antMatchers(HttpMethod.POST, "/api/equipment/add").hasRole("ADMIN")
                        .antMatchers(HttpMethod.PUT, "/api/equipment/update").hasRole("ADMIN")
                        .antMatchers(HttpMethod.DELETE, "/api/equipment/*").hasRole("ADMIN")
                        .antMatchers("/api/dashboard/**").hasRole("ADMIN")
                        .antMatchers("/api/operation-logs/**").hasRole("ADMIN")
                        .antMatchers("/api/chat/all").hasRole("ADMIN")
                        .antMatchers("/api/notifications/**").authenticated()
                        .antMatchers("/api/reservation/pending", "/api/reservation/approve/**", "/api/reservation/reject/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .formLogin().disable()
                .httpBasic().disable()
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
