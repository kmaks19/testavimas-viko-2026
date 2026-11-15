CREATE TYPE user_role AS ENUM ('client', 'admin', 'support');
CREATE TYPE age_rating AS ENUM ('PEGI_3', 'PEGI_7', 'PEGI_12', 'PEGI_16', 'PEGI_18');
CREATE TYPE key_status AS ENUM ('available', 'sold', 'used', 'returned', 'invalid');
CREATE TYPE order_status AS ENUM ('pending', 'paid', 'completed', 'cancelled', 'refunded');
CREATE TYPE payment_method AS ENUM ('paypal', 'credit_card', 'debit_card', 'bank_transfer');
CREATE TYPE payment_status AS ENUM ('pending', 'completed', 'failed', 'refunded');

CREATE TABLE IF NOT EXISTS users (
    user_id             SERIAL       PRIMARY KEY,
    email               TEXT         UNIQUE NOT NULL,
    password_hash       TEXT         NOT NULL,
    role                user_role    NOT NULL,
    is_active           BOOLEAN      NOT NULL   DEFAULT TRUE,
    email_verified      BOOLEAN      NOT NULL   DEFAULT FALSE,
    last_login          TIMESTAMP,
    created_at          TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at          TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS client_profile (
    client_id           SERIAL          PRIMARY KEY,
    user_id             INTEGER         NOT NULL UNIQUE REFERENCES users(user_id) ON DELETE CASCADE,
    first_name          VARCHAR(100)    NOT NULL,
    last_name           VARCHAR(100)    NOT NULL,
    birth_date          DATE            NOT NULL,
    country             VARCHAR(100)    NOT NULL,
    address             VARCHAR(100)    NOT NULL,
    phone_number        VARCHAR(20),
    username            VARCHAR(50)     UNIQUE,
    profile_picture     VARCHAR(100),
    created_at          TIMESTAMP       DEFAULT now(),
    updated_at          TIMESTAMP       DEFAULT now()
);

CREATE TABLE IF NOT EXISTS employee_profile (
    employee_id         SERIAL          PRIMARY KEY,
    user_id             INTEGER         NOT NULL UNIQUE REFERENCES users(user_id) ON DELETE CASCADE,
    first_name          VARCHAR(100)    NOT NULL,
    last_name           VARCHAR(100)    NOT NULL,
    birth_date          DATE            NOT NULL,
    hire_date           DATE            NOT NULL,
    phone_number        VARCHAR(20)     NOT NULL,
    profile_picture     VARCHAR(100),
    updated_at          TIMESTAMP       NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS publisher (
    publisher_id        SERIAL          PRIMARY KEY,
    name                VARCHAR(150)    NOT NULL UNIQUE,
    country             VARCHAR(100)    NOT NULL,
    email               VARCHAR(255)    UNIQUE,
    phone_number        VARCHAR(20),
    website             VARCHAR(200)    UNIQUE,
    created_at          TIMESTAMP       NOT NULL DEFAULT now(),
    updated_at          TIMESTAMP       NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS genre (
    genre_id            SERIAL          PRIMARY KEY,
    name                VARCHAR(50)     NOT NULL UNIQUE,
    created_at          TIMESTAMP       NOT NULL DEFAULT now(),
    updated_at          TIMESTAMP       NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS game (
    game_id             SERIAL          PRIMARY KEY,
    title               VARCHAR(200)    NOT NULL UNIQUE,
    description         VARCHAR(2000)   NOT NULL,
    price               NUMERIC(10,2)   NOT NULL CHECK (price >= 0),
    release_date        DATE            NOT NULL,
    age_rating          age_rating      NOT NULL,
    image_url           VARCHAR(200),
    publisher_id        INTEGER         NOT NULL REFERENCES publisher(publisher_id) ON DELETE RESTRICT,
    created_at          TIMESTAMP       NOT NULL DEFAULT now(),
    updated_at          TIMESTAMP       NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS game_genre (
    game_genre_id       SERIAL          PRIMARY KEY,
    game_id             INTEGER         NOT NULL REFERENCES game(game_id) ON DELETE CASCADE,
    genre_id            INTEGER         NOT NULL REFERENCES genre(genre_id) ON DELETE RESTRICT,
    created_at          TIMESTAMP       NOT NULL DEFAULT now(),
    CONSTRAINT game_genre_unique UNIQUE (game_id, genre_id)
);

CREATE TABLE IF NOT EXISTS game_key (
    game_key_id         SERIAL          PRIMARY KEY,
    key_value           VARCHAR(100)    NOT NULL UNIQUE,
    game_id             INTEGER         NOT NULL REFERENCES game(game_id) ON DELETE RESTRICT,
    status              key_status      NOT NULL DEFAULT 'available',
    sold_at             TIMESTAMP,
    used_at             TIMESTAMP,
    created_at          TIMESTAMP       NOT NULL DEFAULT now(),
    updated_at          TIMESTAMP       NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS game_discount (
    discount_id         SERIAL          PRIMARY KEY,
    game_id             INTEGER         NOT NULL REFERENCES game(game_id) ON DELETE CASCADE,
    sale_price          NUMERIC(10,2)   NOT NULL CHECK (sale_price >= 0),
    start_date          TIMESTAMP       NOT NULL,
    end_date            TIMESTAMP       NOT NULL,
    description         VARCHAR(500),
    created_at          TIMESTAMP       NOT NULL DEFAULT now(),
    updated_at          TIMESTAMP       NOT NULL DEFAULT now(),
    CONSTRAINT game_discount_date_check CHECK (end_date > start_date)
);

CREATE TABLE IF NOT EXISTS dlc (
    dlc_id          SERIAL          PRIMARY KEY,
    title           VARCHAR(200)    NOT NULL,
    description     VARCHAR(2000)   NOT NULL,
    price           NUMERIC(10,2)   NOT NULL CHECK (price >= 0),
    release_date    DATE            NOT NULL,
    image_url       VARCHAR(200),
    game_id         INTEGER         NOT NULL REFERENCES game(game_id) ON DELETE CASCADE,
    created_at      TIMESTAMP       NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT now(),
    CONSTRAINT dlc_game_title_unique UNIQUE (game_id, title)
);

CREATE TABLE IF NOT EXISTS dlc_key (
    dlc_key_id      SERIAL          PRIMARY KEY,
    key_value       VARCHAR(100)    NOT NULL UNIQUE,
    dlc_id          INTEGER         NOT NULL REFERENCES dlc(dlc_id) ON DELETE RESTRICT,
    status          key_status      NOT NULL DEFAULT 'available',
    sold_at         TIMESTAMP,
    used_at         TIMESTAMP,
    created_at      TIMESTAMP       NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS dlc_discount (
    dlc_discount_id SERIAL          PRIMARY KEY,
    dlc_id          INTEGER         NOT NULL REFERENCES dlc(dlc_id) ON DELETE CASCADE,
    sale_price      NUMERIC(10,2)   NOT NULL CHECK (sale_price >= 0),
    start_date      TIMESTAMP       NOT NULL,
    end_date        TIMESTAMP       NOT NULL,
    description     VARCHAR(500),
    created_at      TIMESTAMP       NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT now(),
    CONSTRAINT dlc_discount_date_check CHECK (end_date > start_date)
);

CREATE TABLE IF NOT EXISTS review (
    review_id       SERIAL          PRIMARY KEY,
    client_id       INTEGER         NOT NULL REFERENCES client_profile(client_id) ON DELETE CASCADE,
    game_id         INTEGER         NOT NULL REFERENCES game(game_id) ON DELETE CASCADE,
    rating          INTEGER         NOT NULL CHECK (rating >= 1 AND rating <= 5),
    comment         VARCHAR(2000)   NOT NULL,
    created_at      TIMESTAMP       NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT now(),
    CONSTRAINT review_unique UNIQUE (client_id, game_id)
);

CREATE TABLE IF NOT EXISTS orders (
    order_id        SERIAL          PRIMARY KEY,
    client_id       INTEGER         NOT NULL REFERENCES client_profile(client_id) ON DELETE RESTRICT,
    order_date      TIMESTAMP       NOT NULL DEFAULT now(),
    total_amount    NUMERIC(10,2)   NOT NULL CHECK (total_amount >= 0),
    status          order_status    NOT NULL DEFAULT 'pending',
    created_at      TIMESTAMP       NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS order_item (
    order_item_id   SERIAL          PRIMARY KEY,
    order_id        INTEGER         NOT NULL REFERENCES orders(order_id) ON DELETE CASCADE,
    game_key_id     INTEGER         REFERENCES game_key(game_key_id) ON DELETE RESTRICT,
    dlc_key_id      INTEGER         REFERENCES dlc_key(dlc_key_id) ON DELETE RESTRICT,
    purchase_price  NUMERIC(10,2)   NOT NULL CHECK (purchase_price >= 0),
    created_at      TIMESTAMP       NOT NULL DEFAULT now(),
    CONSTRAINT order_item_type_check CHECK (
        (game_key_id IS NOT NULL AND dlc_key_id IS NULL) OR
        (game_key_id IS NULL AND dlc_key_id IS NOT NULL)
    )
);

CREATE TABLE IF NOT EXISTS payment (
    payment_id      SERIAL          PRIMARY KEY,
    order_id        INTEGER         NOT NULL REFERENCES orders(order_id) ON DELETE RESTRICT,
    amount          NUMERIC(10,2)   NOT NULL CHECK (amount >= 0),
    payment_method  payment_method  NOT NULL,
    payment_status  payment_status  NOT NULL DEFAULT 'pending',
    payment_date    TIMESTAMP       NOT NULL DEFAULT now(),
    transaction_id  VARCHAR(255),
    created_at      TIMESTAMP       NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS cart_item (
    cart_item_id    SERIAL          PRIMARY KEY,
    client_id       INTEGER         NOT NULL REFERENCES client_profile(client_id) ON DELETE CASCADE,
    game_id         INTEGER         REFERENCES game(game_id) ON DELETE CASCADE,
    dlc_id          INTEGER         REFERENCES dlc(dlc_id) ON DELETE CASCADE,
    added_at        TIMESTAMP       NOT NULL DEFAULT now(),
    CONSTRAINT cart_item_type_check CHECK (
        (game_id IS NOT NULL AND dlc_id IS NULL) OR
        (game_id IS NULL AND dlc_id IS NOT NULL)
    ),
    CONSTRAINT cart_item_unique_game UNIQUE (client_id, game_id),
    CONSTRAINT cart_item_unique_dlc UNIQUE (client_id, dlc_id)
);

-- Automatically will mark game_key or dlc_key as 'sold' when order_item is inserted
CREATE OR REPLACE FUNCTION mark_key_as_sold()
    RETURNS TRIGGER AS $$
BEGIN
    IF NEW.game_key_id IS NOT NULL THEN
        UPDATE game_key
        SET status = 'sold',
            sold_at = NOW(),
            updated_at = NOW()
        WHERE game_key_id = NEW.game_key_id;
    ELSIF NEW.dlc_key_id IS NOT NULL THEN
        UPDATE dlc_key
        SET status = 'sold',
            sold_at = NOW(),
            updated_at = NOW()
        WHERE dlc_key_id = NEW.dlc_key_id;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_mark_key_as_sold
    AFTER INSERT ON order_item
    FOR EACH ROW
EXECUTE FUNCTION mark_key_as_sold();