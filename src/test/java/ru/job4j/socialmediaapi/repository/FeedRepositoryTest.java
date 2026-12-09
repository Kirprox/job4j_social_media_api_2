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
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ImportAutoConfiguration(LiquibaseAutoConfiguration.class)
class FeedRepositoryTest extends PostgreSqlIntegrationTest {
    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    FeedRepository feedRepository;

    @Test
    @DisplayName("В ленту входят только опубликованные посты авторов,"
            + " на которых подписан читатель")
    void whenFindingFeedThenReturnsOnlyPublishedPostsFromFollowedAuthors() {
        var id = UUID.randomUUID();
        var firstUser = UUID.randomUUID();
        var secondUser = UUID.randomUUID();
        var title = "testTilte";
        var content = "testContent";
        var now = Instant.parse("2026-12-09T10:15:00Z");
        subscriptionRepository.create(id, firstUser, secondUser, now);

        PostEntity postEntity = new PostEntity(
                null, secondUser, title, content, PostStatus.PUBLISHED, now, now);
        PostEntity postEntity2 = new PostEntity(
                null, secondUser, title, content + "2", PostStatus.PUBLISHED, now, now);
        PostEntity postEntity3 = new PostEntity(
                null, secondUser, title, content + "3", PostStatus.DELETED, now, now);
        PostEntity postEntity4 = new PostEntity(
                null, firstUser, title, content + "4", PostStatus.PUBLISHED, now, now);

        postRepository.save(postEntity);
        postRepository.save(postEntity2);
        postRepository.save(postEntity3);
        postRepository.save(postEntity4);

        List<PostEntity> stored = feedRepository.findFeed(firstUser, 10, 0);
        var firstId = postEntity.getId().toString();
        var secondId = postEntity2.getId().toString();
        var expected = List.of(postEntity, postEntity2);
        if (firstId.compareTo(secondId) < 0) {
            expected = List.of(postEntity2, postEntity);
        }
        assertThat(stored).containsExactlyElementsOf(expected);
    }
}