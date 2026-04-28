-- ============================================================
--  Todo App — Database Setup
--  Run once to initialise the database
-- ============================================================

-- 1. Create the database (run as superuser if needed)
-- CREATE DATABASE tododb;

-- 2. Connect to the database and run the rest:

CREATE TABLE IF NOT EXISTS tasks (
    id          SERIAL       PRIMARY KEY,
    title       VARCHAR(255) NOT NULL,
    description TEXT,
    priority    VARCHAR(10)  NOT NULL DEFAULT 'MEDIUM'
                             CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH')),
    status      VARCHAR(15)  NOT NULL DEFAULT 'PENDING'
                             CHECK (status IN ('PENDING', 'IN_PROGRESS', 'DONE')),
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Index for faster status/priority filtering
CREATE INDEX IF NOT EXISTS idx_tasks_status   ON tasks(status);
CREATE INDEX IF NOT EXISTS idx_tasks_priority ON tasks(priority);

-- Optional: sample data
INSERT INTO tasks (title, description, priority, status) VALUES
    ('Настроить проект',    'Создать структуру Maven-проекта', 'HIGH',   'DONE'),
    ('Написать модели',     'Task, Priority, Status',          'HIGH',   'DONE'),
    ('Реализовать CRUD',    'TaskRepository + PostgreSQL',     'HIGH',   'IN_PROGRESS'),
    ('Добавить UI',         'Консольное меню на Java',         'MEDIUM', 'PENDING'),
    ('Написать README',     'Инструкции по запуску',           'LOW',    'PENDING');
