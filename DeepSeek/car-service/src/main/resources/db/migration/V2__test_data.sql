-- =====================================================
-- TESTINIAI DUOMENYS AUTOMOBILIŲ SERVISO SISTEMAI
-- Naudoja subqueries – nepriklauso nuo ID
-- =====================================================

-- =====================================================
-- 1. VAROTOJAI
-- =====================================================
-- Slaptažodis visiems: password123
-- BCrypt hash: $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy

INSERT INTO users (username, password_hash, email, role, active) VALUES
                                                                     ('admin',        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'admin@servisas.lt',    'ADMIN',        TRUE),
                                                                     ('vadybininkas', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'vadyba@servisas.lt',   'MANAGER',      TRUE),
                                                                     ('priemejas',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'priemimas@servisas.lt','RECEPTIONIST', TRUE),
                                                                     ('mechanikas1',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'm1@servisas.lt',       'MECHANIC',     TRUE),
                                                                     ('mechanikas2',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'm2@servisas.lt',       'MECHANIC',     TRUE),
                                                                     ('mechanikas3',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'm3@servisas.lt',       'MECHANIC',     TRUE)
    ON CONFLICT (username) DO NOTHING;

-- =====================================================
-- 2. KLIENTAI
-- =====================================================
INSERT INTO customers (first_name, last_name, email, phone, company_name, vat_code,
                       address_line, city, postal_code, country, notes) VALUES
                                                                            ('Jonas',    'Jonaitis',    'jonas.jonaitis@mail.lt',   '+37061111111', NULL, NULL,
                                                                             'Gedimino pr. 15-4',   'Vilnius',  'LT-01103', 'Lietuva', 'Nuolatinis klientas'),
                                                                            ('Petras',   'Petraitis',   'petras.petraitis@mail.lt', '+37062222222', NULL, NULL,
                                                                             'Laisvės al. 42',      'Kaunas',   'LT-44240', 'Lietuva', NULL),
                                                                            ('Ona',      'Onaitė',      'ona.onaite@gmail.com',     '+37063333333', NULL, NULL,
                                                                             'Taikos pr. 88-12',    'Klaipėda', 'LT-91182', 'Lietuva', 'Pageidauja skambučio prieš darbus'),
                                                                            ('Marytė',   'Marytienė',   'maryte@mail.lt',           '+37064444444', NULL, NULL,
                                                                             'Vytauto g. 5',        'Šiauliai', 'LT-76295', 'Lietuva', NULL),
                                                                            ('Antanas',  'Antanaitis',  'antanas.a@mail.lt',        '+37065555555', NULL, NULL,
                                                                             'Savanorių pr. 123',   'Vilnius',  'LT-03150', 'Lietuva', 'Turėjo avariją 2024 m.'),
                                                                            ('UAB AutoTrade', 'Atstovas', 'info@autotrade.lt',      '+37065555666', 'UAB AutoTrade', 'LT123456789',
                                                                             'Ukmergės g. 200',     'Vilnius',  'LT-08229', 'Lietuva', 'Įmonės autoparkas'),
                                                                            ('Tomas',    'Tomaitis',    'tomas@mail.lt',            '+37066666666', NULL, NULL,
                                                                             'Krantų g. 7',         'Kaunas',   'LT-44210', 'Lietuva', NULL),
                                                                            ('Rasa',     'Rasaitė',     'rasa.rasaite@mail.lt',     '+37067777777', NULL, NULL,
                                                                             'Mokyklos g. 12',      'Alytus',   'LT-62111', 'Lietuva', 'Naujas klientas'),
                                                                            ('UAB Greitas', 'Transportas', 'info@greitas.lt',       '+37068777888', 'UAB Greitas Transportas', 'LT987654321',
                                                                             'Pramonės g. 45',      'Kaunas',   'LT-51268', 'Lietuva', 'Krovininis transportas'),
                                                                            ('Mindaugas','Mindaugaitis','mindaugas.m@mail.lt',      '+37069999999', NULL, NULL,
                                                                             'Sporto g. 3',         'Panevėžys','LT-35168', 'Lietuva', NULL);

-- =====================================================
-- 3. AUTOMOBILIAI (naudojam subquery pagal kliento email)
-- =====================================================
INSERT INTO cars (customer_id, make, model, year, license_plate, vin,
                  engine_type, engine_volume, mileage, color, notes)
SELECT c.id, x.make, x.model, x.year, x.license_plate, x.vin,
       x.engine_type, x.engine_volume, x.mileage, x.color, x.notes
FROM (VALUES
          -- Jonas Jonaitis
          ('jonas.jonaitis@mail.lt', 'Toyota',  'Corolla',  2018, 'ABC123', 'JTDBR32E123456789', 'Benzinas', 1.6, 125000, 'Sidabrinė', NULL),
          ('jonas.jonaitis@mail.lt', 'VW',      'Golf',     2015, 'XYZ789', 'WVWZZZ1KZAW123456', 'Dyzelinas',1.6, 210000, 'Juoda',     'Naudotas pirktas 2020 m.'),
          -- Petras Petraitis
          ('petras.petraitis@mail.lt','BMW',    '320d',     2020, 'DEF456', 'WBA12345678901234', 'Dyzelinas',2.0,  85000, 'Mėlyna',    NULL),
          ('petras.petraitis@mail.lt','Audi',   'A4',       2017, 'GHI789', 'WAUZZZ8KZBA123456', 'Benzinas', 2.0, 145000, 'Balta',     NULL),
          ('petras.petraitis@mail.lt','Opel',   'Astra',    2012, 'JKL012', 'W0LPD6EC1CG123456', 'Benzinas', 1.4, 230000, 'Raudona',   'Senukas'),
          -- Ona Onaitė
          ('ona.onaite@gmail.com',   'Nissan',  'Qashqai',  2019, 'MNO345', 'SJNFAAJ11U1234567', 'Benzinas', 1.3,  95000, 'Pilka',     NULL),
          -- Marytė
          ('maryte@mail.lt',         'Honda',   'Civic',    2016, 'PQR678', 'SHHFK2740CU123456', 'Benzinas', 1.8, 160000, 'Mėlyna',    NULL),
          -- Antanas
          ('antanas.a@mail.lt',      'Ford',    'Focus',    2014, 'STU901', 'WF0AXXGCDAEY12345', 'Dyzelinas',1.6, 195000, 'Juoda',     'Po smulkaus eismo įvykio'),
          ('antanas.a@mail.lt',      'Skoda',   'Octavia',  2021, 'VWX234', 'TMBJJ7NX0MZ123456', 'Dyzelinas',2.0,  45000, 'Balta',     NULL),
          -- UAB AutoTrade (5 automobiliai)
          ('info@autotrade.lt',      'Toyota',  'Hilux',    2022, 'AA1000', 'AHTFR22G50L123456', 'Dyzelinas',2.4,  60000, 'Balta',     'Įmonės parkas #01'),
          ('info@autotrade.lt',      'Toyota',  'Hilux',    2022, 'AA1001', 'AHTFR22G50L123457', 'Dyzelinas',2.4,  58000, 'Balta',     'Įmonės parkas #02'),
          ('info@autotrade.lt',      'Ford',    'Transit',  2020, 'AA1002', 'WF0XXXTTGXKY12345', 'Dyzelinas',2.0, 130000, 'Balta',     'Įmonės parkas #03'),
          ('info@autotrade.lt',      'VW',      'Caddy',    2021, 'AA1003', 'WV1ZZZ2KZMX123456', 'Dyzelinas',2.0,  75000, 'Pilka',     'Įmonės parkas #04'),
          ('info@autotrade.lt',      'Renault', 'Master',   2019, 'AA1004', 'VF1MA000X60123456', 'Dyzelinas',2.3, 180000, 'Balta',     'Įmonės parkas #05'),
          -- Tomas
          ('tomas@mail.lt',          'Mazda',   'CX-5',     2020, 'BCD567', 'JMZKF6W7A01234567', 'Benzinas', 2.0,  70000, 'Raudona',   NULL),
          ('tomas@mail.lt',          'Hyundai', 'i30',      2018, 'EFG890', 'TMAJ3815AJJ123456', 'Benzinas', 1.4, 110000, 'Mėlyna',    NULL),
          -- Rasa
          ('rasa.rasaite@mail.lt',   'Kia',     'Sportage', 2021, 'HIJ123', 'U5YPH81ALML123456', 'Benzinas', 1.6,  50000, 'Balta',     NULL),
          -- UAB Greitas Transportas (3)
          ('info@greitas.lt',        'Mercedes','Sprinter', 2020, 'KLM456', 'WDB9066571P123456', 'Dyzelinas',2.1, 150000, 'Balta',     'Krovininis'),
          ('info@greitas.lt',        'Mercedes','Sprinter', 2021, 'NOP789', 'WDB9066571P123457', 'Dyzelinas',2.1, 110000, 'Balta',     'Krovininis'),
          ('info@greitas.lt',        'Iveco',   'Daily',    2019, 'QRS012', 'ZCFC135A005123456', 'Dyzelinas',3.0, 200000, 'Balta',     'Krovininis'),
          -- Mindaugas
          ('mindaugas.m@mail.lt',    'Volvo',   'XC60',     2022, 'TUV345', 'YV1DZARC1M1123456', 'Hibridas', 2.0,  30000, 'Juoda',     'Naujas pirkinys'),
          ('mindaugas.m@mail.lt',    'Subaru',  'Forester', 2017, 'WXY678', 'JF2SJAGC7HH123456', 'Benzinas', 2.0, 130000, 'Žalia',     NULL)
     ) AS x(customer_email, make, model, year, license_plate, vin, engine_type, engine_volume, mileage, color, notes)
         JOIN customers c ON c.email = x.customer_email;

-- =====================================================
-- 4. MECHANIKAI (susiejam pagal username)
-- =====================================================
INSERT INTO mechanics (user_id, first_name, last_name, specialization, phone,
                       hourly_rate, hire_date, active)
SELECT u.id, x.first_name, x.last_name, x.specialization, x.phone,
       x.hourly_rate, x.hire_date, x.active
FROM (VALUES
          ('mechanikas1', 'Andrius',   'Andriuškevičius', 'Varikliai ir transmisija',    '+37061234567', 25.00, DATE '2018-03-15', TRUE),
          ('mechanikas2', 'Tomas',     'Tomauskas',        'Stabdžiai ir pakaba',          '+37062345678', 22.00, DATE '2019-06-01', TRUE),
          ('mechanikas3', 'Giedrius',  'Giedriauskas',     'Elektronika ir diagnostika',   '+37063456789', 28.00, DATE '2020-09-10', TRUE)
     ) AS x(username, first_name, last_name, specialization, phone, hourly_rate, hire_date, active)
         JOIN users u ON u.username = x.username;

-- Mechanikai be user priskyrimo
INSERT INTO mechanics (user_id, first_name, last_name, specialization, phone,
                       hourly_rate, hire_date, active) VALUES
                                                           (NULL, 'Marius',  'Mariauskas', 'Varikliai',           '+37064567890', 20.00, '2022-01-15', TRUE),
                                                           (NULL, 'Saulius', 'Sauliauskas','Padangos ir ratai',   '+37065678901', 18.00, '2023-04-20', TRUE);

-- =====================================================
-- 5. PAPILDOMOS PASLAUGOS
-- =====================================================
INSERT INTO services (code, name, description, price, estimated_hours, category, active) VALUES
                                                                                             ('OIL-CHG',    'Tepalų keitimas',              'Variklio tepalų ir filtro keitimas',           60.00, 1.00, 'Variklis',    TRUE),
                                                                                             ('BRAKE-PAD',  'Stabdžių kaladėlių keitimas',  'Priekinių stabdžių kaladėlių keitimas',        80.00, 1.50, 'Stabdžiai',   TRUE),
                                                                                             ('DIAG',       'Kompiuterinė diagnostika',     'Klaidų nuskaitymas ir analizė',                40.00, 0.50, 'Elektronika', TRUE),
                                                                                             ('TIRE-CHG',   'Padangų keitimas',             '4 padangų keitimas ir balansavimas',           50.00, 1.00, 'Padangos',    TRUE),
                                                                                             ('AIR-FILT',   'Oro filtro keitimas',          'Variklio oro filtro keitimas',                 25.00, 0.50, 'Variklis',    TRUE),
                                                                                             ('CABIN-FILT', 'Salono filtro keitimas',       'Salono oro filtro keitimas',                   30.00, 0.50, 'Variklis',    TRUE),
                                                                                             ('BRAKE-FLUID','Stabdžių skysčio keitimas',    'Stabdžių skysčio keitimas',                    55.00, 1.00, 'Stabdžiai',   TRUE),
                                                                                             ('BATT-CHG',   'Akumuliatoriaus keitimas',     'Naujo akumuliatoriaus įdėjimas',               20.00, 0.30, 'Elektronika', TRUE),
                                                                                             ('ALIGN',      'Ratų geometrijos reguliavimas','3D ratų suvedimo reguliavimas',                70.00, 1.50, 'Pakaba',      TRUE),
                                                                                             ('SUSP-DIAG',  'Pakabos diagnostika',          'Pakabos dalių patikra',                        35.00, 0.75, 'Pakaba',      TRUE),
                                                                                             ('AC-SERV',    'Kondicionieriaus pildymas',    'Freono papildymas',                            90.00, 1.00, 'Klimatas',    TRUE),
                                                                                             ('ENG-DIAG',   'Variklio diagnostika',         'Variklio parametrų tikrinimas',                60.00, 1.00, 'Variklis',    TRUE),
                                                                                             ('TIRES-BAL',  'Padangų balansavimas',         '4 padangų balansavimas',                       40.00, 0.75, 'Padangos',    TRUE),
                                                                                             ('LIGHTS',     'Apšvietimo remontas',          'Lempos ar gabaritų remontas',                  45.00, 1.00, 'Elektronika', TRUE)
    ON CONFLICT (code) DO NOTHING;

-- =====================================================
-- 6. PAPILDOMOS DALYS
-- =====================================================
INSERT INTO parts (part_number, name, description, manufacturer, category,
                   purchase_price, sell_price, stock_quantity, min_stock_level, location, active)
VALUES
    ('BP-TOY-COR-18', 'Stabdžių kaladėlės (priekinės)', 'Toyota Corolla 2018',         'Bosch',    'Stabdžiai',     35.00,  65.00, 12,  4, 'A-01-03', TRUE),
    ('OF-TOY-001',    'Tepalų filtras',                 'Toyota originalus',            'Toyota',   'Filtrai',        6.00,  14.00, 25, 10, 'A-02-01', TRUE),
    ('OF-VW-001',     'Tepalų filtras VW',              'VW Golf tepalų filtras',       'Mann',     'Filtrai',        5.00,  12.00, 18, 10, 'A-02-02', TRUE),
    ('AF-001',        'Oro filtras universalus',        'Standartinis oro filtras',     'Mann',     'Filtrai',        8.00,  18.00, 20,  8, 'A-02-03', TRUE),
    ('CF-001',        'Salono filtras',                 'Anglinis salono filtras',      'Bosch',    'Filtrai',       10.00,  22.00, 15,  6, 'A-02-04', TRUE),
    ('OIL-5W30-1L',   'Variklinis tepalas 5W-30',       'Sintetinis, 1L',               'Castrol',  'Tepalai',        8.00,  15.00, 60, 20, 'B-01-01', TRUE),
    ('OIL-5W30-5L',   'Variklinis tepalas 5W-30 (5L)',  'Sintetinis, 5L kanistras',     'Castrol',  'Tepalai',       35.00,  60.00, 12,  5, 'B-01-02', TRUE),
    ('OIL-5W40-5L',   'Variklinis tepalas 5W-40 (5L)',  'Sintetinis, 5L kanistras',     'Mobil',    'Tepalai',       38.00,  65.00,  8,  5, 'B-01-03', TRUE),
    ('BF-DOT4-1L',    'Stabdžių skystis DOT4',          'Stabdžių skystis, 1L',         'ATE',      'Stabdžiai',      7.00,  15.00, 20,  8, 'B-02-01', TRUE),
    ('AK-70AH',       'Akumuliatorius 70Ah',            'Automobilinis akumuliatorius', 'Varta',    'Elektronika',   65.00, 110.00,  6,  3, 'C-01-01', TRUE),
    ('AK-60AH',       'Akumuliatorius 60Ah',            'Automobilinis akumuliatorius', 'Varta',    'Elektronika',   55.00,  95.00,  8,  3, 'C-01-02', TRUE),
    ('SP-TOY-001',    'Žvakė (1 vnt.)',                 'Uždegimo žvakė',               'NGK',      'Elektronika',    4.00,  10.00, 40, 16, 'C-02-01', TRUE),
    ('BELT-TOY-001',  'Generatoriaus diržas',           'Toyota Corolla',               'Gates',    'Variklis',      18.00,  35.00,  4,  2, 'D-01-01', TRUE),
    ('WP-TOY-001',    'Vandens pompa',                  'Toyota Corolla',               'Aisin',    'Variklis',      55.00, 100.00,  3,  2, 'D-01-02', TRUE),
    ('SHOCK-VW-G6',   'Amortizatorius VW Golf 6',       'Priekinis',                    'Bilstein', 'Pakaba',        60.00, 110.00,  4,  2, 'E-01-01', TRUE),
    ('TIRE-205-55',   'Padanga 205/55 R16',             'Vasarinė padanga',             'Michelin', 'Padangos',      70.00, 120.00, 16,  8, 'F-01-01', TRUE),
    ('WIPER-24',      'Valytuvas 24"',                  'Priekinis valytuvas',          'Bosch',    'Eksploatacija',  6.00,  14.00, 24, 10, 'G-01-01', TRUE);

-- =====================================================
-- 7. TIEKĖJAI (papildomi)
-- =====================================================
INSERT INTO suppliers (name, contact_person, phone, email, address, notes) VALUES
                                                                               ('Inter Cars Lietuva',   'Rimas Rimkus',   '+37052123456', 'vilnius@intercars.lt', 'Verkių g. 44, Vilnius', 'Didmeninė prekyba'),
                                                                               ('Autoaibė UAB',         'Daiva Daivaitė', '+37052789012', 'info@autoaibe.lt',     'Ukmergės g. 280, Vilnius','Originalios dalys'),
                                                                               ('Bosch Service Partner','Karolis Karolis','+37052345678', 'partner@bosch.lt',     'Pramonės g. 10, Vilnius','Bosch produkcija')
    ON CONFLICT DO NOTHING;

-- =====================================================
-- 8. TIEKĖJŲ IR DALIŲ RYŠIAI (pagal pavadinimus)
-- =====================================================
INSERT INTO supplier_parts (supplier_id, part_id, supplier_part_number, lead_time_days, supplier_price)
SELECT s.id, p.id, x.supplier_part_number, x.lead_time_days, x.supplier_price
FROM (VALUES
          ('Inter Cars Lietuva',    'OF-TOY-001',    'IC-OF-TOY-001', 1, 5.50),
          ('Inter Cars Lietuva',    'OF-VW-001',     'IC-OF-VW-001',  1, 4.80),
          ('Autoaibė UAB',          'AK-70AH',       'AA-AK-70AH',    2, 62.00),
          ('Autoaibė UAB',          'AK-60AH',       'AA-AK-60AH',    2, 52.00),
          ('Bosch Service Partner', 'BP-TOY-COR-18', 'BS-BP-TOY-18',  3, 33.00),
          ('Bosch Service Partner', 'CF-001',        'BS-CF-001',     3, 9.50)
     ) AS x(supplier_name, part_number, supplier_part_number, lead_time_days, supplier_price)
         JOIN suppliers s ON s.name = x.supplier_name
         JOIN parts p ON p.part_number = x.part_number;

-- =====================================================
-- 9. SERVISO UŽSAKYMAI (naudojam order_number + license_plate)
-- =====================================================
INSERT INTO service_orders (order_number, car_id, status, description, diagnosis,
                            mileage_at_service, scheduled_at, started_at, completed_at,
                            estimated_cost, total_cost, paid, created_by, created_at)
SELECT x.order_number, c.id, x.status::order_status, x.description, x.diagnosis,
       x.mileage_at_service, x.scheduled_at::timestamp, x.started_at::timestamp, x.completed_at::timestamp,
    x.estimated_cost, x.total_cost, x.paid, u.id, x.created_at::timestamp
FROM (VALUES
          ('SO-2026-0001', 'ABC123', 'DONE',         'Rutininė priežiūra',  'Tepalai ir filtrai pakeisti',
           125000, '2026-01-15 09:00:00', '2026-01-15 09:15:00', '2026-01-15 11:00:00',
           120.00, 119.00, TRUE,  'priemejas',   '2026-01-10 14:30:00'),
          ('SO-2026-0002', 'DEF456', 'DONE',         'Stabdžių patikra',    'Priekinės kaladėlės susidėvėjusios',
           85000,  '2026-01-20 10:00:00', '2026-01-20 10:10:00', '2026-01-20 12:30:00',
           150.00, 145.00, TRUE,  'priemejas',   '2026-01-18 09:00:00'),
          ('SO-2026-0003', 'GHI789', 'DONE',         'Metinė apžiūra',      'Visos sistemos tvarkingos',
           145000, '2026-02-05 08:30:00', '2026-02-05 08:40:00', '2026-02-05 10:00:00',
           80.00,  80.00,  TRUE,  'priemejas',   '2026-02-01 16:00:00'),
          ('SO-2026-0004', 'MNO345', 'DONE',         'Triukšmas važiuojant','Amortizatoriai susidėvėję',
           95000,  '2026-02-10 11:00:00', '2026-02-10 11:15:00', '2026-02-10 15:00:00',
           220.00, 230.00, FALSE, 'priemejas',   '2026-02-08 10:00:00'),
          ('SO-2026-0005', 'AA1000', 'DONE',         'Tepalų keitimas',     'Tepalai pakeisti',
           60000,  '2026-02-15 09:00:00', '2026-02-15 09:10:00', '2026-02-15 10:30:00',
           90.00,  88.00,  FALSE, 'vadybininkas','2026-02-12 12:00:00'),
          ('SO-2026-0006', 'XYZ789', 'IN_PROGRESS',  'Variklio darbo problema','Tikrinama kuro sistema',
           210000, '2026-03-01 09:00:00', '2026-03-01 09:30:00', NULL,
           180.00, 175.00, FALSE, 'priemejas',   '2026-02-28 17:00:00'),
          ('SO-2026-0007', 'STU901', 'IN_PROGRESS',  'Stabdžių keitimas ir geometrija','Kaladėlės keičiamos',
           195000, '2026-03-02 08:00:00', '2026-03-02 08:15:00', NULL,
           200.00, 190.00, FALSE, 'priemejas',   '2026-03-01 10:00:00'),
          ('SO-2026-0008', 'BCD567', 'IN_PROGRESS',  'Padangų keitimas ir balansavimas','Sezoninis keitimas',
           70000,  '2026-03-03 14:00:00', '2026-03-03 14:05:00', NULL,
           160.00, 160.00, FALSE, 'priemejas',   '2026-03-02 15:00:00'),
          ('SO-2026-0009', 'JKL012', 'WAITING_PARTS','Stabdžių sistemos remontas','Reikia naujų diskų',
           230000, '2026-03-04 09:00:00', '2026-03-04 09:20:00', NULL,
           320.00, 310.00, FALSE, 'priemejas',   '2026-03-03 11:00:00'),
          ('SO-2026-0010', 'KLM456', 'WAITING_PARTS','Variklio diagnostika','Laukiama vandens pompos',
           150000, '2026-03-05 10:00:00', '2026-03-05 10:15:00', NULL,
           250.00, 240.00, FALSE, 'vadybininkas','2026-03-04 09:00:00'),
          ('SO-2026-0011', 'PQR678', 'SCHEDULED',    'Akumuliatoriaus keitimas', NULL,
           160000, '2026-03-10 09:00:00', NULL, NULL,
           120.00, 0.00, FALSE, 'priemejas',   '2026-03-06 14:00:00'),
          ('SO-2026-0012', 'EFG890', 'SCHEDULED',    'Kondicionieriaus pildymas', NULL,
           110000, '2026-03-11 13:00:00', NULL, NULL,
           90.00,  0.00, FALSE, 'priemejas',   '2026-03-07 10:00:00'),
          ('SO-2026-0013', 'AA1001', 'NEW',          'Įmonės parko priežiūra', NULL,
           58000,  NULL, NULL, NULL,
           150.00, 0.00, FALSE, 'priemejas',   '2026-03-08 16:00:00'),
          ('SO-2026-0014', 'WXY678', 'NEW',          'Priekinės pakabos patikra', NULL,
           130000, NULL, NULL, NULL,
           50.00,  0.00, FALSE, 'priemejas',   '2026-03-09 08:00:00'),
          ('SO-2026-0015', 'AA1003', 'CANCELLED',    'Klientas atšaukė vizitą', NULL,
           75000,  '2026-03-01 10:00:00', NULL, NULL,
           100.00, 0.00, FALSE, 'priemejas',   '2026-02-28 14:00:00')
     ) AS x(order_number, license_plate, status, description, diagnosis,
            mileage_at_service, scheduled_at, started_at, completed_at,
            estimated_cost, total_cost, paid, created_by_username, created_at)
         JOIN cars c ON c.license_plate = x.license_plate
         JOIN users u ON u.username = x.created_by_username;

-- =====================================================
-- 10. UŽSAKYMŲ PASLAUGOS (pagal order_number + service code + mechanic name)
-- =====================================================
INSERT INTO order_services (order_id, service_id, mechanic_id, hours_spent, price, notes)
SELECT so.id, s.id, m.id, x.hours_spent, x.price, x.notes
FROM (VALUES
          ('SO-2026-0001', 'OIL-CHG',    'Andrius',  1.00, 60.00, 'Tepalai 5W-30'),
          ('SO-2026-0001', 'AIR-FILT',   'Andrius',  0.50, 25.00, NULL),
          ('SO-2026-0001', 'CABIN-FILT', 'Andrius',  0.50, 30.00, NULL),
          ('SO-2026-0002', 'BRAKE-PAD',  'Tomas',    1.50, 80.00, 'Priekinės kaladėlės'),
          ('SO-2026-0002', 'SUSP-DIAG',  'Tomas',    0.75, 35.00, NULL),
          ('SO-2026-0003', 'DIAG',       'Giedrius', 0.50, 40.00, NULL),
          ('SO-2026-0003', 'ENG-DIAG',   'Giedrius', 0.75, 40.00, NULL),
          ('SO-2026-0004', 'SUSP-DIAG',  'Tomas',    1.00, 35.00, 'Nustatytas gedimas'),
          ('SO-2026-0004', 'ALIGN',      'Tomas',    1.50, 70.00, 'Geometrija po keitimo'),
          ('SO-2026-0005', 'OIL-CHG',    'Andrius',  1.00, 60.00, NULL),
          ('SO-2026-0005', 'CABIN-FILT', 'Andrius',  0.50, 28.00, NULL),
          ('SO-2026-0006', 'DIAG',       'Giedrius', 1.00, 40.00, 'Klaidų nuskaitymas'),
          ('SO-2026-0006', 'ENG-DIAG',   'Giedrius', 1.00, 60.00, 'Kuro sistemos tikrinimas'),
          ('SO-2026-0007', 'BRAKE-PAD',  'Tomas',    1.50, 80.00, NULL),
          ('SO-2026-0007', 'BRAKE-FLUID','Tomas',    1.00, 55.00, NULL),
          ('SO-2026-0007', 'ALIGN',      'Tomas',    1.50, 70.00, NULL),
          ('SO-2026-0008', 'TIRE-CHG',   'Saulius',  1.00, 50.00, NULL),
          ('SO-2026-0008', 'TIRES-BAL',  'Saulius',  0.75, 40.00, NULL),
          ('SO-2026-0009', 'BRAKE-PAD',  'Tomas',    1.50, 80.00, 'Laukiama diskų'),
          ('SO-2026-0009', 'BRAKE-FLUID','Tomas',    1.00, 55.00, NULL),
          ('SO-2026-0010', 'ENG-DIAG',   'Giedrius', 1.00, 60.00, NULL),
          ('SO-2026-0010', 'SUSP-DIAG',  'Giedrius', 0.75, 35.00, NULL),
          ('SO-2026-0011', 'BATT-CHG',   'Giedrius', 0.30, 20.00, NULL),
          ('SO-2026-0012', 'AC-SERV',    'Giedrius', 1.00, 90.00, NULL),
          ('SO-2026-0013', 'OIL-CHG',    'Andrius',  1.00, 60.00, NULL),
          ('SO-2026-0013', 'AIR-FILT',   'Andrius',  0.50, 25.00, NULL),
          ('SO-2026-0014', 'SUSP-DIAG',  'Tomas',    0.75, 35.00, NULL)
     ) AS x(order_number, service_code, mechanic_name, hours_spent, price, notes)
         JOIN service_orders so ON so.order_number = x.order_number
         JOIN services s ON s.code = x.service_code
         LEFT JOIN mechanics m ON m.first_name = x.mechanic_name;

-- =====================================================
-- 11. UŽSAKYMŲ DALYS
-- =====================================================
INSERT INTO order_parts (order_id, part_id, quantity, unit_price, notes)
SELECT so.id, p.id, x.quantity, x.unit_price, x.notes
FROM (VALUES
          ('SO-2026-0001', 'OIL-5W30-1L',   4, 15.00, 'Castrol 5W-30 4L'),
          ('SO-2026-0001', 'OF-TOY-001',    1, 14.00, NULL),
          ('SO-2026-0001', 'AF-001',        1, 18.00, NULL),
          ('SO-2026-0001', 'CF-001',        1, 22.00, NULL),
          ('SO-2026-0002', 'BP-TOY-COR-18', 1, 65.00, 'Priekinės kaladėlės'),
          ('SO-2026-0004', 'SHOCK-VW-G6',   2, 110.00,'Bilstein priekiniai'),
          ('SO-2026-0005', 'OIL-5W30-5L',   1, 60.00, '5L kanistras'),
          ('SO-2026-0005', 'CF-001',        1, 22.00, NULL),
          ('SO-2026-0006', 'SP-TOY-001',    4, 10.00, 'NGK žvakės'),
          ('SO-2026-0007', 'BF-DOT4-1L',    1, 15.00, NULL),
          ('SO-2026-0008', 'TIRE-205-55',   4, 120.00,'Michelin'),
          ('SO-2026-0009', 'BP-TOY-COR-18', 1, 65.00, 'Laukiama papildomai'),
          ('SO-2026-0010', 'WP-TOY-001',    1, 100.00,'Laukiama originalios'),
          ('SO-2026-0011', 'AK-60AH',       1, 95.00, NULL),
          ('SO-2026-0013', 'OIL-5W30-5L',   1, 60.00, NULL),
          ('SO-2026-0013', 'AF-001',        1, 18.00, NULL)
     ) AS x(order_number, part_number, quantity, unit_price, notes)
         JOIN service_orders so ON so.order_number = x.order_number
         JOIN parts p ON p.part_number = x.part_number;

-- =====================================================
-- 12. SĄSKATOS (INVOICES)
-- =====================================================
-- Paaiškinimas: customer_id imamas iš car.customer
;

-- PASTABA: čia customer_id paimtas iš car per JOIN žemiau
-- (jei nori tiksliau, gali naudoti UPDATE arba papildomą JOIN)

-- Alternatyva – tiesioginis INSERT su subquery:
-- (jei pirmiau nepavyko, paleisk šį)
DELETE FROM invoices WHERE invoice_number IN
                           ('INV-2026-00001','INV-2026-00002','INV-2026-00003','INV-2026-00004','INV-2026-00005');

INSERT INTO invoices (invoice_number, order_id, customer_id, status,
                      subtotal, vat_amount, total, issued_at, due_date, paid_at)
SELECT x.invoice_number, so.id, c.id, x.status::invoice_status,
    x.subtotal, x.vat_amount, x.total,
       x.issued_at::timestamp, x.due_date::date, x.paid_at::timestamp
FROM (VALUES
          ('INV-2026-00001', 'SO-2026-0001', 'PAID',   119.00, 24.99, 143.99, '2026-01-15 11:00:00', '2026-01-29', '2026-01-18 10:00:00'),
          ('INV-2026-00002', 'SO-2026-0002', 'PAID',   145.00, 30.45, 175.45, '2026-01-20 12:30:00', '2026-02-03', '2026-01-22 14:00:00'),
          ('INV-2026-00003', 'SO-2026-0003', 'PAID',    80.00, 16.80,  96.80, '2026-02-05 10:00:00', '2026-02-19', '2026-02-06 09:00:00'),
          ('INV-2026-00004', 'SO-2026-0004', 'ISSUED', 230.00, 48.30, 278.30, '2026-02-10 15:00:00', '2026-02-24', NULL),
          ('INV-2026-00005', 'SO-2026-0005', 'ISSUED',  88.00, 18.48, 106.48, '2026-02-15 10:30:00', '2026-03-01', NULL)
     ) AS x(invoice_number, order_number, status, subtotal, vat_amount, total, issued_at, due_date, paid_at)
         JOIN service_orders so ON so.order_number = x.order_number
         JOIN cars car ON car.id = so.car_id
         JOIN customers c ON c.id = car.customer_id;

-- =====================================================
-- 13. REZERVACIJOS
-- =====================================================
INSERT INTO appointments (customer_id, car_id, mechanic_id, scheduled_at,
                          duration_minutes, status, notes)
SELECT c.id, car.id, m.id,
       x.scheduled_at::timestamp, x.duration_minutes,
       x.status::appointment_status, x.notes
FROM (VALUES
          ('jonas.jonaitis@mail.lt',  'ABC123', 'Andrius',  '2026-03-15 09:00:00', 90,  'CONFIRMED', 'Tepalų keitimas'),
          ('petras.petraitis@mail.lt','DEF456', 'Tomas',    '2026-03-15 11:00:00', 60,  'CONFIRMED', 'Stabdžių patikra'),
          ('ona.onaite@gmail.com',    'MNO345', 'Giedrius', '2026-03-16 10:00:00', 120, 'PENDING',   'Variklio diagnostika'),
          ('maryte@mail.lt',          'PQR678', 'Andrius',  '2026-03-16 14:00:00', 60,  'PENDING',   'Tepalų keitimas'),
          ('info@autotrade.lt',       'AA1000', 'Tomas',    '2026-03-17 08:00:00', 180, 'CONFIRMED', 'Įmonės parkas #01'),
          ('info@autotrade.lt',       'AA1001', 'Tomas',    '2026-03-17 11:00:00', 180, 'CONFIRMED', 'Įmonės parkas #02'),
          ('rasa.rasaite@mail.lt',    'HIJ123', 'Giedrius', '2026-03-18 09:00:00', 60,  'PENDING',   'Naujo kliento vizitas'),
          ('mindaugas.m@mail.lt',     'TUV345', 'Andrius',  '2026-03-19 10:00:00', 90,  'CONFIRMED', 'Hibrido patikra'),
          ('tomas@mail.lt',           'BCD567', 'Tomas',    '2026-03-20 13:00:00', 60,  'PENDING',   'Stabdžių skysčio keitimas'),
          ('info@greitas.lt',         'KLM456', 'Saulius',  '2026-03-21 08:00:00', 240, 'CONFIRMED', 'Krovininio aptarnavimas')
     ) AS x(customer_email, license_plate, mechanic_name, scheduled_at, duration_minutes, status, notes)
         JOIN customers c ON c.email = x.customer_email
         JOIN cars car ON car.license_plate = x.license_plate
         LEFT JOIN mechanics m ON m.first_name = x.mechanic_name;

-- =====================================================
-- 14. ATSILIEPIMAI
-- =====================================================
INSERT INTO reviews (order_id, customer_id, rating, comment)
SELECT so.id, car.customer_id, x.rating, x.comment
FROM (VALUES
          ('SO-2026-0001', 5, 'Puikus servisas, greitai ir kokybiškai!'),
          ('SO-2026-0002', 5, 'Rekomenduoju, profesionalūs meistrai.'),
          ('SO-2026-0003', 4, 'Viskas gerai, bet reikėjo palaukti eilėje.'),
          ('SO-2026-0004', 5, 'Sutvarkė triukšmą, dabar važiuoja tyliai.'),
          ('SO-2026-0005', 4, 'Įmonės parkui aptarnavimas greitas.')
     ) AS x(order_number, rating, comment)
         JOIN service_orders so ON so.order_number = x.order_number
         JOIN cars car ON car.id = so.car_id;

-- =====================================================
-- 15. SEKŲ ATNAUJINIMAS (kad nauji įrašai negautų konflikto)
-- =====================================================
SELECT setval(pg_get_serial_sequence('users', 'id'),           COALESCE((SELECT MAX(id) FROM users), 1));
SELECT setval(pg_get_serial_sequence('customers', 'id'),       COALESCE((SELECT MAX(id) FROM customers), 1));
SELECT setval(pg_get_serial_sequence('cars', 'id'),            COALESCE((SELECT MAX(id) FROM cars), 1));
SELECT setval(pg_get_serial_sequence('mechanics', 'id'),       COALESCE((SELECT MAX(id) FROM mechanics), 1));
SELECT setval(pg_get_serial_sequence('services', 'id'),        COALESCE((SELECT MAX(id) FROM services), 1));
SELECT setval(pg_get_serial_sequence('parts', 'id'),           COALESCE((SELECT MAX(id) FROM parts), 1));
SELECT setval(pg_get_serial_sequence('suppliers', 'id'),       COALESCE((SELECT MAX(id) FROM suppliers), 1));
SELECT setval(pg_get_serial_sequence('supplier_parts', 'id'),  COALESCE((SELECT MAX(id) FROM supplier_parts), 1));
SELECT setval(pg_get_serial_sequence('service_orders', 'id'),  COALESCE((SELECT MAX(id) FROM service_orders), 1));
SELECT setval(pg_get_serial_sequence('order_services', 'id'),  COALESCE((SELECT MAX(id) FROM order_services), 1));
SELECT setval(pg_get_serial_sequence('order_parts', 'id'),     COALESCE((SELECT MAX(id) FROM order_parts), 1));
SELECT setval(pg_get_serial_sequence('invoices', 'id'),        COALESCE((SELECT MAX(id) FROM invoices), 1));
SELECT setval(pg_get_serial_sequence('appointments', 'id'),    COALESCE((SELECT MAX(id) FROM appointments), 1));
SELECT setval(pg_get_serial_sequence('reviews', 'id'),         COALESCE((SELECT MAX(id) FROM reviews), 1));