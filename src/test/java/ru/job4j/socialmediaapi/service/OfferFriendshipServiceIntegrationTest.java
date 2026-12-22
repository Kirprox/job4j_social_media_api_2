package ru.job4j.socialmediaapi.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.job4j.socialmediaapi.repository.SubscriptionRepository;
import ru.job4j.socialmediaapi.support.PostgreSqlIntegrationTest;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@SpringBootTest
class OfferFriendshipServiceIntegrationTest extends PostgreSqlIntegrationTest {
    @Autowired
    private OfferFriendshipService service;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private SubscriptionRepository subscriptionRepository;

    @Test
    @DisplayName("При ошибке создания подписки заявка откатывается и подписка не сохраняется")
    void whenSubscriptionCreationFailsThenRollBackOffer() {
        var fromUserId = UUID.randomUUID();
        var toUserId = UUID.randomUUID();
        var request = new OfferFriendshipService.CreateOfferFriendshipRequest(fromUserId, toUserId);
        var failure = new RuntimeException("Ошибка создания подписки");

        when(subscriptionRepository.create(
                any(UUID.class), eq(fromUserId), eq(toUserId), any(Instant.class)
        )).thenAnswer(invocation -> {
            assertThat(offerExists(fromUserId, toUserId)).isTrue();
            throw failure;
        });

        assertThatThrownBy(() -> service.createOfferFriendship(request))
                .isSameAs(failure);

        assertThat(offerExists(fromUserId, toUserId)).isFalse();
        assertThat(subscriptionExists(fromUserId, toUserId)).isFalse();
    }

    private boolean offerExists(UUID fromUserId, UUID toUserId) {
        return jdbcTemplate.queryForObject("""
                SELECT EXISTS (
                    SELECT 1 FROM offer_friendships
                    WHERE from_user_id = ? AND to_user_id = ?
                )
                """, Boolean.class, fromUserId, toUserId);
    }

    private boolean subscriptionExists(UUID followerId, UUID followedId) {
        return jdbcTemplate.queryForObject("""
                SELECT EXISTS (
                    SELECT 1 FROM subscriptions
                    WHERE follower_id = ? AND followed_id = ?
                )
                """, Boolean.class, followerId, followedId);
    }
}
