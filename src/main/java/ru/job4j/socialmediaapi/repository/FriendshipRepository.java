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
            select case when f.firstUserId = :userId then f.secondUserId else f.firstUserId end
            from FriendshipEntity f
            where f.firstUserId = :userId or f.secondUserId = :userId
            order by f.createdAt desc, f.id desc
            """)
    Slice<UUID> findFriendIds(@Param("userId") UUID userId, Pageable pageable);

    @Modifying
    @Query(value = """
            INSERT INTO friendships (
                id, from_user_id, to_user_id, created_at, updated_at
            )
            VALUES (:id, :fromUserId, :toUserId, :now, :now)
            ON CONFLICT (from_user_id, to_user_id) DO NOTHING
            """, nativeQuery = true)
    int create(
            @Param("id") UUID id,
            @Param("fromUserId") UUID fromUserId,
            @Param("toUserId") UUID toUserId,
            @Param("now") Instant now
    );
}
