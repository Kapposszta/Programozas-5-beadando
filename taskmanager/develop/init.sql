CREATE TABLE IF NOT EXISTS app_user (
                                        id BIGSERIAL PRIMARY KEY,
                                        name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL
    );

CREATE TABLE IF NOT EXISTS assignment (
                                          id BIGSERIAL PRIMARY KEY,
                                          title VARCHAR(160) NOT NULL,
    description TEXT NOT NULL,
    deadline TIMESTAMP NOT NULL,
    archived BOOLEAN NOT NULL DEFAULT FALSE,
    created_by BIGINT NOT NULL REFERENCES app_user(id)
    );

CREATE TABLE IF NOT EXISTS submission (
                                          id BIGSERIAL PRIMARY KEY,
                                          assignment_id BIGINT NOT NULL REFERENCES assignment(id),
    student_id BIGINT NOT NULL REFERENCES app_user(id),
    submitted_at TIMESTAMP NOT NULL,
    text_answer TEXT NULL,
    file_url TEXT NULL,
    status VARCHAR(30) NOT NULL,
    score INT NULL,
    feedback TEXT NULL,
    CONSTRAINT uq_submission UNIQUE (assignment_id, student_id)
    );

INSERT INTO app_user (name, email, password_hash, role) VALUES
                                                            ('Teszt Oktató', 'teacher@test.com', '$2a$10$KxO4DXT0hRuJFveu9qMMrOLHrU2tFU3bo3QerVUu81tLYdA1BgZg2', 'INSTRUCTOR'),
                                                            ('Teszt Hallgató', 'student@test.com', '$2a$10$KxO4DXT0hRuJFveu9qMMrOLHrU2tFU3bo3QerVUu81tLYdA1BgZg2', 'STUDENT')
    ON CONFLICT (email) DO NOTHING;

INSERT INTO assignment (title, description, deadline, archived, created_by)
SELECT 'Beadandó', 'Készíts rövid projektleírást.', NOW() + INTERVAL '7 days', FALSE, u.id
FROM app_user u
WHERE u.email = 'teacher@test.com'
ON CONFLICT DO NOTHING;
