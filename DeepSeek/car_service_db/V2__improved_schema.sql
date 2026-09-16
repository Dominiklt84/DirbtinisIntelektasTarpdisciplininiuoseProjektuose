-- =====================================================
-- 1. ENUM TIPAI
-- =====================================================
CREATE TYPE order_status AS ENUM ('NEW', 'SCHEDULED', 'IN_PROGRESS', 'WAITING_PARTS', 'DONE', 'CANCELLED');
CREATE TYPE invoice_status AS ENUM ('DRAFT', 'ISSUED', 'PAID', 'OVERDUE', 'CANCELLED');
CREATE TYPE appointment_status AS ENUM ('PENDING', 'CONFIRMED', 'CANCELLED', 'COMPLETED');
CREATE TYPE user_role AS ENUM ('ADMIN', 'MANAGER', 'MECHANIC', 'RECEPTIONIST');

-- =====================================================
-- 2. NAUDOTOJAI IR ROLĖS
-- =====================================================
CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       username VARCHAR(50) UNIQUE NOT NULL,
                       password_hash VARCHAR(255) NOT NULL,
                       email VARCHAR(100) UNIQUE NOT NULL,
                       role user_role NOT NULL DEFAULT 'RECEPTIONIST',
                       active BOOLEAN NOT NULL DEFAULT TRUE,
                       last_login TIMESTAMP,
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       deleted_at TIMESTAMP
);

CREATE INDEX idx_users_username ON users(username) WHERE deleted_at IS NULL;
CREATE INDEX idx_users_email ON users(email) WHERE deleted_at IS NULL;

-- =====================================================
-- 3. KLIENTAI (patobulinta)
-- =====================================================
CREATE TABLE customers (
                           id BIGSERIAL PRIMARY KEY,
                           first_name VARCHAR(50) NOT NULL,
                           last_name VARCHAR(50) NOT NULL,
                           email VARCHAR(100),
                           phone VARCHAR(20) NOT NULL,
                           company_name VARCHAR(100),
                           vat_code VARCHAR(20),
    -- adresas inline (daugumai atvejų užtenka)
                           address_line VARCHAR(150),
                           city VARCHAR(80),
                           postal_code VARCHAR(20),
                           country VARCHAR(60) DEFAULT 'Lietuva',
                           notes TEXT,
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           deleted_at TIMESTAMP
);

CREATE INDEX idx_customers_last_name ON customers(last_name);
CREATE INDEX idx_customers_phone ON customers(phone);
CREATE UNIQUE INDEX uq_customers_email_active ON customers(email)
    WHERE email IS NOT NULL AND deleted_at IS NULL;

-- =====================================================
-- 4. AUTOMOBILIAI (patobulinta)
-- =====================================================
CREATE TABLE cars (
                      id BIGSERIAL PRIMARY KEY,
                      customer_id BIGINT NOT NULL REFERENCES customers(id) ON DELETE RESTRICT,
                      make VARCHAR(50) NOT NULL,
                      model VARCHAR(50) NOT NULL,
                      year INT CHECK (year IS NULL OR (year >= 1900 AND year <= 2100)),
    license_plate VARCHAR(15) NOT NULL,
    vin VARCHAR(17),
    engine_type VARCHAR(30),           -- benzinas, dyzelis, elektra, hibridas
    engine_volume DECIMAL(3,1),        -- litrais
    mileage INT,                       -- rida
    color VARCHAR(30),
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP
);

CREATE INDEX idx_cars_customer ON cars(customer_id);
CREATE UNIQUE INDEX uq_cars_license_plate_active ON cars(license_plate)
    WHERE deleted_at IS NULL;
CREATE UNIQUE INDEX uq_cars_vin_active ON cars(vin)
    WHERE vin IS NOT NULL AND deleted_at IS NULL;

-- =====================================================
-- 5. MECHANIKAI (patobulinta su user susiejimu)
-- =====================================================
CREATE TABLE mechanics (
                           id BIGSERIAL PRIMARY KEY,
                           user_id BIGINT UNIQUE REFERENCES users(id) ON DELETE SET NULL,
                           first_name VARCHAR(50) NOT NULL,
                           last_name VARCHAR(50) NOT NULL,
                           specialization VARCHAR(100),
                           phone VARCHAR(20),
                           hourly_rate DECIMAL(8,2),          -- valandinis įkainis
                           hire_date DATE,
                           fire_date DATE,
                           active BOOLEAN NOT NULL DEFAULT TRUE,
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_mechanics_active ON mechanics(active) WHERE active = TRUE;

-- =====================================================
-- 6. PASLAUGŲ KATALOGAS
-- =====================================================
CREATE TABLE services (
                          id BIGSERIAL PRIMARY KEY,
                          code VARCHAR(20) UNIQUE,           -- pvz., "OIL-CHG"
                          name VARCHAR(100) NOT NULL,
                          description TEXT,
                          price DECIMAL(10,2) NOT NULL CHECK (price >= 0),
                          estimated_hours DECIMAL(4,2) CHECK (estimated_hours IS NULL OR estimated_hours >= 0),
                          category VARCHAR(50),              -- variklis, stabdžiai, elektra...
                          active BOOLEAN NOT NULL DEFAULT TRUE,
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_services_category ON services(category) WHERE active = TRUE;

-- =====================================================
-- 7. TIEKĖJAI IR DALYS
-- =====================================================
CREATE TABLE suppliers (
                           id BIGSERIAL PRIMARY KEY,
                           name VARCHAR(100) NOT NULL,
                           contact_person VARCHAR(100),
                           phone VARCHAR(20),
                           email VARCHAR(100),
                           address VARCHAR(200),
                           notes TEXT,
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE parts (
                       id BIGSERIAL PRIMARY KEY,
                       part_number VARCHAR(50) NOT NULL,
                       name VARCHAR(100) NOT NULL,
                       description TEXT,
                       manufacturer VARCHAR(80),
                       category VARCHAR(50),
                       purchase_price DECIMAL(10,2) CHECK (purchase_price IS NULL OR purchase_price >= 0),
                       sell_price DECIMAL(10,2) NOT NULL CHECK (sell_price >= 0),
                       stock_quantity INT NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
                       min_stock_level INT DEFAULT 0,     -- kai pasiekia, reikia užsakyti
                       location VARCHAR(50),              -- sandėlio vieta
                       active BOOLEAN NOT NULL DEFAULT TRUE,
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- dalis gali būti pas daugelį tiekėjų
CREATE TABLE supplier_parts (
                                id BIGSERIAL PRIMARY KEY,
                                supplier_id BIGINT NOT NULL REFERENCES suppliers(id) ON DELETE CASCADE,
                                part_id BIGINT NOT NULL REFERENCES parts(id) ON DELETE CASCADE,
                                supplier_part_number VARCHAR(50),
                                lead_time_days INT,
                                supplier_price DECIMAL(10,2),
                                UNIQUE (supplier_id, part_id)
);

CREATE INDEX idx_parts_number ON parts(part_number);
CREATE INDEX idx_parts_low_stock ON parts(stock_quantity) WHERE stock_quantity <= min_stock_level;

-- =====================================================
-- 8. SERVISO UŽSAKYMAI (patobulinta)
-- =====================================================
CREATE TABLE service_orders (
                                id BIGSERIAL PRIMARY KEY,
                                order_number VARCHAR(20) UNIQUE NOT NULL,   -- pvz., "SO-2024-0001"
                                car_id BIGINT NOT NULL REFERENCES cars(id) ON DELETE RESTRICT,
                                status order_status NOT NULL DEFAULT 'NEW',
                                description TEXT,
                                diagnosis TEXT,                    -- meistro diagnozė
                                mileage_at_service INT,
                                scheduled_at TIMESTAMP,
                                started_at TIMESTAMP,
                                completed_at TIMESTAMP,
                                estimated_cost DECIMAL(10,2),
                                total_cost DECIMAL(10,2) NOT NULL DEFAULT 0,
                                paid BOOLEAN NOT NULL DEFAULT FALSE,
                                created_by BIGINT REFERENCES users(id),
                                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_orders_car ON service_orders(car_id);
CREATE INDEX idx_orders_status ON service_orders(status);
CREATE INDEX idx_orders_created ON service_orders(created_at DESC);

-- =====================================================
-- 9. UŽSAKYMO PASLAUGOS
-- =====================================================
CREATE TABLE order_services (
                                id BIGSERIAL PRIMARY KEY,
                                order_id BIGINT NOT NULL REFERENCES service_orders(id) ON DELETE CASCADE,
                                service_id BIGINT NOT NULL REFERENCES services(id) ON DELETE RESTRICT,
                                mechanic_id BIGINT REFERENCES mechanics(id) ON DELETE SET NULL,
                                hours_spent DECIMAL(4,2) CHECK (hours_spent IS NULL OR hours_spent >= 0),
                                price DECIMAL(10,2) NOT NULL CHECK (price >= 0),
                                notes TEXT,
                                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_order_services_order ON order_services(order_id);
CREATE INDEX idx_order_services_mechanic ON order_services(mechanic_id);

-- =====================================================
-- 10. UŽSAKYMO DALYS
-- =====================================================
CREATE TABLE order_parts (
                             id BIGSERIAL PRIMARY KEY,
                             order_id BIGINT NOT NULL REFERENCES service_orders(id) ON DELETE CASCADE,
                             part_id BIGINT NOT NULL REFERENCES parts(id) ON DELETE RESTRICT,
                             quantity INT NOT NULL CHECK (quantity > 0),
                             unit_price DECIMAL(10,2) NOT NULL CHECK (unit_price >= 0),
                             notes TEXT,
                             created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_order_parts_order ON order_parts(order_id);

-- =====================================================
-- 11. SĄSKAITOS / FAKTŪROS
-- =====================================================
CREATE TABLE invoices (
                          id BIGSERIAL PRIMARY KEY,
                          invoice_number VARCHAR(30) UNIQUE NOT NULL,
                          order_id BIGINT NOT NULL REFERENCES service_orders(id) ON DELETE RESTRICT,
                          customer_id BIGINT NOT NULL REFERENCES customers(id) ON DELETE RESTRICT,
                          status invoice_status NOT NULL DEFAULT 'DRAFT',
                          subtotal DECIMAL(10,2) NOT NULL DEFAULT 0,
                          vat_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
                          total DECIMAL(10,2) NOT NULL DEFAULT 0,
                          issued_at TIMESTAMP,
                          due_date DATE,
                          paid_at TIMESTAMP,
                          pdf_path VARCHAR(255),
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_invoices_customer ON invoices(customer_id);
CREATE INDEX idx_invoices_status ON invoices(status);

-- =====================================================
-- 12. REZERVACIJOS (appointments)
-- =====================================================
CREATE TABLE appointments (
                              id BIGSERIAL PRIMARY KEY,
                              customer_id BIGINT NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
                              car_id BIGINT NOT NULL REFERENCES cars(id) ON DELETE CASCADE,
                              mechanic_id BIGINT REFERENCES mechanics(id) ON DELETE SET NULL,
                              scheduled_at TIMESTAMP NOT NULL,
                              duration_minutes INT NOT NULL DEFAULT 60,
                              status appointment_status NOT NULL DEFAULT 'PENDING',
                              notes TEXT,
                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              CONSTRAINT chk_appointment_time CHECK (duration_minutes > 0)
);

CREATE INDEX idx_appointments_date ON appointments(scheduled_at);
CREATE INDEX idx_appointments_mechanic ON appointments(mechanic_id, scheduled_at);

-- =====================================================
-- 13. ATSILIEPIMAI
-- =====================================================
CREATE TABLE reviews (
                         id BIGSERIAL PRIMARY KEY,
                         order_id BIGINT UNIQUE NOT NULL REFERENCES service_orders(id) ON DELETE CASCADE,
                         customer_id BIGINT NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
                         rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
                         comment TEXT,
                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_reviews_rating ON reviews(rating);

-- =====================================================
-- 14. AUDIT LOG
-- =====================================================
CREATE TABLE audit_log (
                           id BIGSERIAL PRIMARY KEY,
                           user_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
                           entity_type VARCHAR(50) NOT NULL,
                           entity_id BIGINT NOT NULL,
                           action VARCHAR(20) NOT NULL,       -- CREATE, UPDATE, DELETE
                           old_values JSONB,
                           new_values JSONB,
                           ip_address VARCHAR(45),
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_entity ON audit_log(entity_type, entity_id);
CREATE INDEX idx_audit_user ON audit_log(user_id);
CREATE INDEX idx_audit_created ON audit_log(created_at DESC);

-- =====================================================
-- 15. TRIGGER: automatinis updated_at atnaujinimas
-- =====================================================
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_customers_updated BEFORE UPDATE ON customers
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trg_cars_updated BEFORE UPDATE ON cars
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trg_users_updated BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trg_mechanics_updated BEFORE UPDATE ON mechanics
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trg_services_updated BEFORE UPDATE ON services
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trg_parts_updated BEFORE UPDATE ON parts
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trg_orders_updated BEFORE UPDATE ON service_orders
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trg_invoices_updated BEFORE UPDATE ON invoices
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trg_appointments_updated BEFORE UPDATE ON appointments
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trg_suppliers_updated BEFORE UPDATE ON suppliers
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();