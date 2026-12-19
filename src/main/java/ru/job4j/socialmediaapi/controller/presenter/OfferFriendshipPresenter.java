package ru.job4j.socialmediaapi.controller.presenter;

import org.springframework.stereotype.Component;
import ru.job4j.socialmedia.controller.dto.CreateOfferFriendship201Response;
import ru.job4j.socialmediaapi.service.OfferFriendshipService;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Component
public class OfferFriendshipPresenter {
    public CreateOfferFriendship201Response present(
            OfferFriendshipService.CreateOfferFriendshipResponse source) {
        return new CreateOfferFriendship201Response()
                .id(source.id())
                .fromUserId(source.fromUserId())
                .toUserId(source.toUserId())
                .status(CreateOfferFriendship201Response.StatusEnum.fromValue(source.status().name()))
                .createdAt(toOffsetDateTime(source.createdAt()));
    }

    private OffsetDateTime toOffsetDateTime(Instant value) {
        return value.atOffset(ZoneOffset.UTC);
    }
}
