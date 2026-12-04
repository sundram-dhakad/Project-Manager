CREATE TABLE IF NOT EXISTS sprint (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    start_date DATE,
    end_date DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS task (
    id SERIAL PRIMARY KEY,
    sprint_id INTEGER REFERENCES sprint(id),
    title VARCHAR(255) NOT NULL,
    description TEXT,
    status VARCHAR(50) NOT NULL DEFAULT 'TODO',
    priority VARCHAR(50) NOT NULL DEFAULT 'MEDIUM',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS task_history (
    id SERIAL PRIMARY KEY,
    task_id INTEGER NOT NULL REFERENCES task(id) ON DELETE CASCADE,
    old_status VARCHAR(50),
    new_status VARCHAR(50) NOT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Seed Data (1 Sprint + 5 Tasks) using INSERT...WHERE NOT EXISTS
INSERT INTO sprint (id, name, start_date, end_date)
SELECT 1, 'Sprint 1', CURRENT_DATE, CURRENT_DATE + INTERVAL '14 days'
WHERE NOT EXISTS (SELECT 1 FROM sprint WHERE id = 1);

-- Reset sequence if needed for manual insert
SELECT setval('sprint_id_seq', (SELECT MAX(id) FROM sprint));

INSERT INTO task (id, sprint_id, title, description, status, priority)
SELECT 1, 1, 'Setup Database', 'Install and configure PostgreSQL', 'DONE', 'HIGH'
WHERE NOT EXISTS (SELECT 1 FROM task WHERE id = 1);

INSERT INTO task (id, sprint_id, title, description, status, priority)
SELECT 2, 1, 'Implement Auth Service', 'JWT authentication service', 'DONE', 'HIGH'
WHERE NOT EXISTS (SELECT 1 FROM task WHERE id = 2);

INSERT INTO task (id, sprint_id, title, description, status, priority)
SELECT 3, 1, 'Create Task API', 'REST endpoints for tasks', 'IN_PROGRESS', 'MEDIUM'
WHERE NOT EXISTS (SELECT 1 FROM task WHERE id = 3);

INSERT INTO task (id, sprint_id, title, description, status, priority)
SELECT 4, 1, 'Frontend Kanban Board', 'UI for drag and drop', 'TODO', 'HIGH'
WHERE NOT EXISTS (SELECT 1 FROM task WHERE id = 4);

INSERT INTO task (id, sprint_id, title, description, status, priority)
SELECT 5, 1, 'Write Tests', 'Unit and Integration tests', 'TODO', 'LOW'
WHERE NOT EXISTS (SELECT 1 FROM task WHERE id = 5);

SELECT setval('task_id_seq', (SELECT MAX(id) FROM task));
