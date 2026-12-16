package com.project.reflash.backend.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class PublicController {
    private final JdbcTemplate jdbc;
    private final boolean demo;
    private final String apiKey;
    private final String storageUrl;
    private final String storageKey;
    public PublicController(JdbcTemplate jdbc, @Value("${reflash.demo.enabled}") boolean demo,
            @Value("${gemini.api.key}") String apiKey, @Value("${supabase.url}") String storageUrl,
            @Value("${supabase.service-key}") String storageKey) {
        this.jdbc=jdbc; this.demo=demo; this.apiKey=apiKey; this.storageUrl=storageUrl; this.storageKey=storageKey;
    }
    @GetMapping("/health")
    public Map<String, String> health() {
        jdbc.queryForObject("SELECT 1", Integer.class);
        return Map.of("status", "UP");
    }
    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("token", token.getToken(), "headerName", token.getHeaderName());
    }
    @GetMapping("/config")
    public Map<String, Object> config() {
        return Map.of("demo", demo, "aiEnabled", !apiKey.isBlank(),
                "uploadsEnabled", !storageUrl.isBlank() && !storageKey.isBlank());
    }
}
