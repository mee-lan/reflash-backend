package com.project.reflash.backend.config;

import com.project.reflash.backend.exception_handling.CustomBasicAuthenticationEntryPoint;
import com.project.reflash.backend.repository.*;
import com.project.reflash.backend.service.security.DatabaseUserDetailsService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.cors.*;
import java.util.Arrays;
import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfiguration {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        var contexts = new HttpSessionSecurityContextRepository();
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/api/**").authenticated()
                .anyRequest().permitAll());
        http.securityContext(context -> context.securityContextRepository(contexts));
        http.httpBasic(basic -> basic.securityContextRepository(contexts)
                .authenticationEntryPoint(new CustomBasicAuthenticationEntryPoint()));
        http.cors(Customizer.withDefaults());
        // Default session CSRF protection and response headers remain enabled.
        http.logout(logout -> logout.disable()); // Explicit POST controller invalidates the session.
        return http.build();
    }
    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${reflash.cors.origins}") String origins) {
        var config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.stream(origins.split(",")).map(String::trim).filter(s -> !s.isBlank()).toList());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Content-Type", "Authorization", "role", "X-CSRF-TOKEN"));
        config.setAllowCredentials(true);
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
    @Bean
    public UserDetailsService userDetailsService(StudentRepository students, TeacherRepository teachers, AdministratorRepository admins) {
        return new DatabaseUserDetailsService(students, teachers, admins);
    }
    @Bean
    public PasswordEncoder passwordEncoder() { return PasswordEncoderFactories.createDelegatingPasswordEncoder(); }
}
