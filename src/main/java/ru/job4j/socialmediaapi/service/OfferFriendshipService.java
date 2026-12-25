package ru.job4j.socialmediaapi.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.job4j.socialmediaapi.domain.OfferFriendshipStatus;
import ru.job4j.socialmediaapi.repository.FriendshipRepository;
import ru.job4j.socialmediaapi.repository.OfferFriendshipRepository;
import ru.job4j.socialmediaapi.repository.SubscriptionRepository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Service
public class OfferFriendshipService {
    private final OfferFriendshipRepository repository;
    private final SubscriptionRepository subscrRepository;
    private final FriendshipRepository friendshipRepository;

    public OfferFriendshipService(OfferFriendshipRepository repository, SubscriptionRepository subscrRepository, FriendshipRepository friendshipRepository) {
        this.repository = repository;
        this.subscrRepository = subscrRepository;
        this.friendshipRepository = friendshipRepository;
    }

    @Transactional
    public Optional<CreateOfferFriendshipResponse> createOfferFriendship(
            CreateOfferFriendshipRequest request) {
        var fromUserId = request.fromUserId();
        var toUserId = request.toUserId();
        if (fromUserId.equals(toUserId)) {
            throw new SelfFriendRequestException();
        }

        var id = UUID.randomUUID();
        var now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        if (repository.create(id, fromUserId, toUserId, now) == 0) {
            var existing = repository.findByFromUserIdAndToUserId(fromUserId, toUserId)
                    .orElseThrow();
            if (existing.getStatus() == OfferFriendshipStatus.REJECTED) {
                throw new OfferFriendshipAlreadyRejectedException();
            }
            return Optional.empty();
        }

        subscrRepository.create(id, fromUserId, toUserId, now);

        var stored = repository.findById(id).orElseThrow();
        return Optional.of(new CreateOfferFriendshipResponse(
                stored.getId(), stored.getFromUserId(), stored.getToUserId(),
                stored.getStatus(), stored.getCreatedAt()
        ));
    }

    @Transactional
    public void acceptOfferFriendship(UUID requestId, UUID actorId) {
        var offer = repository.findById(requestId)
                .orElseThrow(() -> new OfferFriendshipNotFoundException());
        if (!offer.getToUserId().equals(actorId)) {
            throw new FriendRequestActorMismatchException();
        }

        if (offer.getStatus() == OfferFriendshipStatus.REJECTED) {
            throw new OfferFriendshipAlreadyRejectedException();
        }

        if (offer.getStatus() == OfferFriendshipStatus.ACCEPTED) {
            throw new OfferFriendshipAlreadyAcceptedException();
        }
        var now = Instant.now();
        var directSubId = UUID.randomUUID();
        var reverseSubId = UUID.randomUUID();
        var friendshipId = UUID.randomUUID();
        offer.accept(now);
        subscrRepository.create(reverseSubId, offer.getToUserId(), offer.getFromUserId(), now);
        subscrRepository.create(directSubId, offer.getFromUserId(), offer.getToUserId(), now);
        friendshipRepository.create(friendshipId, offer.getFromUserId(), offer.getToUserId(), offer.getId(), now);
    }

    public record CreateOfferFriendshipRequest(UUID fromUserId, UUID toUserId) {
    }

    public record CreateOfferFriendshipResponse(
            UUID id, UUID fromUserId, UUID toUserId, OfferFriendshipStatus status, Instant createdAt
    ) {
    }

    public static class SelfFriendRequestException extends RuntimeException {
    }

    public static class OfferFriendshipAlreadyRejectedException extends RuntimeException {
    }

    public static class OfferFriendshipNotFoundException extends RuntimeException {
    }

    public static class FriendRequestActorMismatchException extends RuntimeException {
    }

    public static class OfferFriendshipAlreadyAcceptedException extends RuntimeException {
    }
}
