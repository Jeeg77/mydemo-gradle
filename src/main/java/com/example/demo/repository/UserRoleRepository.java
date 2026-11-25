package com.example.demo.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;
import java.util.Optional;

@Repository
public class UserRoleRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserRoleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<String> findRoleByUserId(UUID userId) {

        List<String> roles = jdbcTemplate.query(
                """
                        SELECT role
                        FROM public.user_roles
                        WHERE user_id = ?
                        """,
                (rs, rowNum) -> rs.getString("role"),
                userId);

        return roles.stream().findFirst();
    }

    public void insertUserRole(UUID userId, String role) {
        jdbcTemplate.update(
                """
                        INSERT INTO public.user_roles (user_id, role)
                        VALUES (?, ?)
                        """,
                userId,
                role);
    }

}
