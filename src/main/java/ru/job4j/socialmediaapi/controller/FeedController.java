package ru.job4j.socialmediaapi.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import ru.job4j.socialmedia.controller.api.FeedApi;
import ru.job4j.socialmedia.controller.dto.FeedResponse;
import ru.job4j.socialmediaapi.controller.presenter.PostPresenter;
import ru.job4j.socialmediaapi.repository.PostEntity;
import ru.job4j.socialmediaapi.service.CurrentUserProvider;
import ru.job4j.socialmediaapi.service.FeedService;

import java.util.List;

@RestController
@Profile("local")
public class FeedController implements FeedApi {
    private final FeedService feedService;
    private final CurrentUserProvider currentUserProvider;
    private final PostPresenter postPresenter;

    public FeedController(FeedService feedService, CurrentUserProvider currentUserProvider, PostPresenter postPresenter) {
        this.feedService = feedService;
        this.currentUserProvider = currentUserProvider;
        this.postPresenter = postPresenter;
    }

    @Override
    public ResponseEntity<FeedResponse> getFeed(Integer page, Integer size) {
        var feed = feedService.getFeed(
                currentUserProvider.currentUserId(), page, size);
        return ResponseEntity.ok(toResponse(feed, page, size));
    }

    private FeedResponse toResponse(List<PostEntity> posts, int page, int size) {
        return new FeedResponse()
                .items(posts.stream()
                        .map(postPresenter::present).toList())
                .page(page)
                .size(size);
    }
}
