package ru.job4j.socialmediaapi.service;

import org.springframework.stereotype.Service;
import ru.job4j.socialmediaapi.repository.FeedRepository;
import ru.job4j.socialmediaapi.repository.PostEntity;

import java.util.List;
import java.util.UUID;

@Service
public class FeedService {
    private final FeedRepository repository;

    public FeedService(FeedRepository repository) {
        this.repository = repository;
    }

    public List<PostEntity> getFeed(UUID userId, int page, int size) {
        int limit = size;
        long offset = (long) page * size;
        return repository.findFeed(userId, limit, offset);
    }
}
