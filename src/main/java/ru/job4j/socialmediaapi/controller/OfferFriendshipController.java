package ru.job4j.socialmediaapi.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import ru.job4j.socialmedia.controller.api.FriendshipApi;
import ru.job4j.socialmedia.controller.dto.CreateOfferFriendship201Response;
import ru.job4j.socialmedia.controller.dto.CreateOfferFriendshipRequest;
import ru.job4j.socialmediaapi.service.OfferFriendshipService;

import java.time.ZoneOffset;

@RestController
public class OfferFriendshipController implements FriendshipApi {
    private final OfferFriendshipService service;

    public OfferFriendshipController(OfferFriendshipService service) {
        this.service = service;
    }

    @Override
    public ResponseEntity<CreateOfferFriendship201Response> createOfferFriendship(
            CreateOfferFriendshipRequest request) {
        var serviceRequest = new OfferFriendshipService.CreateOfferFriendshipRequest(
                request.getFromUserId(), request.getToUserId());

        return service.createOfferFriendship(serviceRequest)
                .map(created -> new CreateOfferFriendship201Response()
                        .id(created.id())
                        .fromUserId(created.fromUserId())
                        .toUserId(created.toUserId())
                        .status(CreateOfferFriendship201Response.StatusEnum
                                .fromValue(created.status().name()))
                        .createdAt(created.createdAt().atOffset(ZoneOffset.UTC)))
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @ExceptionHandler(OfferFriendshipService.SelfFriendRequestException.class)
    ProblemDetail handleSelfRequest() {
        var problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, "Нельзя отправить предложение дружбы самому себе."
        );
        problem.setProperty("code", "SELF_FRIEND_REQUEST");
        return problem;
    }

    @ExceptionHandler(OfferFriendshipService.OfferFriendshipAlreadyRejectedException.class)
    ProblemDetail handleRejectedRequest() {
        var problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, "Предложение дружбы уже отклонено."
        );
        problem.setProperty("code", "FRIEND_REQUEST_REJECTED");
        return problem;
    }
}
