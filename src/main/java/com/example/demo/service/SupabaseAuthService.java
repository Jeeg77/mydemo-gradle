package com.example.demo.service;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import com.example.demo.dto.AuthRequest;
import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.AuthUser;
import com.example.demo.dto.RefreshTokenRequest;
import com.example.demo.repository.UserRoleRepository;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

@Service
public class SupabaseAuthService {

    private final RestClient restClient;
    private final UserRoleRepository userRoleRepository;

    public SupabaseAuthService(@Qualifier("supabaseRestClient") RestClient supabaseRestClient,
            UserRoleRepository userRoleRepository) {
        this.restClient = supabaseRestClient;
        this.userRoleRepository = userRoleRepository;
    }

    public String checkHealth() {

        return restClient.get()
                .uri("/auth/v1/health")
                .retrieve()
                .body(String.class);
    }

    public AuthUser register(AuthRequest request) {

        AuthUser user = restClient.post()
                .uri("/auth/v1/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(AuthUser.class);

        if (user == null) {
            throw new IllegalStateException(
                    "Supabase non ha restituito i dati dell'utente");
        }

        userRoleRepository.insertUserRole(
                UUID.fromString(user.id()),
                "USER");

        return user;
    }

    public AuthResponse login(AuthRequest request) {

        return restClient.post()
                .uri("/auth/v1/token?grant_type=password")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(AuthResponse.class);
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        return restClient.post()
                .uri("/auth/v1/token?grant_type=refresh_token")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(AuthResponse.class);
    }

    public void logout(String accessToken) {
        restClient.post()
                .uri("/auth/v1/logout")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .toBodilessEntity();
    }
}
