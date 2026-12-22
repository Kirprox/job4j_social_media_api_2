package ru.job4j.socialmediaapi.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import ru.job4j.socialmediaapi.domain.OfferFriendshipStatus;
import ru.job4j.socialmediaapi.repository.OfferFriendshipRepository;
import ru.job4j.socialmediaapi.repository.SubscriptionRepository;
import ru.job4j.socialmediaapi.support.PostgreSqlIntegrationTest;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OfferFriendshipControllerIntegrationTest extends PostgreSqlIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @Autowired
    private OfferFriendshipRepository repository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Test
    @DisplayName("Создание возвращает 201, а повтор возвращает 204 и сохраняет исходную заявку")
    void whenCreateAndRepeatThenKeepOriginalPendingOffer() throws Exception {
        var fromUserId = UUID.randomUUID();
        var toUserId = UUID.randomUUID();

        var response = createOffer(fromUserId, toUserId).andExpect(status().isCreated());
        var created = repository.findByFromUserIdAndToUserId(fromUserId, toUserId).orElseThrow();
        assertThat(created.getStatus()).isEqualTo(OfferFriendshipStatus.PENDING);
        assertThat(subscriptionRepository.existsByFollowerIdAndFollowedId(fromUserId, toUserId)).isTrue();
        response.andExpect(jsonPath("$.id").value(created.getId().toString()))
                .andExpect(jsonPath("$.fromUserId").value(fromUserId.toString()))
                .andExpect(jsonPath("$.toUserId").value(toUserId.toString()))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(result -> {
                    String createdAt = JsonPath.read(
                            result.getResponse().getContentAsString(), "$.createdAt");
                    assertThat(Instant.parse(createdAt)).isEqualTo(created.getCreatedAt());
                });

        createOffer(fromUserId, toUserId)
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        var afterRepeat = repository.findByFromUserIdAndToUserId(fromUserId, toUserId).orElseThrow();
        assertThat(afterRepeat).usingRecursiveComparison().isEqualTo(created);
    }

    @Test
    @DisplayName("Создание без to_user_id возвращает 400")
    void whenCreateWithoutToUserthenReturnBadRequest() throws Exception {
        var userId = UUID.randomUUID();
        var request = post("/api/offer-friendships/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fromUserId": "%s"}
                        """.formatted(userId));
        mockMvc.perform(request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.violations[0].field").value("toUserId"));
    }

    @Test
    @DisplayName("отправка некорректного JSON возвращает 400")
    void whenSendBrakeJsonThenReturnBadRequest() throws Exception {
        var request = post("/api/offer-friendships/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fromUserId":}
                        """);
        mockMvc.perform(request)
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("MALFORMED_JSON"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Заявка самому себе возвращает 409 и не сохраняется")
    void whenCreateOfferToSelfThenRejectWithoutSaving() throws Exception {
        var userId = UUID.randomUUID();

        createOffer(userId, userId)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SELF_FRIEND_REQUEST"));

        assertThat(repository.findByFromUserIdAndToUserId(userId, userId)).isEmpty();
    }

    @Test
    @DisplayName("Отправка предложения дружбы после отклонения возвращает 409")
    void whenSendingOfferAfterRejectionThenReturnConflict() throws Exception {
        var fromUserId = UUID.randomUUID();
        var toUserId = UUID.randomUUID();

        createOffer(fromUserId, toUserId)
                .andExpect(status().isCreated());

        int updatedRows = jdbcTemplate.update("""
                UPDATE offer_friendships
                SET status = 'REJECTED'
                WHERE from_user_id = ? AND to_user_id = ?
                """, fromUserId, toUserId);
        assertThat(updatedRows).isEqualTo(1);

        createOffer(fromUserId, toUserId)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("FRIEND_REQUEST_REJECTED"));

        var stored = repository.findByFromUserIdAndToUserId(fromUserId, toUserId)
                .orElseThrow();
        assertThat(stored.getStatus()).isEqualTo(OfferFriendshipStatus.REJECTED);
    }

    private ResultActions createOffer(UUID fromUserId, UUID toUserId) throws Exception {
        return mockMvc.perform(post("/api/offer-friendships/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fromUserId": "%s", "toUserId": "%s"}
                        """.formatted(fromUserId, toUserId)));
    }
}
