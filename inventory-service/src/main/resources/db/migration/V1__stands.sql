CREATE TABLE stands (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name             VARCHAR(255) NOT NULL,
    model            VARCHAR(255) NOT NULL,
    inventory_number VARCHAR(64)  NOT NULL,
    type             VARCHAR(64)  NOT NULL,
    cpu              VARCHAR(128),
    ram              VARCHAR(64),
    os               VARCHAR(128),
    building         VARCHAR(64),
    room             VARCHAR(64),
    retired          BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT stands_inventory_number_key UNIQUE (inventory_number)
);
