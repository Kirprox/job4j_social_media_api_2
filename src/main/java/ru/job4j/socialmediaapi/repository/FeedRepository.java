package ru.job4j.socialmediaapi.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface FeedRepository extends Repository<PostEntity, UUID> {
    @Query(value = """
            SELECT p.*
            FROM subscriptions s
            JOIN posts p ON p.author_id = s.followed_id
            WHERE s.follower_id = :userId
              AND p.status = 'PUBLISHED'
            ORDER BY p.created_at DESC, p.id DESC
            LIMIT :limit OFFSET :offset
            """, nativeQuery = true)
    List<PostEntity> findFeed(
            @Param("userId") UUID userId,
            @Param("limit") int limit,
            @Param("offset") long offset
    );
}
