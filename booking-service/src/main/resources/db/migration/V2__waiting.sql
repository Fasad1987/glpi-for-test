CREATE TABLE waiting (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    stand_id bigint NOT NULL,
    engineer text NOT NULL,
    minutes integer NOT NULL CHECK (minutes BETWEEN 1 AND 10080),
    UNIQUE (stand_id, engineer)
);
CREATE INDEX waiting_fifo ON waiting (stand_id, id);
