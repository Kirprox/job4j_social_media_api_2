package ru.job4j.socialmediaapi.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import ru.job4j.socialmediaapi.domain.PostStatus;
import ru.job4j.socialmediaapi.repository.PostEntity;
import ru.job4j.socialmediaapi.repository.PostRepository;
import ru.job4j.socialmediaapi.support.PostgreSqlIntegrationTest;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.local.user-id=" + PostControllerTest.AUTHOR_ID)
@AutoConfigureMockMvc
@ActiveProfiles("local")
class PostControllerTest extends PostgreSqlIntegrationTest {
    static final String AUTHOR_ID = "4d497d34-4d97-4ce9-be43-970309bfde62";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PostRepository postRepository;

    @Test
    void createsPostAndReadsItFromLocation() throws Exception {
        var title = "a".repeat(200);
        var text = "b".repeat(5000);
        var created = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"%s","content":"%s"}
                                """.formatted(title, text)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.authorId").value(AUTHOR_ID))
                .andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.content").value(text))
                .andExpect(jsonPath("$.status").value("PUBLISHED"))
                .andReturn().getResponse();

        String id = JsonPath.read(created.getContentAsString(), "$.id");
        var location = created.getHeader(HttpHeaders.LOCATION);
        assertThat(location).isEqualTo("/api/posts/" + id);

        mockMvc.perform(get(URI.create(location)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.authorId").value(AUTHOR_ID))
                .andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.content").value(text))
                .andExpect(jsonPath("$.status").value("PUBLISHED"));
    }

    @Test
    void returnsPostNotFoundForDeletedPost() throws Exception {
        var now = Instant.now();
        var deleted = postRepository.save(new PostEntity(
                null, UUID.fromString(AUTHOR_ID), "title", "content", PostStatus.DELETED, now, now));

        mockMvc.perform(get("/api/posts/{postId}", deleted.getId()))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("POST_NOT_FOUND"));
    }
}
