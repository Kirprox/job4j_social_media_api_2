package ru.job4j.socialmediaapi.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;
import ru.job4j.socialmedia.controller.api.PostsApi;
import ru.job4j.socialmedia.controller.dto.CreatePostRequest;
import ru.job4j.socialmedia.controller.dto.PostResponse;
import ru.job4j.socialmediaapi.controller.presenter.PostPresenter;
import ru.job4j.socialmediaapi.service.CurrentUserProvider;
import ru.job4j.socialmediaapi.service.PostService;

import java.util.UUID;

@RestController
@Profile("local")
public class PostController implements PostsApi {
    private final PostService postService;
    private final CurrentUserProvider currentUserProvider;
    private final PostPresenter postPresenter;

    public PostController(CurrentUserProvider currentUserProvider,
                          PostService postService, PostPresenter postPresenter) {
        this.currentUserProvider = currentUserProvider;
        this.postService = postService;
        this.postPresenter = postPresenter;
    }

    @Override
    public ResponseEntity<PostResponse> createPost(CreatePostRequest request) {
        var post = postService.createPost(
                currentUserProvider.currentUserId(), request.getTitle(), request.getContent());
        var location = UriComponentsBuilder.fromPath(PATH_GET_POST).buildAndExpand(post.getId()).toUri();
        return ResponseEntity.created(location).body(postPresenter.present(post));
    }

    @Override
    public ResponseEntity<PostResponse> getPost(UUID postId) {
        var post = postService.getPublishedPost(postId);
        return ResponseEntity.ok(postPresenter.present(post));
    }
}
