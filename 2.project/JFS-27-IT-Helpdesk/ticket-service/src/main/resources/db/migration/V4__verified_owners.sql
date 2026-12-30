-- Pre-authentication display names are not proof of ownership.
ALTER TABLE ticket ADD COLUMN owner_username VARCHAR(80);

CREATE TABLE kb_author_account (
    username VARCHAR(80) PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    FOREIGN KEY (user_id) REFERENCES app_user(user_id)
);
