package com.example.demo.controller;

import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.demo.service.UserRoleService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

@RestController
@RequestMapping("/api/test")
public class DatabaseTestController {

    private final JdbcTemplate jdbcTemplate;
    private final UserRoleService userRoleService;

    public DatabaseTestController(JdbcTemplate jdbcTemplate, UserRoleService userRoleService) {
        this.jdbcTemplate = jdbcTemplate;
        this.userRoleService = userRoleService;
    }

    @GetMapping("/postgres")
    public String testPostgres() {
        return jdbcTemplate.queryForObject(
                "SELECT current_database()",
                String.class);
    }

    @GetMapping("/my-role")
    public Optional<String> getMyRole(@AuthenticationPrincipal Jwt jwt) {

        UUID userId = UUID.fromString(jwt.getSubject());

        return userRoleService.getRole(userId);
    }
}
