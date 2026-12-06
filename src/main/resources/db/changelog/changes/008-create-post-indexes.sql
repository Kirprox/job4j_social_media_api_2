--liquibase formatted sql

--changeset student:008
CREATE INDEX idx_post
    ON posts (author_id, created_at DESC);

--rollback DROP INDEX idx_post;