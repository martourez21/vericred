CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE api_keys (
                          id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                          client_id VARCHAR(255) NOT NULL UNIQUE,
                          hmac_prefix VARCHAR(8) NOT NULL,
                          key_hash VARCHAR(255) NOT NULL,
                          secret_key_hash VARCHAR(255) NOT NULL,
                          status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          expires_at TIMESTAMP NOT NULL,
                          last_used_at TIMESTAMP,
                          subscription_id UUID,
                          description TEXT,
                          environment VARCHAR(20) NOT NULL
);

CREATE INDEX idx_api_keys_hmac_prefix ON api_keys(hmac_prefix);
CREATE INDEX idx_api_keys_client_id ON api_keys(client_id);
CREATE INDEX idx_api_keys_status ON api_keys(status);
CREATE INDEX idx_api_keys_environment ON api_keys(environment);