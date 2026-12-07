CREATE EXTENSION IF NOT EXISTS btree_gist WITH SCHEMA public;
CREATE TABLE bookings (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    stand_id bigint NOT NULL,
    engineer text NOT NULL,
    starts_at timestamptz NOT NULL,
    ends_at timestamptz NOT NULL,
    closed_at timestamptz,
    CHECK (starts_at < ends_at),
    EXCLUDE USING gist (stand_id WITH =, tstzrange(starts_at, ends_at, '[)') WITH &&)
        WHERE (closed_at IS NULL)
);
