package ru.job4j.socialmediaapi.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface SubscriptionRepository
        extends JpaRepository<SubscriptionEntity, UUID> {
    Slice<SubscriptionEntity> findByFollowedIdOrderByCreatedAtDescIdDesc(
            UUID followedId, Pageable pageable);

    Slice<SubscriptionEntity> findByFollowerIdOrderByCreatedAtDescIdDesc(
            UUID followerId, Pageable pageable);

    @Modifying
    @Query(value = """
            INSERT INTO subscriptions (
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
