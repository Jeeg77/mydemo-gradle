package com.example.demo.config;

import com.example.demo.service.UserRoleService;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.stereotype.Component;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Component
public class SupabaseJwtAuthenticationConverter {

    private final UserRoleService userRoleService;

    public SupabaseJwtAuthenticationConverter(UserRoleService userRoleService) {
        this.userRoleService = userRoleService;
    }

    public JwtAuthenticationConverter create() {

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {

            UUID userId = UUID.fromString(jwt.getSubject());

            return userRoleService.getRole(userId)
                    .<Collection<GrantedAuthority>>map(role -> List.of(
                            new SimpleGrantedAuthority("ROLE_" + role)))
                    .orElseGet(List::of);
        });

        return converter;
    }
}