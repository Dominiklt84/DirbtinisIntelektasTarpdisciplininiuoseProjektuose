CREATE TABLE customers (
                           id BIGSERIAL PRIMARY KEY,
                           first_name VARCHAR(50) NOT NULL,
                           last_name VARCHAR(50) NOT NULL,
                           email VARCHAR(100) UNIQUE,
                           phone VARCHAR(20) NOT NULL,
                           created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE cars (
                      id BIGSERIAL PRIMARY KEY,
                      customer_id BIGINT NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
                      make VARCHAR(50) NOT NULL,
                      model VARCHAR(50) NOT NULL,
                      year INT,
                      license_plate VARCHAR(15) UNIQUE NOT NULL,
                      vin VARCHAR(17) UNIQUE,
                      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE mechanics (
                           id BIGSERIAL PRIMARY KEY,
                           first_name VARCHAR(50) NOT NULL,
                           last_name VARCHAR(50) NOT NULL,
                           specialization VARCHAR(100),
                           phone VARCHAR(20),
                           hire_date DATE,
                           active BOOLEAN DEFAULT TRUE
);

CREATE TABLE services (
                          id BIGSERIAL PRIMARY KEY,
                          name VARCHAR(100) NOT NULL,
                          description TEXT,
                          price DECIMAL(10,2) NOT NULL,
                          estimated_hours DECIMAL(4,2)
);

CREATE TABLE parts (
                       id BIGSERIAL PRIMARY KEY,
                       name VARCHAR(100) NOT NULL,
                       part_number VARCHAR(50) UNIQUE,
                       price DECIMAL(10,2) NOT NULL,
                       stock_quantity INT DEFAULT 0
);

CREATE TABLE service_orders (
                                id BIGSERIAL PRIMARY KEY,
                                car_id BIGINT NOT NULL REFERENCES cars(id),
                                status VARCHAR(20) NOT NULL DEFAULT 'NEW',
                                description TEXT,
                                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                completed_at TIMESTAMP,
                                total_cost DECIMAL(10,2) DEFAULT 0
);

CREATE TABLE order_services (
                                id BIGSERIAL PRIMARY KEY,
                                order_id BIGINT NOT NULL REFERENCES service_orders(id) ON DELETE CASCADE,
                                service_id BIGINT NOT NULL REFERENCES services(id),
                                mechanic_id BIGINT REFERENCES mechanics(id),
                                hours_spent DECIMAL(4,2),
                                price DECIMAL(10,2) NOT NULL
);

CREATE TABLE order_parts (
                             id BIGSERIAL PRIMARY KEY,
                             order_id BIGINT NOT NULL REFERENCES service_orders(id) ON DELETE CASCADE,
                             part_id BIGINT NOT NULL REFERENCES parts(id),
                             quantity INT NOT NULL DEFAULT 1,
                             unit_price DECIMAL(10,2) NOT NULL
);