CREATE TABLE applications (
    id BIGSERIAL PRIMARY KEY,
    customer_document VARCHAR(40) NOT NULL,
    product_code VARCHAR(40) NOT NULL,
    initial_amount NUMERIC(19,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL,
    rejection_reason VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_applications_customer_product_status
    ON applications (customer_document, product_code, status);

CREATE INDEX idx_applications_product_status
    ON applications (product_code, status);

CREATE TABLE processed_events (
    event_id UUID PRIMARY KEY,
    event_type VARCHAR(60) NOT NULL,
    processed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);