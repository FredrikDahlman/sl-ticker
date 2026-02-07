-- Add group_id to favorites (nullable - null means default group)
ALTER TABLE favorites ADD COLUMN group_id BIGINT;

ALTER TABLE favorites ADD CONSTRAINT fk_favorites_group
    FOREIGN KEY (group_id) REFERENCES groups(id) ON DELETE SET NULL;

CREATE INDEX idx_favorites_group_id ON favorites(group_id);
