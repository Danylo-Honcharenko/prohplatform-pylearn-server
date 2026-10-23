ALTER TABLE test_result DROP COLUMN IF EXISTS test_uuid;

ALTER TABLE test_result ADD COLUMN IF NOT EXISTS test_id INT;

ALTER TABLE test_result
    ADD CONSTRAINT fk_test_result_test FOREIGN KEY (test_id) REFERENCES test(id) ON DELETE SET NULL;
