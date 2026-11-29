package ru.job4j.socialmediaapi.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.job4j.socialmediaapi.service.OfferFriendshipService;
import ru.job4j.socialmediaapi.service.OfferFriendshipService.CreateOfferFriendshipRequest;
import ru.job4j.socialmediaapi.service.OfferFriendshipService.CreateOfferFriendshipResponse;

import java.util.UUID;

@RestController
@RequestMapping("/api/offer-friendships")
public class OfferFriendshipController {
    private final OfferFriendshipService service;

    public OfferFriendshipController(OfferFriendshipService service) {
        this.service = service;
    }

    @PostMapping("/create")
    public ResponseEntity<CreateOfferFriendshipResponse> create(@Valid @RequestBody CreateRequest request) {
        var serviceRequest = new CreateOfferFriendshipRequest(request.fromUserId(), request.toUserId());
        return service.createOfferFriendship(serviceRequest)
                .map(offer -> ResponseEntity.status(HttpStatus.CREATED).body(offer))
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

    public record CreateRequest(@NotNull UUID fromUserId, @NotNull UUID toUserId) { }
}
