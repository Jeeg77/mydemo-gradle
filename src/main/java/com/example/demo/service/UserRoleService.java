package com.example.demo.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import com.example.demo.repository.UserRoleRepository;

@Service
public class UserRoleService {

    private final UserRoleRepository repository;

    public UserRoleService(UserRoleRepository repository) {
        this.repository = repository;
    }

    public Optional<String> getRole(UUID userId) {
        return repository.findRoleByUserId(userId);
    }
}
