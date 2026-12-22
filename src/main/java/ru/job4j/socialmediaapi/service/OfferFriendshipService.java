package ru.job4j.socialmediaapi.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.job4j.socialmediaapi.domain.OfferFriendshipStatus;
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

    public OfferFriendshipService(OfferFriendshipRepository repository, SubscriptionRepository subscrRepository) {
        this.repository = repository;
        this.subscrRepository = subscrRepository;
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
}
