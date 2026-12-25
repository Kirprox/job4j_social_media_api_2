package ru.job4j.socialmediaapi.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import ru.job4j.socialmediaapi.domain.OfferFriendshipStatus;
import ru.job4j.socialmediaapi.repository.FriendshipRepository;
import ru.job4j.socialmediaapi.repository.OfferFriendshipRepository;
import ru.job4j.socialmediaapi.repository.SubscriptionRepository;
import ru.job4j.socialmediaapi.support.PostgreSqlIntegrationTest;

import static org.assertj.core.api.Assertions.assertThat;


import java.util.UUID;

@SpringBootTest
public class AcceptOfferFriendshipIntegrationTest extends PostgreSqlIntegrationTest {
    @Autowired
    private OfferFriendshipService offerFriendshipService;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private OfferFriendshipRepository offerFriendshipRepository;

    @Autowired
    private FriendshipRepository friendshipRepository;

    @Test
    void whenAcceptOfferFriendshipThenSuccess() {
        var firstUserId = UUID.randomUUID();
        var secondUserId = UUID.randomUUID();
        var request = new OfferFriendshipService.CreateOfferFriendshipRequest(firstUserId, secondUserId);
        var offerFriendship = offerFriendshipService.createOfferFriendship(request);
        var requestId = offerFriendship.orElseThrow().id();
        Pageable pageable = PageRequest.of(0, 2);
        var subscriptionBefore = subscriptionRepository.findByFollowerIdOrderByCreatedAtDescIdDesc(firstUserId, pageable);
        var subscriptionIdBefore = subscriptionBefore.getContent().getFirst().getId();

        offerFriendshipService.acceptOfferFriendship(requestId, secondUserId);
        var subscriptionAfter = subscriptionRepository.findByFollowerIdOrderByCreatedAtDescIdDesc(firstUserId, pageable);
        var subscriptionIdAfter = subscriptionAfter.getContent().getFirst().getId();
        var storedOfferFriendship = offerFriendshipRepository
                .findByFromUserIdAndToUserId(firstUserId, secondUserId);

        assertThat(storedOfferFriendship.orElseThrow().getStatus()).isEqualTo(OfferFriendshipStatus.ACCEPTED);
        assertThat(subscriptionIdBefore).isEqualTo(subscriptionIdAfter);
        assertThat(subscriptionRepository
                .existsByFollowerIdAndFollowedId(secondUserId, firstUserId))
                .isTrue();
        assertThat(subscriptionRepository
                .existsByFollowerIdAndFollowedId(firstUserId, secondUserId))
                .isTrue();
        var friend = friendshipRepository.findFriendIds(firstUserId, pageable);
        assertThat(friend.getNumberOfElements()).isEqualTo(1);
        assertThat(friend.getContent().getFirst()).isEqualTo(secondUserId);

    }
}
