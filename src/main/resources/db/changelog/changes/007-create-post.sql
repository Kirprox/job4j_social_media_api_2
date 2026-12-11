--liquibase formatted sql

--changeset student:007
CREATE TABLE posts
(
    id         UUID PRIMARY KEY,
    author_id  UUID         NOT NULL,
    title      VARCHAR(200)  NOT NULL,
    content    VARCHAR(5000) NOT NULL,
    status     VARCHAR(16)  NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL,
    updated_at TIMESTAMPTZ  NOT NULL,
    CONSTRAINT chk_posts_status
        CHECK (status IN ('PUBLISHED','DELETED'))
);

--rollback DROP TABLE posts;