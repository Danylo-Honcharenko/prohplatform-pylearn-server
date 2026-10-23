CREATE TABLE IF NOT EXISTS test (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100),
    topic_id INT,
    created TIMESTAMP,
    updated TIMESTAMP,
    FOREIGN KEY (topic_id) REFERENCES topics(id)
);

CREATE TABLE IF NOT EXISTS question (
    id SERIAL PRIMARY KEY,
    test_id INT,
    question TEXT,
    correct_answer TEXT,
    options JSONB,
    created TIMESTAMP,
    updated TIMESTAMP,
    FOREIGN KEY (test_id) REFERENCES test(id) ON DELETE CASCADE
);
