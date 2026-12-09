--liquibase formatted sql

--changeset student:009
CREATE INDEX idx_posts_feed
    ON posts (author_id, created_at DESC, id DESC);

--rollback DROP INDEX idx_posts_feed;