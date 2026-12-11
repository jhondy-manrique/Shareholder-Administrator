-- Tabla de socios (relacion usuario-empresa con participacion accionaria)
CREATE TABLE shareholders (
                              id BIGSERIAL PRIMARY KEY,
                              user_id BIGINT NOT NULL REFERENCES users(id),
                              company_id BIGINT NOT NULL REFERENCES companies(id),
                              shares BIGINT NOT NULL,
                              is_active BOOLEAN NOT NULL DEFAULT TRUE,
                              created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

                              CONSTRAINT uq_shareholders_user_company UNIQUE (user_id, company_id),
                              CONSTRAINT chk_shareholders_shares_positive CHECK (shares > 0)
);

CREATE INDEX idx_shareholders_company_id ON shareholders(company_id);