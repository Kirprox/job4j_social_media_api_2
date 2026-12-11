package ru.job4j.socialmediaapi.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;
import ru.job4j.socialmedia.controller.api.PostsApi;
import ru.job4j.socialmedia.controller.dto.CreatePostRequest;
import ru.job4j.socialmedia.controller.dto.PostResponse;
import ru.job4j.socialmediaapi.repository.PostEntity;
import ru.job4j.socialmediaapi.service.CurrentUserProvider;
import ru.job4j.socialmediaapi.service.PostService;

import java.time.ZoneOffset;
import java.util.UUID;

@RestController
@Profile("local")
public class PostController implements PostsApi {
    private final PostService postService;
    private final CurrentUserProvider currentUserProvider;

    public PostController(CurrentUserProvider currentUserProvider, PostService postService) {
        this.currentUserProvider = currentUserProvider;
        this.postService = postService;
    }

    @Override
    public ResponseEntity<PostResponse> createPost(CreatePostRequest request) {
        var post = postService.createPost(
                currentUserProvider.currentUserId(), request.getTitle(), request.getContent());
        var location = UriComponentsBuilder.fromPath(PATH_GET_POST).buildAndExpand(post.getId()).toUri();
        return ResponseEntity.created(location).body(toResponse(post));
    }

    @Override
    public ResponseEntity<PostResponse> getPost(UUID postId) {
        var post = postService.getPublishedPost(postId);
        return ResponseEntity.ok(toResponse(post));
    }

    private PostResponse toResponse(PostEntity post) {
        return new PostResponse()
                .id(post.getId())
                .authorId(post.getAuthorId())
                .title(post.getTitle())
                .content(post.getContent())
                .status(PostResponse.StatusEnum.fromValue(post.getStatus().name()))
                .createdAt(post.getCreatedAt().atOffset(ZoneOffset.UTC));
    }
}
