package ru.job4j.socialmediaapi.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.liquibase.autoconfigure.LiquibaseAutoConfiguration;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import ru.job4j.socialmediaapi.support.PostgreSqlIntegrationTest;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ImportAutoConfiguration(LiquibaseAutoConfiguration.class)
class FriendshipRepositoryTest extends PostgreSqlIntegrationTest {
    @Autowired
    private FriendshipRepository repository;

    @Autowired
    private OfferFriendshipRepository offerFriendshipRepository;

    @Test
    @DisplayName("Друг находится с любой стороны канонической пары")
    void whenFindingFriendsThenReturnsOtherUserFromEitherSide() {
        var id = UUID.randomUUID();
        var offerId = UUID.randomUUID();
        var firstUser = UUID.fromString("00000000-0000-0000-0000-000000000001");
        var secondUser = UUID.fromString("00000000-0000-0000-0000-000000000002");
        var now = Instant.parse("2026-09-22T10:15:00Z");
        offerFriendshipRepository.create(offerId, firstUser, secondUser, now);
        repository.create(id, secondUser, firstUser, offerId, now);

        Pageable pageable = PageRequest.of(0, 5);
        var stored = repository.findFriendIds(firstUser, pageable);
        var storedRev = repository.findFriendIds(secondUser, pageable);

        assertThat(stored.getNumberOfElements()).isEqualTo(1);
        assertThat(stored.getContent().getFirst()).isEqualTo(secondUser);

        assertThat(storedRev.getNumberOfElements()).isEqualTo(1);
        assertThat(storedRev.getContent().getFirst()).isEqualTo(firstUser);
    }
}