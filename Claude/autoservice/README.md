# Automobilių serviso sistema — backend

Spring Boot (Java 17) + PostgreSQL backend automobilių serviso valdymui.

## Struktūra

```
src/main/java/com/autoservice/
├── entity/       JPA entity klasės (Client, Vehicle, Employee, Part, ServiceType,
│                 ServiceOrder, OrderPart, OrderService, Invoice, Appointment)
├── repository/   Spring Data JPA repozitorijos
├── service/      Verslo logika (kainų skaičiavimas, sandėlio kiekių valdymas)
├── controller/   REST API kontroleriai
└── exception/    Klaidų apdorojimas (404, 400)
```

DB schema (DDL) yra atskirame faile `schema.sql` — tai ta pati struktūra,
kurią atitinka JPA entity klasės (`ddl-auto=validate`, t.y. Hibernate
tikrina, ar entity atitinka jūsų paleistą schemą, bet pati jos nekuria).

## Paleidimas

1. Sukurkite PostgreSQL duomenų bazę:
   ```
   createdb autoservice_db
   psql -d autoservice_db -f schema.sql
   ```
2. `src/main/resources/application.properties` faile pakoreguokite
   prisijungimo duomenis (`spring.datasource.username/password`).
3. Paleiskite:
   ```
   mvn spring-boot:run
   ```
   Serveris pasileis ant `http://localhost:8080`.

   Jei norite, kad Hibernate pati sukurtų lenteles iš entity klasių
   (be `schema.sql`), pakeiskite `spring.jpa.hibernate.ddl-auto=update`.

## Pagrindiniai API endpointai

| Metodas | URL                                   | Paskirtis                          |
|---------|----------------------------------------|-------------------------------------|
| GET/POST | /api/clients                          | Klientai                            |
| GET/POST | /api/vehicles, /api/vehicles/client/{clientId} | Automobiliai                |
| GET/POST | /api/employees                        | Darbuotojai                         |
| GET/POST | /api/parts                            | Atsarginės dalys / sandėlis         |
| GET/POST | /api/service-types                    | Paslaugų kainoraštis                |
| GET/POST | /api/orders                           | Remonto užsakymai                   |
| POST    | /api/orders/{id}/parts?partId=&quantity= | Pridėti dalį prie užsakymo (sumažina sandėlį, perskaičiuoja kainą) |
| POST    | /api/orders/{id}/services?serviceTypeId= | Pridėti paslaugą prie užsakymo   |
| PATCH   | /api/orders/{id}/status?status=        | Keisti užsakymo būseną              |
| GET/POST | /api/invoices, /api/invoices/order/{orderId} | Sąskaitos                     |
| PATCH   | /api/invoices/{id}/pay                | Pažymėti sąskaitą apmokėta          |
| GET/POST | /api/appointments                     | Vizitai / kalendorius               |

## Kiti žingsniai (kai reikės)

- Autentifikacija/autorizacija (Spring Security + JWT)
- DTO sluoksnis, kad entity nebūtų grąžinami tiesiai per API
- Unit ir integraciniai testai
- Paginacija sąrašų endpointuose
