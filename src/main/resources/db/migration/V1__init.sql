-- ============================================================
-- V1: Initial Schema — Dealers & Vehicles (Multi-Tenant)
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- -------------------------------------------------------
-- DEALERS
-- -------------------------------------------------------
CREATE TABLE dealers (
                         id               UUID        NOT NULL DEFAULT gen_random_uuid(),
                         tenant_id        VARCHAR(100) NOT NULL,
                         name             VARCHAR(255) NOT NULL,
                         email            VARCHAR(255) NOT NULL,
                         subscription_type VARCHAR(20) NOT NULL,
                         created_at       TIMESTAMP   NOT NULL DEFAULT NOW(),
                         updated_at       TIMESTAMP   NOT NULL DEFAULT NOW(),

                         CONSTRAINT pk_dealers PRIMARY KEY (id),
                         CONSTRAINT uq_dealers_email_tenant UNIQUE (email, tenant_id),
                         CONSTRAINT chk_dealers_subscription CHECK (subscription_type IN ('BASIC', 'PREMIUM'))
);

CREATE INDEX idx_dealers_tenant ON dealers (tenant_id);

-- -------------------------------------------------------
-- VEHICLES
-- -------------------------------------------------------
CREATE TABLE vehicles (
                          id          UUID           NOT NULL DEFAULT gen_random_uuid(),
                          tenant_id   VARCHAR(100)   NOT NULL,
                          dealer_id   UUID           NOT NULL,
                          model       VARCHAR(255)   NOT NULL,
                          price       NUMERIC(15, 2) NOT NULL,
                          status      VARCHAR(20)    NOT NULL DEFAULT 'AVAILABLE',
                          created_at  TIMESTAMP      NOT NULL DEFAULT NOW(),
                          updated_at  TIMESTAMP      NOT NULL DEFAULT NOW(),

                          CONSTRAINT pk_vehicles   PRIMARY KEY (id),
                          CONSTRAINT fk_vehicles_dealer FOREIGN KEY (dealer_id) REFERENCES dealers (id) ON DELETE CASCADE,
                          CONSTRAINT chk_vehicles_status CHECK (status IN ('AVAILABLE', 'SOLD')),
                          CONSTRAINT chk_vehicles_price  CHECK (price >= 0)
);

CREATE INDEX idx_vehicles_tenant    ON vehicles (tenant_id);
CREATE INDEX idx_vehicles_dealer_id ON vehicles (dealer_id);
CREATE INDEX idx_vehicles_status    ON vehicles (status);
CREATE INDEX idx_vehicles_model     ON vehicles (model);
