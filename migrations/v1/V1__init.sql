CREATE TABLE chats
(
    id BIGINT PRIMARY KEY
);

CREATE TABLE links
(
    id  BIGSERIAL PRIMARY KEY,
    url TEXT UNIQUE NOT NULL
);

CREATE TABLE chat_link
(
    chat_id BIGINT REFERENCES chats (id),
    link_id BIGINT REFERENCES links (id),
    PRIMARY KEY (chat_id, link_id)
);
