package ru.job4j.socialmediaapi.service;

import org.springframework.stereotype.Service;
import ru.job4j.socialmediaapi.domain.PostStatus;
import ru.job4j.socialmediaapi.repository.PostEntity;
import ru.job4j.socialmediaapi.repository.PostRepository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class PostService {
    private final PostRepository repository;

    public PostService(PostRepository repository) {
        this.repository = repository;
    }

    public PostEntity createPost(UUID authorId, String title, String content) {
        var now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        PostEntity entity = new PostEntity(null, authorId, title, content, PostStatus.PUBLISHED, now, now);
        return repository.save(entity);
    }

    public PostEntity getPublishedPost(UUID postId) {
        return repository.findByIdAndStatus(postId, PostStatus.PUBLISHED)
                .orElseThrow(PostNotFoundException::new);
    }

    public static class PostNotFoundException extends RuntimeException {
    }
}
