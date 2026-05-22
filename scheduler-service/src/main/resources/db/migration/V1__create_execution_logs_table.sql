CREATE TABLE execution_logs (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    reminder_id     UUID        NOT NULL,
    execution_time  TIMESTAMPTZ NOT NULL,
    status          VARCHAR(50) NOT NULL,
    error_message   TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_execution_logs_reminder_id ON execution_logs(reminder_id);
CREATE INDEX idx_execution_logs_execution_time ON execution_logs(execution_time);
CREATE INDEX idx_execution_logs_status ON execution_logs(status);
