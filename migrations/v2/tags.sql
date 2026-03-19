CREATE TABLE IF NOT EXISTS tags
(
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);
CREATE TABLE IF NOT EXISTS link_tags
(
    link_id BIGINT NOT NULL REFERENCES links (id) ON DELETE CASCADE,
    tag_id  BIGINT NOT NULL REFERENCES tags (id) ON DELETE CASCADE,
    PRIMARY KEY (link_id, tag_id)
);
CREATE INDEX idx_link_tags_link_id ON link_tags (link_id);
CREATE INDEX idx_link_tags_tag_id ON link_tags (tag_id);
