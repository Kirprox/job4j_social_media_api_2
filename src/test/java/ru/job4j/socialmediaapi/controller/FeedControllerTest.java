package ru.job4j.socialmediaapi.controller;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import ru.job4j.socialmediaapi.domain.PostStatus;
import ru.job4j.socialmediaapi.repository.PostEntity;
import ru.job4j.socialmediaapi.repository.PostRepository;
import ru.job4j.socialmediaapi.repository.SubscriptionRepository;
import ru.job4j.socialmediaapi.support.PostgreSqlIntegrationTest;

import java.time.Instant;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "app.local.user-id=" + FeedControllerTest.READER_ID)
@AutoConfigureMockMvc
@ActiveProfiles("local")
class FeedControllerTest extends PostgreSqlIntegrationTest {
    static final String READER_ID = "4d497d34-4d97-4ce9-be43-970309bfde62";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Test
    @Transactional
    void whenReaderRequestsFeedThenReturnsPublishedPostFromFollowedAuthor() throws Exception {
        var subscriberId = UUID.fromString(READER_ID);
        var subscribedId = UUID.randomUUID();
        var subscriptionId = UUID.randomUUID();
        var now = Instant.parse("2026-12-09T10:15:00Z");
        var title = "testTitle";
        var content = "testContent";
        var page = 0;
        var size = 5;

        subscriptionRepository.create(
                subscriptionId, subscriberId, subscribedId, now);
        PostEntity postEntity = new PostEntity(
                null, subscribedId, title, content, PostStatus.PUBLISHED, now, now);
        postRepository.save(postEntity);
        mockMvc.perform(get("/api/feed")
                .param("page", String.valueOf(page))
                .param("size", String.valueOf(size)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(page))
                .andExpect(jsonPath("$.size").value(size))
                .andExpect(jsonPath("$.items[0].title").value(title))
                .andExpect(jsonPath("$.items[0].content").value(content))
                .andExpect(jsonPath("$.items[0].id").value(postEntity.getId().toString()))
                .andExpect(jsonPath("$.items[0].authorId").value(subscribedId.toString()))
                .andExpect(jsonPath("$.items[0].status").value("PUBLISHED"))
                .andExpect(jsonPath("$.items[0].createdAt").value(now.toString()));
    }
}