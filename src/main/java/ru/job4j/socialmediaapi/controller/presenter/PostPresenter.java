package ru.job4j.socialmediaapi.controller.presenter;

import org.springframework.stereotype.Component;
import ru.job4j.socialmedia.controller.dto.PostResponse;
import ru.job4j.socialmediaapi.repository.PostEntity;

import java.time.ZoneOffset;

@Component
public class PostPresenter {
    public PostResponse present(PostEntity post) {
        return new PostResponse()
                .id(post.getId())
                .authorId(post.getAuthorId())
                .title(post.getTitle())
                .content(post.getContent())
                .status(PostResponse.StatusEnum.fromValue(post.getStatus().name()))
                .createdAt(post.getCreatedAt().atOffset(ZoneOffset.UTC));
    }
}