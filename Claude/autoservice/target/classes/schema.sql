-- ============================================================
-- Automobilių serviso duomenų bazės struktūra (PostgreSQL)
-- ============================================================

DROP TABLE IF EXISTS appointment CASCADE;
DROP TABLE IF EXISTS invoice CASCADE;
DROP TABLE IF EXISTS order_service CASCADE;
DROP TABLE IF EXISTS order_part CASCADE;
DROP TABLE IF EXISTS service_order CASCADE;
DROP TABLE IF EXISTS service_type CASCADE;
DROP TABLE IF EXISTS part CASCADE;
DROP TABLE IF EXISTS employee CASCADE;
DROP TABLE IF EXISTS vehicle CASCADE;
DROP TABLE IF EXISTS client CASCADE;

-- ------------------------------------------------------------
-- Klientai
-- ------------------------------------------------------------
CREATE TABLE client (
                        id          BIGSERIAL PRIMARY KEY,
                        first_name  VARCHAR(60)  NOT NULL,
                        last_name   VARCHAR(60)  NOT NULL,
                        phone       VARCHAR(20)  NOT NULL,
                        email       VARCHAR(120),
                        address     VARCHAR(255),
                        created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ------------------------------------------------------------
-- Automobiliai
-- ------------------------------------------------------------
CREATE TABLE vehicle (
                         id             BIGSERIAL PRIMARY KEY,
                         client_id      BIGINT NOT NULL REFERENCES client(id) ON DELETE CASCADE,
                         make           VARCHAR(60)  NOT NULL,
                         model          VARCHAR(60)  NOT NULL,
                         manufacture_year SMALLINT,
                         vin            VARCHAR(17)  UNIQUE,
                         license_plate  VARCHAR(15)  UNIQUE NOT NULL,
                         color          VARCHAR(30)
);

CREATE INDEX idx_vehicle_client ON vehicle(client_id);

-- ------------------------------------------------------------
-- Darbuotojai (mechanikai)
-- ------------------------------------------------------------
CREATE TABLE employee (
                          id          BIGSERIAL PRIMARY KEY,
                          first_name  VARCHAR(60) NOT NULL,
                          last_name   VARCHAR(60) NOT NULL,
                          position    VARCHAR(50) NOT NULL,
                          phone       VARCHAR(20),
                          email       VARCHAR(120),
                          hired_date  DATE NOT NULL DEFAULT CURRENT_DATE
);

-- ------------------------------------------------------------
-- Atsarginės dalys (sandėlis)
-- ------------------------------------------------------------
CREATE TABLE part (
                      id                BIGSERIAL PRIMARY KEY,
                      name              VARCHAR(120) NOT NULL,
                      manufacturer      VARCHAR(80),
                      price             NUMERIC(10,2) NOT NULL CHECK (price >= 0),
                      quantity_in_stock INTEGER NOT NULL DEFAULT 0 CHECK (quantity_in_stock >= 0)
);

-- ------------------------------------------------------------
-- Paslaugų tipai (kainoraštis)
-- ------------------------------------------------------------
CREATE TABLE service_type (
                              id          BIGSERIAL PRIMARY KEY,
                              name        VARCHAR(120) NOT NULL,
                              description VARCHAR(255),
                              base_price  NUMERIC(10,2) NOT NULL CHECK (base_price >= 0)
);

-- ------------------------------------------------------------
-- Remonto / serviso užsakymai
-- ------------------------------------------------------------
CREATE TABLE service_order (
                               id            BIGSERIAL PRIMARY KEY,
                               vehicle_id    BIGINT NOT NULL REFERENCES vehicle(id) ON DELETE CASCADE,
                               employee_id   BIGINT REFERENCES employee(id) ON DELETE SET NULL,
                               status        VARCHAR(20) NOT NULL DEFAULT 'NEW'
                                   CHECK (status IN ('NEW','IN_PROGRESS','COMPLETED','CANCELLED')),
                               description   VARCHAR(500),
                               created_at    TIMESTAMP NOT NULL DEFAULT NOW(),
                               completed_at  TIMESTAMP,
                               total_price   NUMERIC(10,2) NOT NULL DEFAULT 0
);

CREATE INDEX idx_order_vehicle ON service_order(vehicle_id);
CREATE INDEX idx_order_status ON service_order(status);

-- ------------------------------------------------------------
-- Užsakyme naudotos dalys (M:N su kiekiu ir kaina)
-- ------------------------------------------------------------
CREATE TABLE order_part (
                            id          BIGSERIAL PRIMARY KEY,
                            order_id    BIGINT NOT NULL REFERENCES service_order(id) ON DELETE CASCADE,
                            part_id     BIGINT NOT NULL REFERENCES part(id),
                            quantity    INTEGER NOT NULL CHECK (quantity > 0),
                            unit_price  NUMERIC(10,2) NOT NULL CHECK (unit_price >= 0)
);

-- ------------------------------------------------------------
-- Užsakyme atliktos paslaugos (M:N)
-- ------------------------------------------------------------
CREATE TABLE order_service (
                               id              BIGSERIAL PRIMARY KEY,
                               order_id        BIGINT NOT NULL REFERENCES service_order(id) ON DELETE CASCADE,
                               service_type_id BIGINT NOT NULL REFERENCES service_type(id),
                               price           NUMERIC(10,2) NOT NULL CHECK (price >= 0)
);

-- ------------------------------------------------------------
-- Sąskaitos
-- ------------------------------------------------------------
CREATE TABLE invoice (
                         id          BIGSERIAL PRIMARY KEY,
                         order_id    BIGINT NOT NULL UNIQUE REFERENCES service_order(id) ON DELETE CASCADE,
                         amount      NUMERIC(10,2) NOT NULL CHECK (amount >= 0),
                         issued_date DATE NOT NULL DEFAULT CURRENT_DATE,
                         paid        BOOLEAN NOT NULL DEFAULT FALSE,
                         paid_date   DATE
);

-- ------------------------------------------------------------
-- Vizitai (kalendorius)
-- ------------------------------------------------------------
CREATE TABLE appointment (
                             id                BIGSERIAL PRIMARY KEY,
                             client_id         BIGINT NOT NULL REFERENCES client(id) ON DELETE CASCADE,
                             vehicle_id        BIGINT REFERENCES vehicle(id) ON DELETE SET NULL,
                             appointment_date  DATE NOT NULL,
                             appointment_time  TIME NOT NULL,
                             status            VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED'
                                 CHECK (status IN ('SCHEDULED','CONFIRMED','CANCELLED','COMPLETED')),
                             notes             VARCHAR(255)
);

CREATE INDEX idx_appointment_date ON appointment(appointment_date);