CREATE TABLE subscriptions (
                               id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                               client_id VARCHAR(255) NOT NULL UNIQUE,
                               tier VARCHAR(20) NOT NULL,
                               rate_limit_per_hour INTEGER NOT NULL,
                               monthly_quota INTEGER NOT NULL,
                               used_quota INTEGER NOT NULL DEFAULT 0,
                               starts_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               expires_at TIMESTAMP,
                               status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                               created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               auto_renew BOOLEAN NOT NULL DEFAULT FALSE,
                               payment_method_id VARCHAR(255)
);

CREATE INDEX idx_subscriptions_client_id ON subscriptions(client_id);
CREATE INDEX idx_subscriptions_status ON subscriptions(status);
CREATE INDEX idx_subscriptions_tier ON subscriptions(tier);

ALTER TABLE api_keys
    ADD CONSTRAINT fk_api_keys_subscription
        FOREIGN KEY (subscription_id) REFERENCES subscriptions(id);