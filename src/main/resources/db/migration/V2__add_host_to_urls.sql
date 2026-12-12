ALTER TABLE urls ADD COLUMN host VARCHAR(255);

UPDATE urls
SET host = regexp_replace(
        lower(substring(real_url from '^https?://([^/:?#]+)')),
        '^www\.', '');

ALTER TABLE urls ALTER COLUMN host SET NOT NULL;

CREATE INDEX idx_urls_user_host ON urls(user_id, host);