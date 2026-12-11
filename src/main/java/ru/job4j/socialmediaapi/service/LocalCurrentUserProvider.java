package ru.job4j.socialmediaapi.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Profile("local")
public class LocalCurrentUserProvider implements CurrentUserProvider {
    private final UUID userId;

    public LocalCurrentUserProvider(@Value("${app.local.user-id}") UUID userId) {
        this.userId = userId;
    }

    @Override
    public UUID currentUserId() {
        return userId;
    }
}
