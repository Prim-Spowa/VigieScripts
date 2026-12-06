CREATE TABLE site (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(120) NOT NULL,
    base_url    VARCHAR(500) NOT NULL UNIQUE,
    pages       TEXT NOT NULL,
    created_at  TIMESTAMP NOT NULL
);

CREATE TABLE known_script (
    id            BIGSERIAL PRIMARY KEY,
    site_id       BIGINT NOT NULL REFERENCES site(id) ON DELETE CASCADE,
    script_key    VARCHAR(1000) NOT NULL,
    domain        VARCHAR(255) NOT NULL,
    third_party   BOOLEAN NOT NULL,
    content_hash  VARCHAR(64) NOT NULL,
    first_seen    TIMESTAMP NOT NULL,
    last_seen     TIMESTAMP NOT NULL,
    UNIQUE (site_id, script_key)
);

CREATE TABLE scan (
    id            BIGSERIAL PRIMARY KEY,
    site_id       BIGINT NOT NULL REFERENCES site(id) ON DELETE CASCADE,
    started_at    TIMESTAMP NOT NULL,
    page_count    INT NOT NULL,
    script_count  INT NOT NULL,
    error_count   INT NOT NULL
);

CREATE TABLE alert (
    id            BIGSERIAL PRIMARY KEY,
    site_id       BIGINT NOT NULL REFERENCES site(id) ON DELETE CASCADE,
    type          VARCHAR(30) NOT NULL,
    script_key    VARCHAR(1000) NOT NULL,
    message       VARCHAR(1000) NOT NULL,
    created_at    TIMESTAMP NOT NULL,
    acknowledged  BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE INDEX idx_alert_site ON alert(site_id, created_at);
