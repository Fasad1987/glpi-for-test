CREATE TABLE check_types (
    id smallint PRIMARY KEY,
    title text NOT NULL
);
INSERT INTO check_types VALUES
    (1, 'Сбор логов производительности'),
    (2, 'Сбор системных логов'),
    (3, 'Тестирование ядра'),
    (4, 'Проверка драйверов'),
    (5, 'Стресс-тест');
CREATE TABLE check_marks (
    task text NOT NULL,
    stand_id bigint NOT NULL,
    check_id smallint REFERENCES check_types NOT NULL,
    engineer text NOT NULL,
    marked_at timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (task, stand_id, check_id)
);
