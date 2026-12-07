CREATE TABLE opsbridge_users (
    username VARCHAR(64) PRIMARY KEY,
    password_hash VARCHAR(60) NOT NULL,
    role VARCHAR(20) NOT NULL,
    CONSTRAINT ck_opsbridge_user_name CHECK (LENGTH(TRIM(username)) > 0),
    CONSTRAINT ck_opsbridge_user_role CHECK (role IN ('VIEWER', 'OPERATOR', 'ADMIN'))
);

CREATE TABLE project_audit_logs (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    project_name VARCHAR(80) NOT NULL,
    actor_username TEXT NOT NULL,
    action VARCHAR(30) NOT NULL,
    changes TEXT NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT ck_project_audit_action CHECK (
        action IN ('PROJECT_CREATED', 'PROJECT_UPDATED', 'PROJECT_DELETED', 'GITHUB_CONNECTION_UPDATED')
    )
);

CREATE INDEX idx_project_audit_history ON project_audit_logs (project_id, occurred_at);
