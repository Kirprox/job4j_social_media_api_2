package ru.job4j.socialmediaapi.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.liquibase.autoconfigure.LiquibaseAutoConfiguration;
import ru.job4j.socialmediaapi.domain.PostStatus;
import ru.job4j.socialmediaapi.support.PostgreSqlIntegrationTest;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ImportAutoConfiguration(LiquibaseAutoConfiguration.class)
class PostRepositoryTest
        extends PostgreSqlIntegrationTest {
    @Autowired
    private PostRepository repository;

    @Test
    @DisplayName("Публикация находится по id и статусу PUBLISHED")
    void when() {
        var id = UUID.randomUUID();
        var authorId = UUID.randomUUID();
        var title = "testTitle";
        var content = "content";
        var now = Instant.parse("2026-12-06T10:15:00Z");

        var expected = new PostEntity(
                null, authorId, title, content, PostStatus.PUBLISHED, now, now
        );
        repository.save(expected);
        var changed = new PostEntity(
                expected.getId(), authorId, title, content, PostStatus.DELETED, now, now
        );

        var stored = repository.findByIdAndStatus(expected.getId(), PostStatus.PUBLISHED);
        assertThat(stored).isPresent();
        repository.save(changed);
        var changedStored = repository.findByIdAndStatus(expected.getId(), PostStatus.PUBLISHED);
        assertThat(changedStored).isEmpty();
    }

}