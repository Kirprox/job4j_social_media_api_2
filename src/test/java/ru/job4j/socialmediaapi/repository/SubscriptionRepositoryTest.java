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

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ImportAutoConfiguration(LiquibaseAutoConfiguration.class)
class SubscriptionRepositoryTest extends PostgreSqlIntegrationTest {

    @Autowired
    SubscriptionRepository repository;

    @Test
    @DisplayName("Список подписчиков соблюдает направление связи")
    void whenFindingFollowersThenReturnsUsersWhoFollowTarget() {
        var id = UUID.randomUUID();
        var firstUser = UUID.randomUUID();
        var secondUser = UUID.randomUUID();
        var now = Instant.parse("2026-09-22T10:15:00Z");
            repository.create(id, firstUser, secondUser, now);

        Pageable pageable = PageRequest.of(0, 1);
        var stored = repository
                .findByFollowedIdOrderByCreatedAtDescIdDesc(secondUser, pageable);

        var storedRev = repository
                .findByFollowedIdOrderByCreatedAtDescIdDesc(firstUser, pageable);

        assertEquals(1, stored.getNumberOfElements());
        assertEquals(firstUser, stored.getContent().getFirst().getFollowerId());
        assertEquals(0, storedRev.getNumberOfElements());
    }
}