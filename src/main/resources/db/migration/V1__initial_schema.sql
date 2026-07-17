CREATE TABLE users(
 id BIGSERIAL PRIMARY KEY,
     uuid UUID NOT NULL UNIQUE,

     first_name VARCHAR(50) NOT NULL,
     last_name VARCHAR(50) ,

     email VARCHAR(255) NOT NULL UNIQUE,
         phone_number VARCHAR(20) NOT NULL UNIQUE,
         password VARCHAR(255) NOT NULL,

    is_enabled BOOLEAN NOT NULL DEFAULT TRUE,
        is_account_non_locked BOOLEAN NOT NULL DEFAULT TRUE,
        is_email_verified BOOLEAN NOT NULL DEFAULT FALSE,

last_login TIMESTAMP,

  created_at TIMESTAMP NOT NULL,
     created_by VARCHAR(100) NOT NULL,

     updated_at TIMESTAMP NOT NULL,
     updated_by VARCHAR(100) NOT NULL
);

CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    uuid UUID NOT NULL UNIQUE,

    name VARCHAR(50) NOT NULL UNIQUE,
    description TEXT NOT NULL,

    created_at TIMESTAMP NOT NULL,
    created_by VARCHAR(100) NOT NULL,

    updated_at TIMESTAMP NOT NULL,
    updated_by VARCHAR(100) NOT NULL
);

CREATE TABLE user_roles(
 id BIGSERIAL PRIMARY KEY,
    uuid UUID NOT NULL UNIQUE,

    user_id BIGINT NOT NULL,
        role_id BIGINT NOT NULL,

    created_at TIMESTAMP NOT NULL,
    created_by VARCHAR(100) NOT NULL,

    updated_at TIMESTAMP NOT NULL,
    updated_by VARCHAR(100) NOT NULL,

    CONSTRAINT fk_user
               FOREIGN KEY (user_id)
               REFERENCES users(id),

        CONSTRAINT fk_role
        FOREIGN KEY (role_id)
        REFERENCES roles(id)
)

