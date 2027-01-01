CREATE TABLE roles (
                       id   INT GENERATED ALWAYS AS IDENTITY,
                       name VARCHAR(50) NOT NULL,
                       CONSTRAINT pk_roles PRIMARY KEY (id),
                       CONSTRAINT uq_roles_name UNIQUE (name)
);

CREATE TABLE users (
                       id           BIGINT GENERATED ALWAYS AS IDENTITY,
                       role_id      INT          NOT NULL,
                       username     VARCHAR(50)  NOT NULL,
                       password     VARCHAR(255) NOT NULL,
                       phone_number VARCHAR(15)  NOT NULL,
                       email        VARCHAR(255),
                       address      VARCHAR(255),
                       avatar_url   VARCHAR(255),
                       created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
                       CONSTRAINT pk_users PRIMARY KEY (id),
                       CONSTRAINT uq_users_username UNIQUE (username),
                       CONSTRAINT uq_users_phone UNIQUE (phone_number),
                       CONSTRAINT uq_users_email UNIQUE (email),
                       CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles (id)
);

CREATE TABLE token_expired (
                               id         BIGINT GENERATED ALWAYS AS IDENTITY,
                               user_id       BIGINT,
                               jti        VARCHAR(36) NOT NULL,
                               expired_at TIMESTAMPTZ NOT NULL,
                               CONSTRAINT pk_token_expired PRIMARY KEY (id),
                               CONSTRAINT fk_token_user FOREIGN KEY     (user_id) REFERENCES users(id),
                               CONSTRAINT uq_token_expired_jti UNIQUE (jti)
);

CREATE INDEX idx_token_expired_expired_at ON token_expired (expired_at);

INSERT INTO roles (name) VALUES ('CUSTOMER'), ('DRIVER'), ('ADMIN');