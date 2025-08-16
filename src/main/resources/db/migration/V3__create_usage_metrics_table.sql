CREATE TABLE usage_metrics (
                               id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                               client_id VARCHAR(255) NOT NULL,
                               endpoint VARCHAR(255) NOT NULL,
                               method VARCHAR(10) NOT NULL,
                               status_code INTEGER NOT NULL,
                               response_time_ms BIGINT NOT NULL,
                               timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               request_size BIGINT,
                               response_size BIGINT,
                               user_agent TEXT,
                               ip_address VARCHAR(45)
);

CREATE INDEX idx_usage_metrics_client_id ON usage_metrics(client_id);
CREATE INDEX idx_usage_metrics_timestamp ON usage_metrics(timestamp);
CREATE INDEX idx_usage_metrics_endpoint ON usage_metrics(endpoint);
CREATE INDEX idx_usage_metrics_status_code ON usage_metrics(status_code);