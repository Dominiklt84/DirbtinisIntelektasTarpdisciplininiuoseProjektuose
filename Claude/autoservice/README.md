# Automobilių serviso sistema — backend (v2)

Spring Boot (Java 17) + PostgreSQL backend, pritaikytas prie patobulintos DB struktūros.

## Struktūra

```
src/main/java/com/autoservice/
├── entity/       JPA klasės: Client, Vehicle, Employee, Part, ServiceType,
│                 ServiceOrder, OrderPart, OrderService, OrderStatusHistory,
│                 Invoice, Payment, Appointment (+ Auditable bazė, enum'ai)
├── repository/   Spring Data JPA; @EntityGraph prieš LazyInitializationException
├── service/      Verslo logika: kainodara su PVM, sandėlis, statuso istorija, mokėjimai
├── controller/   REST API
├── dto/          Užklausų/atsakymų objektai (CreateOrderRequest, InvoiceResponse…)
├── config/       Jackson + Hibernate LAZY proxy konfigūracija
└── exception/    404 / 400 / 409 klaidų apdorojimas
```

## Kas pasikeitė pritaikant prie naujos schemos

| Sritis | Pakeitimas |
|--------|-----------|
| Trynimas | `delete()` pakeista į `deactivate()` — klientai, automobiliai, darbuotojai, dalys ir paslaugos deaktyvuojami (`is_active`), istorija išlieka |
| Auditas | `Auditable` bazinė klasė (`updated_at`); nauja `OrderStatusHistory` — kas ir kada keitė užsakymo būseną |
| Kainodara | Užsakymas skaičiuoja `subtotalParts`, `subtotalServices`, `discountAmount`, `taxAmount` (PVM iš `autoservice.vat-rate`), `totalPrice` |
| Mokėjimai | `invoice.paid` boolean pakeistas `Payment` lentele — daliniai mokėjimai, keli būdai; būsena skaičiuojama iš mokėjimų sumos |
| Sandėlis | `sku`, `unit`, `minStockLevel`; endpointas žemo likučio dalims; likutis grąžinamas pašalinus dalį iš užsakymo |
| Rida | `vehicle.mileageKm` + `serviceOrder.mileageAtService`; ridą leidžiama tik didinti |
| Specializacijos | `Employee ↔ ServiceType` M:N — kuris mechanikas ką gali atlikti |
| Apsaugos | Užbaigto/atšaukto užsakymo redaguoti nebegalima; sąskaita tik užbaigtam užsakymui; vizitas ne praeities datai; automobilis turi priklausyti klientui |

## Paleidimas

```bash
createdb autoservice_db
psql -d autoservice_db -f schema.sql
mvn spring-boot:run
```

Prisijungimo duomenis ir PVM tarifą keiskite `src/main/resources/application.properties`.

**Svarbu:** `ddl-auto=validate` — lenteles kuria `schema.sql`, ne Hibernate.
Schemoje yra trigeriai (`set_updated_at`) ir dalinių indeksų, kurių Hibernate
nesugeneruotų, todėl `update` režimo naudoti nerekomenduojama.

## Pagrindiniai endpointai

**Klientai / automobiliai**
```
GET    /api/clients?onlyActive=true
POST   /api/clients
PATCH  /api/clients/{id}/deactivate
POST   /api/vehicles/client/{clientId}
PATCH  /api/vehicles/{id}/mileage?mileageKm=125000
```

**Sandėlis / paslaugos**
```
GET    /api/parts/low-stock          # dalys, kurias reikia užsakyti
PATCH  /api/parts/{id}/stock?quantity=10
GET    /api/employees/by-service-type/{serviceTypeId}
POST   /api/employees/{id}/specializations/{serviceTypeId}
```

**Užsakymai**
```
POST   /api/orders                   # body: {vehicleId, employeeId, description, mileageAtService}
POST   /api/orders/{id}/parts?partId=1&quantity=2
DELETE /api/orders/{id}/parts/{orderPartId}     # grąžina kiekį į sandėlį
POST   /api/orders/{id}/services?serviceTypeId=1&price=45.00
PATCH  /api/orders/{id}/discount?amount=20.00
PATCH  /api/orders/{id}/status?status=COMPLETED&changedBy=3
GET    /api/orders/{id}/history       # būsenų auditas
```

**Sąskaitos / mokėjimai**
```
POST   /api/invoices/order/{orderId}  # tik COMPLETED užsakymui
POST   /api/invoices/{id}/payments    # body: {amount, paymentMethod}
POST   /api/invoices/{id}/pay-in-full?method=CARD
```
Atsakyme grąžinama `paymentStatus`: `UNPAID` / `PARTIALLY_PAID` / `PAID`.

**Vizitai**
```
GET    /api/appointments?date=2026-09-20
GET    /api/appointments?from=2026-09-16&to=2026-09-30
POST   /api/appointments/client/{clientId}?vehicleId=5
```

## Kiti žingsniai

- Autentifikacija (Spring Security + JWT)
- DTO sluoksnis visiems endpointams (dabar entity grąžinami tiesiogiai)
- Unit ir integraciniai testai (Testcontainers)
- Paginacija sąrašams
