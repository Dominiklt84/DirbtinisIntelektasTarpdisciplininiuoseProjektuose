# AutoDesk — automobilių serviso valdymo sistema

Pilnas projekto paketas: **Spring Boot 3 + Java 17 + PostgreSQL + lietuviška administravimo svetainė**. Svetainė pateikiama iš paties Spring Boot serverio, todėl nereikia atskiro frontend serverio ar CORS nustatymų.

## Funkcijos

- Apžvalgos skydelis: aktyvūs remonto užsakymai, vizitai, mokėjimai, sandėlio įspėjimai ir komandos užimtumas.
- Remonto užsakymai: kūrimas, būsenų keitimas, mechaniko priskyrimas, detalių ir paslaugų pridėjimas, nuolaida, automatinis kainos ir PVM perskaičiavimas.
- Vizitų registravimas ir būsenų valdymas.
- Klientų bei automobilių registravimas, klientų redagavimas, ridos atnaujinimas ir automobilio remonto istorija.
- Sandėlis: detalių katalogas, likučių papildymas, minimalaus likučio įspėjimai ir likučio mažinimas, kai detalė dedama į užsakymą.
- Paslaugų katalogas ir darbuotojų valdymas.
- Sąskaitų išrašymas užbaigtiems užsakymams, daliniai ir pilni mokėjimai.
- Prisitaikantis dizainas kompiuteriui, planšetei ir telefonui.
- Jei svetainė gali būti atidaryta, bet API nepasiekiamas (pvz., savarankiškoje peržiūroje), sąsaja persijungia į demonstracinį režimą ir lokalius pavyzdinius duomenis išsaugo naršyklėje. Demonstracinis režimas nėra PostgreSQL ir nepakeičia serverio duomenų bazės. Vietoje paleidžiant „Spring Boot“, PostgreSQL turi veikti, nes Hibernate tikrina lentelių struktūrą paleidimo metu.

## Reikalavimai

- Java 17 ar naujesnė.
- Maven 3.8+.
- PostgreSQL 14+ (ar suderinama PostgreSQL versija).

## Paleidimas vietoje

1. Sukurkite duomenų bazę:

   ```sql
   CREATE DATABASE autoservice_db;
   ```

2. Iš projekto katalogo įkelkite schemą ir pavyzdinius įrašus. `schema.sql` ir `seed_data.sql` yra projekto šaknyje:

   ```bash
   psql -U postgres -d autoservice_db -f schema.sql
   psql -U postgres -d autoservice_db -f seed_data.sql
   ```

   Pavyzdinių duomenų skriptą vykdykite tik vieną kartą tuščioje DB. Jei savo duomenų bazėje jau turite informaciją, **nepaleiskite** `seed_data.sql` iš naujo.

3. Nustatykite DB prisijungimą. Numatytoji konfigūracija yra `jdbc:postgresql://localhost:5432/autoservice_db`, vartotojas `postgres`, slaptažodis `123`. Savo aplinkoje prisijungimą pakeiskite aplinkos kintamaisiais:

   **Linux / macOS**
   ```bash
   export DB_URL='jdbc:postgresql://localhost:5432/autoservice_db'
   export DB_USERNAME='postgres'
   export DB_PASSWORD='jusu_slaptazodis'
   ```

   **PowerShell**
   ```powershell
   $env:DB_URL = 'jdbc:postgresql://localhost:5432/autoservice_db'
   $env:DB_USERNAME = 'postgres'
   $env:DB_PASSWORD = 'jusu_slaptazodis'
   ```

4. Paleiskite programą iš projekto katalogo:

   ```bash
   mvn spring-boot:run
   ```

5. Atidarykite [http://localhost:8080](http://localhost:8080). REST API prieinamas tuo pačiu adresu per `/api/...`.

Jei naudojate IntelliJ IDEA, atidarykite projektą pagal `pom.xml`, nustatykite DB aplinkos kintamuosius Run Configuration ir paleiskite `com.autoservice.AutoServiceApplication`.

## Frontend struktūra

Vartotojo sąsaja parašyta įprastais naršyklės JavaScript ES moduliais — atskiro npm rinkimo žingsnio nereikia. Visi failai pateikiami per Spring Boot `static` katalogą.

- `src/main/resources/static/index.html` — puslapio karkasas ir bendri modalų / pranešimų konteineriai.
- `src/main/resources/static/css/app.css` — dizaino kintamieji, komponentų stiliai ir prisitaikantis išdėstymas.
- `src/main/resources/static/js/main.js` — aplikacijos paleidimas, navigacijos įvykiai ir viešų veiksmų susiejimas.
- `src/main/resources/static/js/core.js` — bendra būsena, formatavimo pagalbinės funkcijos, REST API ir demonstracinis režimas.
- `src/main/resources/static/js/views.js` — apžvalgos ir atskirų sąrašų atvaizdavimas.
- `src/main/resources/static/js/ui.js` — modalai, pranešimai ir duomenų atnaujinimas po veiksmų.
- `src/main/resources/static/js/*-actions.js` — atskiri klientų / automobilių, vizitų, užsakymų, katalogo ir sąskaitų veiksmai.
- `src/main/resources/static/js/demo-data.js` — demonstraciniai duomenys, kai API nepasiekiamas.

## Duomenų bazė ir API

- `schema.sql` — lentelės, indeksai, apribojimai ir trigeriai.
- `seed_data.sql` — pavyzdiniai klientai, automobiliai, darbuotojai, dalys, paslaugos, užsakymai, mokėjimai ir vizitai.
- `src/main/resources/application.properties` — serverio ir DB konfigūracija; DB URL, vartotojas, slaptažodis, prievadas ir PVM tarifą galima nustatyti aplinkos kintamaisiais.

Pagrindiniai API ištekliai: `/api/clients`, `/api/vehicles`, `/api/employees`, `/api/parts`, `/api/service-types`, `/api/orders`, `/api/appointments`, `/api/invoices`.

## Svarbios pastabos

- JPA nustatytas `ddl-auto=validate`: lentelių struktūra sukuriama per `schema.sql`, Hibernate tik patikrina jos suderinamumą.
- Užbaigti ar atšaukti užsakymai pagal esamą verslo logiką neberedaguojami.
- Sąskaitą galima išrašyti tik užbaigtam užsakymui.
- Klientų, automobilių, darbuotojų, detalių ir paslaugų išjungimo operacijos išsaugo istorinius įrašus.
- Autentifikacija ir naudotojų rolės esamoje backend versijoje dar neįdiegtos. Prieš viešai publikuojant sistemą, būtina pridėti prisijungimą, teises, HTTPS ir tinkamą PostgreSQL slaptažodžio valdymą.
