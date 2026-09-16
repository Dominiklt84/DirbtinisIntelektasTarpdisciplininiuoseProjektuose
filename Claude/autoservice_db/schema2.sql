-- ============================================================
-- Automobilių serviso duomenų bazės struktūra (PostgreSQL) — v2
-- ============================================================

DROP TABLE IF EXISTS payment CASCADE;
DROP TABLE IF EXISTS invoice CASCADE;
DROP TABLE IF EXISTS order_status_history CASCADE;
DROP TABLE IF EXISTS appointment CASCADE;
DROP TABLE IF EXISTS order_service CASCADE;
DROP TABLE IF EXISTS order_part CASCADE;
DROP TABLE IF EXISTS service_order CASCADE;
DROP TABLE IF EXISTS employee_service_type CASCADE;
DROP TABLE IF EXISTS service_type CASCADE;
DROP TABLE IF EXISTS part CASCADE;
DROP TABLE IF EXISTS employee CASCADE;
DROP TABLE IF EXISTS vehicle CASCADE;
DROP TABLE IF EXISTS client CASCADE;

-- ------------------------------------------------------------
-- Bendra funkcija: automatiškai atnaujina updated_at stulpelį
-- ------------------------------------------------------------
CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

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
                        is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
                        created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
                        updated_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- unikalus el. paštas, bet tik kai jis nurodytas (leidžia daug NULL)
CREATE UNIQUE INDEX uq_client_email ON client(email) WHERE email IS NOT NULL;

CREATE TRIGGER trg_client_updated_at
    BEFORE UPDATE ON client
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ------------------------------------------------------------
-- Automobiliai
-- ------------------------------------------------------------
CREATE TABLE vehicle (
                         id                BIGSERIAL PRIMARY KEY,
    -- RESTRICT: klientas su automobilių/remontų istorija negali būti
    -- tiesiog ištrintas — pirma reikia deaktyvuoti (is_active = false)
                         client_id         BIGINT NOT NULL REFERENCES client(id) ON DELETE RESTRICT,
                         make              VARCHAR(60)  NOT NULL,
                         model             VARCHAR(60)  NOT NULL,
                         manufacture_year  SMALLINT,
                         vin               VARCHAR(17)  UNIQUE,
                         license_plate     VARCHAR(15)  UNIQUE NOT NULL,
                         color             VARCHAR(30),
                         mileage_km        INTEGER CHECK (mileage_km >= 0),
                         is_active         BOOLEAN NOT NULL DEFAULT TRUE,
                         created_at        TIMESTAMP NOT NULL DEFAULT NOW(),
                         updated_at        TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_vehicle_client ON vehicle(client_id);

CREATE TRIGGER trg_vehicle_updated_at
    BEFORE UPDATE ON vehicle
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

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
                          is_active   BOOLEAN NOT NULL DEFAULT TRUE,
                          hired_date  DATE NOT NULL DEFAULT CURRENT_DATE,
                          updated_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TRIGGER trg_employee_updated_at
    BEFORE UPDATE ON employee
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ------------------------------------------------------------
-- Atsarginės dalys (sandėlis)
-- ------------------------------------------------------------
CREATE TABLE part (
                      id                BIGSERIAL PRIMARY KEY,
                      sku               VARCHAR(40) UNIQUE,
                      name              VARCHAR(120) NOT NULL,
                      manufacturer      VARCHAR(80),
                      unit              VARCHAR(10)  NOT NULL DEFAULT 'vnt',
                      price             NUMERIC(10,2) NOT NULL CHECK (price >= 0),
                      quantity_in_stock INTEGER NOT NULL DEFAULT 0 CHECK (quantity_in_stock >= 0),
                      min_stock_level   INTEGER NOT NULL DEFAULT 0 CHECK (min_stock_level >= 0),
                      is_active         BOOLEAN NOT NULL DEFAULT TRUE,
                      updated_at        TIMESTAMP NOT NULL DEFAULT NOW()
);

-- greitai rasti dalis, kurių likutis žemiau minimalaus lygio
CREATE INDEX idx_part_low_stock ON part(quantity_in_stock) WHERE quantity_in_stock <= min_stock_level;

CREATE TRIGGER trg_part_updated_at
    BEFORE UPDATE ON part
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ------------------------------------------------------------
-- Paslaugų tipai (kainoraštis)
-- ------------------------------------------------------------
CREATE TABLE service_type (
                              id                        BIGSERIAL PRIMARY KEY,
                              name                      VARCHAR(120) NOT NULL,
                              description               VARCHAR(255),
                              base_price                NUMERIC(10,2) NOT NULL CHECK (base_price >= 0),
                              estimated_duration_minutes INTEGER CHECK (estimated_duration_minutes > 0),
                              is_active                 BOOLEAN NOT NULL DEFAULT TRUE,
                              updated_at                TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TRIGGER trg_service_type_updated_at
    BEFORE UPDATE ON service_type
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ------------------------------------------------------------
-- Kurias paslaugas gali atlikti kuris darbuotojas (M:N)
-- ------------------------------------------------------------
CREATE TABLE employee_service_type (
                                       employee_id     BIGINT NOT NULL REFERENCES employee(id) ON DELETE CASCADE,
                                       service_type_id BIGINT NOT NULL REFERENCES service_type(id) ON DELETE CASCADE,
                                       PRIMARY KEY (employee_id, service_type_id)
);

-- ------------------------------------------------------------
-- Remonto / serviso užsakymai
-- ------------------------------------------------------------
CREATE TABLE service_order (
                               id                BIGSERIAL PRIMARY KEY,
    -- RESTRICT: automobilio negalima ištrinti, jei turi remontų istoriją
                               vehicle_id        BIGINT NOT NULL REFERENCES vehicle(id) ON DELETE RESTRICT,
                               employee_id       BIGINT REFERENCES employee(id) ON DELETE SET NULL,
                               status            VARCHAR(20) NOT NULL DEFAULT 'NEW'
                                   CHECK (status IN ('NEW','IN_PROGRESS','COMPLETED','CANCELLED')),
                               description       VARCHAR(500),
                               mileage_at_service INTEGER CHECK (mileage_at_service >= 0),

                               subtotal_parts    NUMERIC(10,2) NOT NULL DEFAULT 0 CHECK (subtotal_parts >= 0),
                               subtotal_services NUMERIC(10,2) NOT NULL DEFAULT 0 CHECK (subtotal_services >= 0),
                               discount_amount   NUMERIC(10,2) NOT NULL DEFAULT 0 CHECK (discount_amount >= 0),
                               tax_amount        NUMERIC(10,2) NOT NULL DEFAULT 0 CHECK (tax_amount >= 0),
                               total_price       NUMERIC(10,2) NOT NULL DEFAULT 0 CHECK (total_price >= 0),

                               created_at        TIMESTAMP NOT NULL DEFAULT NOW(),
                               updated_at        TIMESTAMP NOT NULL DEFAULT NOW(),
                               completed_at      TIMESTAMP
);

CREATE INDEX idx_order_vehicle ON service_order(vehicle_id);
CREATE INDEX idx_order_status ON service_order(status);
CREATE INDEX idx_order_employee ON service_order(employee_id);

CREATE TRIGGER trg_service_order_updated_at
    BEFORE UPDATE ON service_order
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ------------------------------------------------------------
-- Užsakymo statuso keitimo istorija (auditas)
-- ------------------------------------------------------------
CREATE TABLE order_status_history (
                                      id          BIGSERIAL PRIMARY KEY,
                                      order_id    BIGINT NOT NULL REFERENCES service_order(id) ON DELETE CASCADE,
                                      old_status  VARCHAR(20),
                                      new_status  VARCHAR(20) NOT NULL,
                                      changed_by  BIGINT REFERENCES employee(id) ON DELETE SET NULL,
                                      changed_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_status_history_order ON order_status_history(order_id);

-- ------------------------------------------------------------
-- Užsakyme naudotos dalys (M:N su kiekiu ir kaina)
-- ------------------------------------------------------------
CREATE TABLE order_part (
                            id          BIGSERIAL PRIMARY KEY,
                            order_id    BIGINT NOT NULL REFERENCES service_order(id) ON DELETE CASCADE,
                            part_id     BIGINT NOT NULL REFERENCES part(id) ON DELETE RESTRICT,
                            quantity    INTEGER NOT NULL CHECK (quantity > 0),
                            unit_price  NUMERIC(10,2) NOT NULL CHECK (unit_price >= 0)
);

CREATE INDEX idx_order_part_order ON order_part(order_id);

-- ------------------------------------------------------------
-- Užsakyme atliktos paslaugos (M:N)
-- ------------------------------------------------------------
CREATE TABLE order_service (
                               id              BIGSERIAL PRIMARY KEY,
                               order_id        BIGINT NOT NULL REFERENCES service_order(id) ON DELETE CASCADE,
                               service_type_id BIGINT NOT NULL REFERENCES service_type(id) ON DELETE RESTRICT,
                               price           NUMERIC(10,2) NOT NULL CHECK (price >= 0)
);

CREATE INDEX idx_order_service_order ON order_service(order_id);

-- ------------------------------------------------------------
-- Sąskaitos
-- ------------------------------------------------------------
CREATE TABLE invoice (
                         id          BIGSERIAL PRIMARY KEY,
                         order_id    BIGINT NOT NULL UNIQUE REFERENCES service_order(id) ON DELETE RESTRICT,
                         amount      NUMERIC(10,2) NOT NULL CHECK (amount >= 0),
                         issued_date DATE NOT NULL DEFAULT CURRENT_DATE,
                         updated_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TRIGGER trg_invoice_updated_at
    BEFORE UPDATE ON invoice
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ------------------------------------------------------------
-- Mokėjimai (sąskaita gali būti apmokėta dalimis / keliais būdais)
-- ------------------------------------------------------------
CREATE TABLE payment (
                         id              BIGSERIAL PRIMARY KEY,
                         invoice_id      BIGINT NOT NULL REFERENCES invoice(id) ON DELETE CASCADE,
                         amount          NUMERIC(10,2) NOT NULL CHECK (amount > 0),
                         payment_method  VARCHAR(20) NOT NULL CHECK (payment_method IN ('CASH','CARD','TRANSFER','OTHER')),
                         paid_at         TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_payment_invoice ON payment(invoice_id);

-- Pastaba: sąskaitos apmokėjimo būseną (apmokėta / iš dalies / neapmokėta)
-- rekomenduojama skaičiuoti aplikacijos lygmenyje lyginant
-- SUM(payment.amount) su invoice.amount, o ne laikyti atskirą "paid" vėliavą,
-- kad išvengtume nesuderintų duomenų.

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
                             notes             VARCHAR(255),
                             updated_at        TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_appointment_date_time ON appointment(appointment_date, appointment_time);

CREATE TRIGGER trg_appointment_updated_at
    BEFORE UPDATE ON appointment
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();