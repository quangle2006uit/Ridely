CREATE TABLE access_token_recall (
                                     id          BIGINT GENERATED ALWAYS AS IDENTITY,
                                     user_id     BIGINT      NOT NULL,
                                     jti         VARCHAR(36) NOT NULL,
                                     expired_at  TIMESTAMPTZ NOT NULL,
                                     recalled_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                                     CONSTRAINT pk_access_token_recall PRIMARY KEY (id),
                                     CONSTRAINT fk_access_token_recall_user FOREIGN KEY (user_id) REFERENCES users (id),
                                     CONSTRAINT uq_access_token_recall_jti UNIQUE (jti)
);

CREATE INDEX idx_access_token_recall_expired_at ON access_token_recall (expired_at);
