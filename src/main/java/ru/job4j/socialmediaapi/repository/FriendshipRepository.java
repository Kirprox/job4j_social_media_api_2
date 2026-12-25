package ru.job4j.socialmediaapi.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface FriendshipRepository
        extends JpaRepository<FriendshipEntity, UUID> {

    @Query("""
            SELECT CASE WHEN f.firstUserId = :userId THEN f.secondUserId ELSE f.firstUserId END
            FROM FriendshipEntity f
            WHERE f.firstUserId = :userId OR f.secondUserId = :userId
            ORDER BY f.createdAt DESC, f.id DESC
            """)
    Slice<UUID> findFriendIds(@Param("userId") UUID userId, Pageable pageable);

    @Modifying
    @Query(value = """
            INSERT INTO friendships (
                id, from_user_id, to_user_id,request_id, created_at, updated_at
            )
            VALUES (:id, LEAST(:fromUserId,:toUserId), GREATEST(:fromUserId, :toUserId), :requestId, :now, :now)
            ON CONFLICT (from_user_id, to_user_id) DO NOTHING
            """, nativeQuery = true)
    int create(
            @Param("id") UUID id,
            @Param("fromUserId") UUID fromUserId,
            @Param("toUserId") UUID toUserId,
            @Param("requestId") UUID requestId,
            @Param("now") Instant now
    );
}
