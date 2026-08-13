CREATE TABLE account_activity (
    account_id VARCHAR(100) PRIMARY KEY,
    recent_timestamps TEXT,
    known_devices TEXT,
    last_country_code VARCHAR(10),
    last_transaction_at TIMESTAMP
);

CREATE TABLE rule_config (
    id BIGINT PRIMARY KEY,
    velocity_window_minutes INTEGER NOT NULL,
    velocity_max_transactions INTEGER NOT NULL,
    velocity_score INTEGER NOT NULL,
    amount_threshold NUMERIC(19, 2) NOT NULL,
    amount_score INTEGER NOT NULL,
    impossible_travel_min_minutes INTEGER NOT NULL,
    impossible_travel_score INTEGER NOT NULL,
    new_device_score INTEGER NOT NULL,
    review_threshold INTEGER NOT NULL,
    decline_threshold INTEGER NOT NULL
);

CREATE TABLE risk_assessments (
    transaction_id VARCHAR(100) PRIMARY KEY,
    account_id VARCHAR(100) NOT NULL,
    score INTEGER NOT NULL,
    decision VARCHAR(20) NOT NULL,
    outcomes_json TEXT NOT NULL,
    assessed_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_risk_assessments_account ON risk_assessments (account_id, assessed_at DESC);

INSERT INTO rule_config (id, velocity_window_minutes, velocity_max_transactions, velocity_score,
    amount_threshold, amount_score, impossible_travel_min_minutes, impossible_travel_score,
    new_device_score, review_threshold, decline_threshold)
VALUES (1, 10, 3, 30, 2000.00, 25, 60, 40, 15, 40, 80);
