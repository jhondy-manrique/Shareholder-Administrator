-- Tabla maestra de empresas
CREATE TABLE companies (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL UNIQUE,
    tax_id VARCHAR(50) NOT NULL UNIQUE,
    total_shares BIGINT NOT NULL DEFAULT 0,
    address VARCHAR(255),
    phone VARCHAR(30),
    email VARCHAR(100),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_companies_total_shares_non_negative CHECK (total_shares >= 0)
);

