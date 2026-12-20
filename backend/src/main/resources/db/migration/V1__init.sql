CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL,
    phone VARCHAR(20),
    password_hash VARCHAR(255) NOT NULL,
    user_role VARCHAR(20) NOT NULL,
    account_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT uq_users_phone UNIQUE (phone),
    CONSTRAINT chk_users_role CHECK (user_role IN ('CITIZEN', 'COLLECTOR', 'ADMIN')),
    CONSTRAINT chk_users_status CHECK (account_status IN ('ACTIVE', 'SUSPENDED', 'DEACTIVATED'))
);

CREATE INDEX idx_users_role_status ON users (user_role, account_status);

CREATE TABLE collector_profiles (
    user_id BIGINT NOT NULL,
    vehicle_type VARCHAR(40),
    vehicle_registration VARCHAR(30),
    service_area_radius_km DECIMAL(4, 1) NOT NULL DEFAULT 5.0,
    id_proof_image_url VARCHAR(2048),
    selfie_image_url VARCHAR(2048),
    verification_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    is_available BOOLEAN NOT NULL DEFAULT FALSE,
    current_latitude DECIMAL(10, 7),
    current_longitude DECIMAL(10, 7),
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_collector_profiles PRIMARY KEY (user_id),
    CONSTRAINT uq_collector_vehicle_registration UNIQUE (vehicle_registration),
    CONSTRAINT chk_collector_radius CHECK (service_area_radius_km BETWEEN 1.0 AND 15.0),
    CONSTRAINT chk_collector_verification CHECK (
        verification_status IN ('PENDING', 'APPROVED', 'REJECTED', 'SUSPENDED')
    ),
    CONSTRAINT fk_collector_profiles_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_collectors_availability ON collector_profiles (verification_status, is_available);

CREATE TABLE waste_reports (
    id BIGINT NOT NULL AUTO_INCREMENT,
    reporter_id BIGINT NOT NULL,
    waste_type VARCHAR(32) NOT NULL DEFAULT 'UNCLASSIFIED',
    user_corrected_type VARCHAR(32),
    severity VARCHAR(20) NOT NULL DEFAULT 'UNASSESSED',
    description TEXT,
    latitude DECIMAL(10, 7) NOT NULL,
    longitude DECIMAL(10, 7) NOT NULL,
    address VARCHAR(500),
    status VARCHAR(24) NOT NULL DEFAULT 'SUBMITTED',
    priority_score DECIMAL(8, 3),
    parent_report_id BIGINT,
    admin_review_required BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_waste_reports PRIMARY KEY (id),
    CONSTRAINT chk_waste_report_latitude CHECK (latitude BETWEEN -90.0 AND 90.0),
    CONSTRAINT chk_waste_report_longitude CHECK (longitude BETWEEN -180.0 AND 180.0),
    CONSTRAINT chk_waste_report_not_own_parent CHECK (parent_report_id IS NULL OR parent_report_id <> id),
    CONSTRAINT fk_waste_reports_reporter FOREIGN KEY (reporter_id)
        REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_waste_reports_parent FOREIGN KEY (parent_report_id)
        REFERENCES waste_reports (id) ON DELETE SET NULL
);

CREATE INDEX idx_waste_reports_location ON waste_reports (latitude, longitude);
CREATE INDEX idx_waste_reports_status_created ON waste_reports (status, created_at);
CREATE INDEX idx_waste_reports_reporter_created ON waste_reports (reporter_id, created_at);
CREATE INDEX idx_waste_reports_parent ON waste_reports (parent_report_id);

CREATE TABLE report_images (
    id BIGINT NOT NULL AUTO_INCREMENT,
    report_id BIGINT NOT NULL,
    image_url VARCHAR(2048) NOT NULL,
    storage_public_id VARCHAR(255),
    sort_order SMALLINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_report_images PRIMARY KEY (id),
    CONSTRAINT uq_report_images_order UNIQUE (report_id, sort_order),
    CONSTRAINT fk_report_images_report FOREIGN KEY (report_id)
        REFERENCES waste_reports (id) ON DELETE CASCADE
);

CREATE TABLE report_status_history (
    id BIGINT NOT NULL AUTO_INCREMENT,
    report_id BIGINT NOT NULL,
    changed_by_user_id BIGINT,
    previous_status VARCHAR(24),
    new_status VARCHAR(24) NOT NULL,
    reason VARCHAR(1000),
    changed_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_report_status_history PRIMARY KEY (id),
    CONSTRAINT fk_report_history_report FOREIGN KEY (report_id)
        REFERENCES waste_reports (id) ON DELETE CASCADE,
    CONSTRAINT fk_report_history_actor FOREIGN KEY (changed_by_user_id)
        REFERENCES users (id) ON DELETE SET NULL
);

CREATE INDEX idx_report_history_report_time ON report_status_history (report_id, changed_at);

CREATE TABLE tasks (
    id BIGINT NOT NULL AUTO_INCREMENT,
    report_id BIGINT NOT NULL,
    collector_id BIGINT NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'OFFERED',
    offered_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    offer_expires_at TIMESTAMP(6),
    accepted_at TIMESTAMP(6),
    started_at TIMESTAMP(6),
    completed_at TIMESTAMP(6),
    payout_amount DECIMAL(12, 2) NOT NULL,
    currency CHAR(3) NOT NULL DEFAULT 'INR',
    rejection_reason VARCHAR(500),
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_tasks PRIMARY KEY (id),
    CONSTRAINT uq_task_report_collector UNIQUE (report_id, collector_id),
    CONSTRAINT chk_task_payout CHECK (payout_amount >= 0),
    CONSTRAINT fk_tasks_report FOREIGN KEY (report_id)
        REFERENCES waste_reports (id) ON DELETE RESTRICT,
    CONSTRAINT fk_tasks_collector FOREIGN KEY (collector_id)
        REFERENCES users (id) ON DELETE RESTRICT
);

CREATE INDEX idx_tasks_collector_status ON tasks (collector_id, status);
CREATE INDEX idx_tasks_status_expiry ON tasks (status, offer_expires_at);
CREATE INDEX idx_tasks_report ON tasks (report_id);

CREATE TABLE task_proofs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    task_id BIGINT NOT NULL,
    uploaded_by_user_id BIGINT NOT NULL,
    proof_type VARCHAR(10) NOT NULL,
    image_url VARCHAR(2048) NOT NULL,
    storage_public_id VARCHAR(255),
    latitude DECIMAL(10, 7),
    longitude DECIMAL(10, 7),
    captured_at TIMESTAMP(6),
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_task_proofs PRIMARY KEY (id),
    CONSTRAINT chk_task_proof_type CHECK (proof_type IN ('BEFORE', 'AFTER')),
    CONSTRAINT chk_task_proof_latitude CHECK (latitude IS NULL OR latitude BETWEEN -90.0 AND 90.0),
    CONSTRAINT chk_task_proof_longitude CHECK (longitude IS NULL OR longitude BETWEEN -180.0 AND 180.0),
    CONSTRAINT fk_task_proofs_task FOREIGN KEY (task_id)
        REFERENCES tasks (id) ON DELETE CASCADE,
    CONSTRAINT fk_task_proofs_uploader FOREIGN KEY (uploaded_by_user_id)
        REFERENCES users (id) ON DELETE RESTRICT
);

CREATE INDEX idx_task_proofs_task_type ON task_proofs (task_id, proof_type);

CREATE TABLE ecopoints_ledger (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    points_delta INT NOT NULL,
    reason VARCHAR(80) NOT NULL,
    report_id BIGINT,
    idempotency_key VARCHAR(100) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_ecopoints_ledger PRIMARY KEY (id),
    CONSTRAINT uq_ecopoints_idempotency UNIQUE (idempotency_key),
    CONSTRAINT fk_ecopoints_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_ecopoints_report FOREIGN KEY (report_id)
        REFERENCES waste_reports (id) ON DELETE SET NULL
);

CREATE INDEX idx_ecopoints_user_created ON ecopoints_ledger (user_id, created_at);

CREATE TABLE wallet_transactions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    collector_id BIGINT NOT NULL,
    task_id BIGINT,
    transaction_type VARCHAR(32) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    amount DECIMAL(12, 2) NOT NULL,
    currency CHAR(3) NOT NULL DEFAULT 'INR',
    idempotency_key VARCHAR(100) NOT NULL,
    external_reference VARCHAR(255),
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_wallet_transactions PRIMARY KEY (id),
    CONSTRAINT uq_wallet_idempotency UNIQUE (idempotency_key),
    CONSTRAINT chk_wallet_amount CHECK (amount >= 0),
    CONSTRAINT fk_wallet_collector FOREIGN KEY (collector_id)
        REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_wallet_task FOREIGN KEY (task_id)
        REFERENCES tasks (id) ON DELETE SET NULL
);

CREATE INDEX idx_wallet_collector_created ON wallet_transactions (collector_id, created_at);
CREATE INDEX idx_wallet_status ON wallet_transactions (status);

CREATE TABLE payments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    task_id BIGINT,
    wallet_transaction_id BIGINT,
    provider VARCHAR(30) NOT NULL,
    payment_type VARCHAR(32) NOT NULL,
    provider_order_id VARCHAR(100),
    provider_payment_id VARCHAR(100),
    amount DECIMAL(12, 2) NOT NULL,
    currency CHAR(3) NOT NULL DEFAULT 'INR',
    status VARCHAR(24) NOT NULL DEFAULT 'CREATED',
    failure_reason VARCHAR(500),
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_payments PRIMARY KEY (id),
    CONSTRAINT uq_payment_provider_order UNIQUE (provider, provider_order_id),
    CONSTRAINT uq_payment_provider_payment UNIQUE (provider, provider_payment_id),
    CONSTRAINT uq_payment_wallet_transaction UNIQUE (wallet_transaction_id),
    CONSTRAINT chk_payment_amount CHECK (amount >= 0),
    CONSTRAINT fk_payments_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_payments_task FOREIGN KEY (task_id)
        REFERENCES tasks (id) ON DELETE SET NULL,
    CONSTRAINT fk_payments_wallet_transaction FOREIGN KEY (wallet_transaction_id)
        REFERENCES wallet_transactions (id) ON DELETE SET NULL
);

CREATE INDEX idx_payments_user_created ON payments (user_id, created_at);
CREATE INDEX idx_payments_status_created ON payments (status, created_at);

CREATE TABLE notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    notification_type VARCHAR(40) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    reference_type VARCHAR(32),
    reference_id BIGINT,
    read_at TIMESTAMP(6),
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_notifications PRIMARY KEY (id),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_notifications_user_unread ON notifications (user_id, read_at, created_at);

CREATE TABLE complaints (
    id BIGINT NOT NULL AUTO_INCREMENT,
    submitted_by_user_id BIGINT NOT NULL,
    report_id BIGINT,
    task_id BIGINT,
    assigned_admin_id BIGINT,
    complaint_type VARCHAR(32) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    description TEXT NOT NULL,
    resolution VARCHAR(2000),
    resolved_at TIMESTAMP(6),
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_complaints PRIMARY KEY (id),
    CONSTRAINT chk_complaint_reference CHECK (report_id IS NOT NULL OR task_id IS NOT NULL),
    CONSTRAINT fk_complaints_submitter FOREIGN KEY (submitted_by_user_id)
        REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_complaints_report FOREIGN KEY (report_id)
        REFERENCES waste_reports (id) ON DELETE RESTRICT,
    CONSTRAINT fk_complaints_task FOREIGN KEY (task_id)
        REFERENCES tasks (id) ON DELETE RESTRICT,
    CONSTRAINT fk_complaints_admin FOREIGN KEY (assigned_admin_id)
        REFERENCES users (id) ON DELETE SET NULL
);

CREATE INDEX idx_complaints_status_created ON complaints (status, created_at);
CREATE INDEX idx_complaints_assigned_admin ON complaints (assigned_admin_id, status);
