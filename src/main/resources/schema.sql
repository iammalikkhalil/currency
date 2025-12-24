CREATE TABLE IF NOT EXISTS latest_exchange_rates (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    base_currency VARCHAR(3) NOT NULL,
    target_currency VARCHAR(3) NOT NULL,
    rate DECIMAL(19, 6) NOT NULL,
    fetched_at TIMESTAMP NOT NULL,
    UNIQUE KEY uq_latest_rates_pair (base_currency, target_currency)
);

CREATE TABLE IF NOT EXISTS exchange_rates_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    snapshot_id VARCHAR(64) NOT NULL,
    base_currency VARCHAR(3) NOT NULL,
    target_currency VARCHAR(3) NOT NULL,
    rate DECIMAL(19, 6) NOT NULL,
    fetched_at TIMESTAMP NOT NULL,
    KEY idx_rates_history_snapshot (snapshot_id)
);

CREATE TABLE IF NOT EXISTS api_keys (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    provider_name VARCHAR(64) NOT NULL,
    api_key VARCHAR(255) NOT NULL,
    monthly_quota INT NOT NULL,
    status VARCHAR(32) NOT NULL
);

CREATE TABLE IF NOT EXISTS api_usage_stats (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    api_key_id BIGINT NOT NULL,
    request_count BIGINT NOT NULL,
    time_window VARCHAR(16) NOT NULL,
    window_start DATE NOT NULL,
    last_used_at TIMESTAMP NULL,
    UNIQUE KEY uq_api_usage_window (api_key_id, time_window, window_start),
    CONSTRAINT fk_api_usage_key FOREIGN KEY (api_key_id) REFERENCES api_keys (id)
);
