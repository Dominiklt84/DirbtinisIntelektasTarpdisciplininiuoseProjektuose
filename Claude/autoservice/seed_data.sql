-- ============================================================
-- Automobilių serviso testiniai duomenys (PostgreSQL) — schema v2
-- ============================================================
-- Paleidimas (po schema.sql):
--   psql -d autoservice_db -f seed_data.sql
--
-- Skriptas vykdomas vienoje transakcijoje: jei įvyksta klaida, nieko neįrašoma.
-- Pakartotinai paleisti ant jau užpildytos DB negalima (dubliuosis ID).
-- Norėdami perkrauti duomenis, atkomentuokite TRUNCATE žemiau
-- (ĮSPĖJIMAS: ištrina VISUS duomenis iš šių lentelių).
-- ============================================================

SET client_encoding = 'UTF8';

BEGIN;

-- TRUNCATE TABLE payment, invoice, order_status_history, appointment,
--                order_service, order_part, service_order, employee_service_type,
--                service_type, part, employee, vehicle, client
--     RESTART IDENTITY CASCADE;

-- ------------------------------------------------------------
-- Klientai (7 aktyvūs, 1 deaktyvuotas)
-- Lina Grigaitė (id=7) neturi automobilių — tinka LEFT JOIN testavimui
-- ------------------------------------------------------------
INSERT INTO client (id, first_name, last_name, phone, email, address, is_active, created_at) VALUES
                                                                                                 (1, 'Jonas',    'Jonaitis',        '+37060011111', 'jonas.jonaitis@example.lt',        'Vilnius, Gedimino pr. 10',   TRUE,  NOW() - INTERVAL '400 days'),
                                                                                                 (2, 'Petras',   'Petraitis',       '+37060022222', 'petras.petraitis@example.lt',      'Kaunas, Laisvės al. 25',     TRUE,  NOW() - INTERVAL '320 days'),
                                                                                                 (3, 'Ona',      'Kazlauskienė',    '+37060033333', 'ona.kazlauskiene@example.lt',      'Klaipėda, Taikos pr. 5',     TRUE,  NOW() - INTERVAL '250 days'),
                                                                                                 (4, 'Tomas',    'Vaitkus',         '+37060044444', 'tomas.vaitkus@example.lt',         'Vilnius, Ukmergės g. 40',    TRUE,  NOW() - INTERVAL '180 days'),
                                                                                                 (5, 'Rūta',     'Stankevičiūtė',   '+37060055555', 'ruta.stankeviciute@example.lt',    'Šiauliai, Vilniaus g. 100',  TRUE,  NOW() - INTERVAL '120 days'),
                                                                                                 (6, 'Mindaugas','Butkus',          '+37060066666', NULL,                               'Panevėžys, Respublikos g. 8',TRUE,  NOW() - INTERVAL '90 days'),
                                                                                                 (7, 'Lina',     'Grigaitė',        '+37060077777', 'lina.grigaite@example.lt',         'Vilnius, Konstitucijos pr. 3',TRUE, NOW() - INTERVAL '10 days'),
                                                                                                 (8, 'Andrius',  'Mockus',          '+37060088888', 'andrius.mockus@example.lt',        'Alytus, Pulko g. 12',        FALSE, NOW() - INTERVAL '700 days');

-- ------------------------------------------------------------
-- Automobiliai (9 aktyvūs, 1 deaktyvuotas)
-- ------------------------------------------------------------
INSERT INTO vehicle (id, client_id, make, model, manufacture_year, vin, license_plate, color, mileage_km, is_active) VALUES
                                                                                                                         (1,  1, 'Audi',          'A4',      2015, 'WAUZZZ8K9FA123456', 'ABC123', 'Juoda',     187000, TRUE),
                                                                                                                         (2,  1, 'Volkswagen',    'Golf',    2018, 'WVWZZZAUZJP234567', 'DEF456', 'Balta',      98000, TRUE),
                                                                                                                         (3,  2, 'BMW',           '320d',    2016, 'WBA8E11050K345678', 'GHI789', 'Mėlyna',    165000, TRUE),
                                                                                                                         (4,  3, 'Toyota',        'Corolla', 2020, 'SB1ZS3JE00E456789', 'JKL012', 'Sidabrinė',  54000, TRUE),
                                                                                                                         (5,  4, 'Škoda',         'Octavia', 2017, 'TMBJJ7NE5H0567890', 'MNO345', 'Pilka',     142000, TRUE),
                                                                                                                         (6,  4, 'Ford',          'Focus',   2013, 'WF0XXXGCDXDA67890', 'PQR678', 'Raudona',   215000, TRUE),
                                                                                                                         (7,  5, 'Volvo',         'XC60',    2019, 'YV1UZA1USK1678901', 'STU901', 'Juoda',      76000, TRUE),
                                                                                                                         (8,  6, 'Opel',          'Astra',   2012, 'W0LPD6EF4C8789012', 'VWX234', 'Žalia',     248000, TRUE),
                                                                                                                         (9,  2, 'Mercedes-Benz', 'C220',    2021, 'WDD2050421R890123', 'YZA567', 'Balta',      38000, TRUE),
                                                                                                                         (10, 8, 'Renault',       'Megane',  2010, 'VF1BM0F0H39901234', 'BCD890', 'Pilka',     289000, FALSE);

-- ------------------------------------------------------------
-- Darbuotojai (5 aktyvūs, 1 deaktyvuotas)
-- ------------------------------------------------------------
INSERT INTO employee (id, first_name, last_name, position, phone, email, is_active, hired_date) VALUES
                                                                                                    (1, 'Darius',   'Kavaliauskas', 'Vyriausiasis mechanikas', '+37061100001', 'darius.kavaliauskas@autoservice.lt', TRUE,  '2015-03-01'),
                                                                                                    (2, 'Vytautas', 'Rimkus',       'Mechanikas',              '+37061100002', 'vytautas.rimkus@autoservice.lt',     TRUE,  '2018-06-15'),
                                                                                                    (3, 'Egidijus', 'Balčiūnas',    'Auto elektrikas',         '+37061100003', 'egidijus.balciunas@autoservice.lt',  TRUE,  '2019-09-01'),
                                                                                                    (4, 'Saulius',  'Petrauskas',   'Padangų specialistas',    '+37061100004', 'saulius.petrauskas@autoservice.lt',  TRUE,  '2021-04-12'),
                                                                                                    (5, 'Gintarė',  'Žukauskaitė',  'Administratorė',          '+37061100005', 'gintare.zukauskaite@autoservice.lt', TRUE,  '2020-01-20'),
                                                                                                    (6, 'Rolandas', 'Černius',      'Mechanikas',              '+37061100006', NULL,                                 FALSE, '2012-05-07');

-- ------------------------------------------------------------
-- Atsarginės dalys
-- Žemo likučio dalys (quantity_in_stock <= min_stock_level): id 6, 9, 11
-- ------------------------------------------------------------
INSERT INTO part (id, sku, name, manufacturer, unit, price, quantity_in_stock, min_stock_level, is_active) VALUES
                                                                                                               (1,  'OIL-5W30-5L',  'Variklio alyva 5W30 (5 l)',            'Castrol',      'vnt',  39.90, 24,  8, TRUE),
                                                                                                               (2,  'FLT-OIL-001',  'Tepalo filtras',                       'Mann-Filter',  'vnt',   8.50, 40, 10, TRUE),
                                                                                                               (3,  'FLT-AIR-001',  'Oro filtras',                          'Bosch',        'vnt',  12.90, 18,  6, TRUE),
                                                                                                               (4,  'FLT-CAB-001',  'Salono filtras',                       'Mahle',        'vnt',  14.50, 15,  5, TRUE),
                                                                                                               (5,  'BRK-PAD-F01',  'Priekinės stabdžių kaladėlės (kompl.)','Brembo',       'kompl.',54.00,  8,  4, TRUE),
                                                                                                               (6,  'BRK-DSC-F01',  'Priekiniai stabdžių diskai (pora)',    'ATE',          'pora', 98.00,  3,  4, TRUE),
                                                                                                               (7,  'SPK-PLG-001',  'Uždegimo žvakė',                       'NGK',          'vnt',   7.20, 32, 12, TRUE),
                                                                                                               (8,  'BAT-60AH',     'Akumuliatorius 60 Ah',                 'Varta',        'vnt', 109.00,  5,  3, TRUE),
                                                                                                               (9,  'WPR-BLD-001',  'Valytuvų šepetėliai (pora)',           'Bosch',        'pora', 19.90,  2,  5, TRUE),
                                                                                                               (10, 'CLN-FLD-5L',   'Aušinimo skystis (5 l)',               'Prestone',     'vnt',  16.50, 12,  4, TRUE),
                                                                                                               (11, 'BLT-TIM-KIT',  'Paskirstymo diržo komplektas',         'Gates',        'kompl.',139.00, 0,  2, TRUE),
                                                                                                               (12, 'BLB-H7',       'Lemputė H7',                           'Philips',      'vnt',   6.80, 50, 15, TRUE),
                                                                                                               (13, 'FLT-OLD-001',  'Tepalo filtras (nebegaminamas modelis)','Mann-Filter', 'vnt',   7.00,  0,  0, FALSE);

-- ------------------------------------------------------------
-- Paslaugų tipai (kainoraštis)
-- ------------------------------------------------------------
INSERT INTO service_type (id, name, description, base_price, estimated_duration_minutes, is_active) VALUES
                                                                                                        (1,  'Alyvos ir tepalo filtro keitimas',   'Variklio alyvos ir tepalo filtro pakeitimas',       35.00,  45, TRUE),
                                                                                                        (2,  'Stabdžių kaladėlių keitimas',        'Vienos ašies stabdžių kaladėlių keitimas',          60.00,  90, TRUE),
                                                                                                        (3,  'Stabdžių diskų keitimas',            'Vienos ašies stabdžių diskų keitimas',              80.00, 120, TRUE),
                                                                                                        (4,  'Kompiuterinė diagnostika',           'Klaidų kodų nuskaitymas ir analizė',                30.00,  40, TRUE),
                                                                                                        (5,  'Padangų montavimas ir balansavimas', 'Keturių ratų montavimas ir balansavimas',           40.00,  60, TRUE),
                                                                                                        (6,  'Akumuliatoriaus keitimas',           'Akumuliatoriaus pakeitimas ir įkrovimo patikra',    15.00,  20, TRUE),
                                                                                                        (7,  'Paskirstymo diržo keitimas',         'Paskirstymo diržo komplekto keitimas',             220.00, 240, TRUE),
                                                                                                        (8,  'Pasiruošimas techninei apžiūrai',    'Visų sistemų patikra prieš techninę apžiūrą',       45.00,  60, TRUE),
                                                                                                        (9,  'Oro kondicionieriaus pildymas',      'Kondicionieriaus sistemos patikra ir užpildymas',   55.00,  60, TRUE),
                                                                                                        (10, 'Ratų geometrijos reguliavimas',      'Ratų suvedimo kampų patikra ir reguliavimas',       50.00,  60, TRUE);

-- ------------------------------------------------------------
-- Darbuotojų specializacijos (M:N)
-- ------------------------------------------------------------
INSERT INTO employee_service_type (employee_id, service_type_id) VALUES
                                                                     (1, 1), (1, 2), (1, 3), (1, 4), (1, 7), (1, 8), (1, 10),
                                                                     (2, 1), (2, 2), (2, 3), (2, 6), (2, 7), (2, 9),
                                                                     (3, 4), (3, 6), (3, 9),
                                                                     (4, 5), (4, 10),
                                                                     (6, 1), (6, 2);

-- ------------------------------------------------------------
-- Remonto užsakymai
-- Sumos: bazė = dalys + paslaugos - nuolaida; PVM 21 % (HALF_UP); total = bazė + PVM
--
--  id | automobilis | būsena       | dalys  | paslaugos | nuolaida | PVM    | viso
--   1 | Audi A4     | COMPLETED    |  75.80 |   65.00   |  0.00    |  29.57 | 170.37
--   2 | BMW 320d    | COMPLETED    | 152.00 |  140.00   | 20.00    |  57.12 | 329.12
--   3 | Corolla     | COMPLETED    |   0.00 |   90.00   |  0.00    |  18.90 | 108.90
--   4 | Octavia     | IN_PROGRESS  | 155.50 |  220.00   |  0.00    |  78.86 | 454.36
--   5 | Volvo XC60  | IN_PROGRESS  | 109.00 |   45.00   |  0.00    |  32.34 | 186.34
--   6 | Golf        | NEW          |   0.00 |    0.00   |  0.00    |   0.00 |   0.00
--   7 | Opel Astra  | CANCELLED    |   0.00 |    0.00   |  0.00    |   0.00 |   0.00
--   8 | Mercedes C  | COMPLETED    |  48.40 |   90.00   | 10.00    |  26.96 | 155.36
--   9 | Audi A4     | COMPLETED    |  28.80 |   30.00   |  0.00    |  12.35 |  71.15
-- ------------------------------------------------------------
INSERT INTO service_order
(id, vehicle_id, employee_id, status, description, mileage_at_service,
 subtotal_parts, subtotal_services, discount_amount, tax_amount, total_price,
 created_at, updated_at, completed_at) VALUES
                                           (1, 1, 1, 'COMPLETED',   'Planinis techninis aptarnavimas',                   186500,
                                            75.80,  65.00,  0.00,  29.57, 170.37,
                                            NOW() - INTERVAL '20 days',  NOW() - INTERVAL '19 days',  NOW() - INTERVAL '19 days'),

                                           (2, 3, 2, 'COMPLETED',   'Priekinių stabdžių kaladėlių ir diskų keitimas',    164200,
                                            152.00, 140.00, 20.00, 57.12, 329.12,
                                            NOW() - INTERVAL '14 days',  NOW() - INTERVAL '13 days',  NOW() - INTERVAL '13 days'),

                                           (3, 4, 4, 'COMPLETED',   'Padangų keitimas į žiemines, ratų geometrija',      53800,
                                            0.00,   90.00,  0.00,  18.90, 108.90,
                                            NOW() - INTERVAL '11 days',  NOW() - INTERVAL '10 days',  NOW() - INTERVAL '10 days'),

                                           (4, 5, 2, 'IN_PROGRESS', 'Paskirstymo diržo keitimas',                        141800,
                                            155.50, 220.00, 0.00,  78.86, 454.36,
                                            NOW() - INTERVAL '2 days',   NOW() - INTERVAL '1 day',    NULL),

                                           (5, 7, 3, 'IN_PROGRESS', 'Akumuliatoriaus keitimas ir diagnostika',           75900,
                                            109.00, 45.00,  0.00,  32.34, 186.34,
                                            NOW() - INTERVAL '1 day',    NOW() - INTERVAL '3 hours',  NULL),

                                           (6, 2, 1, 'NEW',         'Pasiruošimas techninei apžiūrai',                   98000,
                                            0.00,   0.00,   0.00,  0.00,  0.00,
                                            NOW() - INTERVAL '2 hours',  NOW() - INTERVAL '2 hours',  NULL),

                                           (7, 8, 2, 'CANCELLED',   'Oro kondicionieriaus pildymas (klientas atsisakė)', 247800,
                                            0.00,   0.00,   0.00,  0.00,  0.00,
                                            NOW() - INTERVAL '7 days',   NOW() - INTERVAL '6 days',   NULL),

                                           (8, 9, 1, 'COMPLETED',   'Alyvos keitimas ir kondicionieriaus pildymas',      37500,
                                            48.40,  90.00,  10.00, 26.96, 155.36,
                                            NOW() - INTERVAL '6 days',   NOW() - INTERVAL '5 days',   NOW() - INTERVAL '5 days'),

                                           (9, 1, 2, 'COMPLETED',   'Uždegimo žvakių keitimas',                          172000,
                                            28.80,  30.00,  0.00,  12.35, 71.15,
                                            NOW() - INTERVAL '121 days', NOW() - INTERVAL '120 days', NOW() - INTERVAL '120 days');

-- ------------------------------------------------------------
-- Užsakymuose naudotos dalys (unit_price užfiksuota pridėjimo momentu)
-- ------------------------------------------------------------
INSERT INTO order_part (order_id, part_id, quantity, unit_price) VALUES
                                                                     (1, 1,  1,  39.90),
                                                                     (1, 2,  1,   8.50),
                                                                     (1, 3,  1,  12.90),
                                                                     (1, 4,  1,  14.50),
                                                                     (2, 5,  1,  54.00),
                                                                     (2, 6,  1,  98.00),
                                                                     (4, 11, 1, 139.00),
                                                                     (4, 10, 1,  16.50),
                                                                     (5, 8,  1, 109.00),
                                                                     (8, 1,  1,  39.90),
                                                                     (8, 2,  1,   8.50),
                                                                     (9, 7,  4,   7.20);

-- ------------------------------------------------------------
-- Užsakymuose atliktos paslaugos
-- ------------------------------------------------------------
INSERT INTO order_service (order_id, service_type_id, price) VALUES
                                                                 (1, 1,  35.00),
                                                                 (1, 4,  30.00),
                                                                 (2, 2,  60.00),
                                                                 (2, 3,  80.00),
                                                                 (3, 5,  40.00),
                                                                 (3, 10, 50.00),
                                                                 (4, 7, 220.00),
                                                                 (5, 6,  15.00),
                                                                 (5, 4,  30.00),
                                                                 (8, 1,  35.00),
                                                                 (8, 9,  55.00),
                                                                 (9, 4,  30.00);

-- ------------------------------------------------------------
-- Užsakymų būsenų istorija
-- ------------------------------------------------------------
INSERT INTO order_status_history (order_id, old_status, new_status, changed_by, changed_at) VALUES
-- užsakymas 1
(1, NULL,          'NEW',         1, NOW() - INTERVAL '20 days'),
(1, 'NEW',         'IN_PROGRESS', 1, NOW() - INTERVAL '20 days' + INTERVAL '2 hours'),
(1, 'IN_PROGRESS', 'COMPLETED',   1, NOW() - INTERVAL '19 days'),
-- užsakymas 2
(2, NULL,          'NEW',         2, NOW() - INTERVAL '14 days'),
(2, 'NEW',         'IN_PROGRESS', 2, NOW() - INTERVAL '14 days' + INTERVAL '1 hour'),
(2, 'IN_PROGRESS', 'COMPLETED',   2, NOW() - INTERVAL '13 days'),
-- užsakymas 3
(3, NULL,          'NEW',         4, NOW() - INTERVAL '11 days'),
(3, 'NEW',         'IN_PROGRESS', 4, NOW() - INTERVAL '11 days' + INTERVAL '30 minutes'),
(3, 'IN_PROGRESS', 'COMPLETED',   4, NOW() - INTERVAL '10 days'),
-- užsakymas 4
(4, NULL,          'NEW',         2, NOW() - INTERVAL '2 days'),
(4, 'NEW',         'IN_PROGRESS', 2, NOW() - INTERVAL '1 day'),
-- užsakymas 5
(5, NULL,          'NEW',         3, NOW() - INTERVAL '1 day'),
(5, 'NEW',         'IN_PROGRESS', 3, NOW() - INTERVAL '3 hours'),
-- užsakymas 6
(6, NULL,          'NEW',         1, NOW() - INTERVAL '2 hours'),
-- užsakymas 7
(7, NULL,          'NEW',         2, NOW() - INTERVAL '7 days'),
(7, 'NEW',         'CANCELLED',   5, NOW() - INTERVAL '6 days'),
-- užsakymas 8
(8, NULL,          'NEW',         1, NOW() - INTERVAL '6 days'),
(8, 'NEW',         'IN_PROGRESS', 1, NOW() - INTERVAL '6 days' + INTERVAL '1 hour'),
(8, 'IN_PROGRESS', 'COMPLETED',   1, NOW() - INTERVAL '5 days'),
-- užsakymas 9
(9, NULL,          'NEW',         2, NOW() - INTERVAL '121 days'),
(9, 'NEW',         'IN_PROGRESS', 2, NOW() - INTERVAL '121 days' + INTERVAL '1 hour'),
(9, 'IN_PROGRESS', 'COMPLETED',   2, NOW() - INTERVAL '120 days');

-- ------------------------------------------------------------
-- Sąskaitos (tik užbaigtiems užsakymams)
-- ------------------------------------------------------------
INSERT INTO invoice (id, order_id, amount, issued_date) VALUES
                                                            (1, 1, 170.37, CURRENT_DATE - 19),
                                                            (2, 2, 329.12, CURRENT_DATE - 13),
                                                            (3, 3, 108.90, CURRENT_DATE - 10),
                                                            (4, 8, 155.36, CURRENT_DATE - 5),
                                                            (5, 9,  71.15, CURRENT_DATE - 120);

-- ------------------------------------------------------------
-- Mokėjimai
--   sąskaita 1: apmokėta pilnai (PAID)
--   sąskaita 2: sumokėta 200.00 iš 329.12 (PARTIALLY_PAID, likutis 129.12)
--   sąskaita 3: apmokėta pilnai (PAID)
--   sąskaita 4: be mokėjimų (UNPAID)
--   sąskaita 5: apmokėta dviem mokėjimais (PAID)
-- ------------------------------------------------------------
INSERT INTO payment (invoice_id, amount, payment_method, paid_at) VALUES
                                                                      (1, 170.37, 'CARD',     NOW() - INTERVAL '19 days'),
                                                                      (2, 200.00, 'CARD',     NOW() - INTERVAL '13 days'),
                                                                      (3, 108.90, 'CASH',     NOW() - INTERVAL '10 days'),
                                                                      (5,  40.00, 'CASH',     NOW() - INTERVAL '120 days'),
                                                                      (5,  31.15, 'TRANSFER', NOW() - INTERVAL '118 days');

-- ------------------------------------------------------------
-- Vizitai (datos skaičiuojamos nuo šiandien, todėl visada aktualios)
-- ------------------------------------------------------------
INSERT INTO appointment (client_id, vehicle_id, appointment_date, appointment_time, status, notes) VALUES
                                                                                                       (1, 2,    CURRENT_DATE + 1,  '09:00', 'CONFIRMED', 'Pasiruošimas techninei apžiūrai'),
                                                                                                       (2, 9,    CURRENT_DATE + 2,  '11:30', 'SCHEDULED', 'Planinis aptarnavimas'),
                                                                                                       (3, 4,    CURRENT_DATE + 3,  '14:00', 'SCHEDULED', 'Ratų geometrijos patikra'),
                                                                                                       (7, NULL, CURRENT_DATE + 4,  '16:00', 'SCHEDULED', 'Konsultacija, automobilis dar neįregistruotas'),
                                                                                                       (5, 7,    CURRENT_DATE + 5,  '10:15', 'CONFIRMED', 'Stabdžių patikra'),
                                                                                                       (4, 6,    CURRENT_DATE + 7,  '08:30', 'SCHEDULED', 'Variklio diagnostika'),
                                                                                                       (6, 8,    CURRENT_DATE - 3,  '13:00', 'CANCELLED', 'Klientas atšaukė vizitą'),
                                                                                                       (1, 1,    CURRENT_DATE - 20, '09:00', 'COMPLETED', 'Planinis aptarnavimas');

-- ------------------------------------------------------------
-- Sekų sinchronizavimas (nes ID įrašėme rankiniu būdu).
-- Be šito kitas INSERT per Spring Boot API sukeltų "duplicate key" klaidą.
-- ------------------------------------------------------------
SELECT setval(pg_get_serial_sequence('client',        'id'), (SELECT MAX(id) FROM client));
SELECT setval(pg_get_serial_sequence('vehicle',       'id'), (SELECT MAX(id) FROM vehicle));
SELECT setval(pg_get_serial_sequence('employee',      'id'), (SELECT MAX(id) FROM employee));
SELECT setval(pg_get_serial_sequence('part',          'id'), (SELECT MAX(id) FROM part));
SELECT setval(pg_get_serial_sequence('service_type',  'id'), (SELECT MAX(id) FROM service_type));
SELECT setval(pg_get_serial_sequence('service_order', 'id'), (SELECT MAX(id) FROM service_order));
SELECT setval(pg_get_serial_sequence('invoice',       'id'), (SELECT MAX(id) FROM invoice));

COMMIT;

-- ------------------------------------------------------------
-- Greita patikra: kiek įrašų yra kiekvienoje lentelėje
-- ------------------------------------------------------------
SELECT 'client' AS lentele, COUNT(*) AS irasu FROM client
UNION ALL SELECT 'vehicle',               COUNT(*) FROM vehicle
UNION ALL SELECT 'employee',              COUNT(*) FROM employee
UNION ALL SELECT 'part',                  COUNT(*) FROM part
UNION ALL SELECT 'service_type',          COUNT(*) FROM service_type
UNION ALL SELECT 'employee_service_type', COUNT(*) FROM employee_service_type
UNION ALL SELECT 'service_order',         COUNT(*) FROM service_order
UNION ALL SELECT 'order_part',            COUNT(*) FROM order_part
UNION ALL SELECT 'order_service',         COUNT(*) FROM order_service
UNION ALL SELECT 'order_status_history',  COUNT(*) FROM order_status_history
UNION ALL SELECT 'invoice',               COUNT(*) FROM invoice
UNION ALL SELECT 'payment',               COUNT(*) FROM payment
UNION ALL SELECT 'appointment',           COUNT(*) FROM appointment;