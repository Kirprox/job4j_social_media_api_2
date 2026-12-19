package ru.job4j.socialmediaapi.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import ru.job4j.socialmedia.controller.api.FriendshipApi;
import ru.job4j.socialmedia.controller.dto.CreateOfferFriendship201Response;
import ru.job4j.socialmedia.controller.dto.CreateOfferFriendshipRequest;
import ru.job4j.socialmediaapi.controller.presenter.OfferFriendshipPresenter;
import ru.job4j.socialmediaapi.service.OfferFriendshipService;

@RestController
public class OfferFriendshipController implements FriendshipApi {
    private final OfferFriendshipService service;
    private final OfferFriendshipPresenter offerFriendshipPresenter;

    public OfferFriendshipController(OfferFriendshipService service,
                                     OfferFriendshipPresenter offerFriendshipPresenter) {
        this.service = service;
        this.offerFriendshipPresenter = offerFriendshipPresenter;
    }

    @Override
    public ResponseEntity<CreateOfferFriendship201Response> createOfferFriendship(
            CreateOfferFriendshipRequest request) {
        var serviceRequest = new OfferFriendshipService.CreateOfferFriendshipRequest(
                request.getFromUserId(), request.getToUserId());

        return service.createOfferFriendship(serviceRequest)
                .map(offerFriendshipPresenter::present)
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}
