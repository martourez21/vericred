CREATE TABLE audit_events (
                              id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                              event_type VARCHAR(50) NOT NULL,
                              client_id VARCHAR(255),
                              endpoint VARCHAR(255),
                              method VARCHAR(10),
                              status_code INTEGER,
                              response_time BIGINT,
                              ip_address VARCHAR(45),
                              user_agent TEXT,
                              failure_reason VARCHAR(255),
                              timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              additional_data TEXT
);

CREATE INDEX idx_audit_events_client_id ON audit_events(client_id);
CREATE INDEX idx_audit_events_timestamp ON audit_events(timestamp);
CREATE INDEX idx_audit_events_event_type ON audit_events(event_type);
CREATE INDEX idx_audit_events_ip_address ON audit_events(ip_address);