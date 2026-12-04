# THE FINALS Weapon Tracker

Prog5 beadandó a THE FINALS játékbeli fegyvereinek és gadgetjeinek összehasonlítására.

A funkciókat a [projektterv](PROJEKTTERV.md), a fejlesztés állását az [implementációs terv](docs/IMPLEMENTATION_PLAN.md) írja le.

## Helyi fejlesztés

Java 25, Node.js 24 npm-mel és Docker Compose szükséges. A backend Maven Wrappert használ. Az alap a Spring Boot 4.1.2, a Spring Data JPA, a PostgreSQL 17 és az Angular 21.2.

Indítsd a PostgreSQL-t a projekt gyökeréből, majd futtasd a Spring Boot alkalmazást.

```powershell
docker compose up -d --wait postgres
Set-Location backend
.\mvnw.cmd spring-boot:run
```

Egy második terminálban a projekt gyökeréből indítsd az Angular alkalmazást.

```powershell
Set-Location frontend
npm ci
npm start
```

Nyisd meg a [helyi fegyverkatalógust](http://localhost:4205/), jelöld be az AKM-et és az FCAR-t, majd kattints a **Compare** gombra. A táblázat a Spring REST API-ból betöltött sebzést, tárméretet és újratöltési időt mutatja. Az első változatban a statisztikák demonstrációs értékek, amit a táblázat **Source** sora is jelez.

A fegyvereket a `GET /api/weapons`, a két azonosítóhoz tartozó összehasonlítást a `GET /api/comparisons?firstId=1&secondId=2` végpont adja. Az Angular fejlesztői proxy továbbítja a kéréseket a backendnek.

Alapértelmezésben a PostgreSQL a `127.0.0.1:5545`, a backend a `127.0.0.1:8085` címen érhető el. A Compose névvel ellátott volume-ban tárolja az adatokat.

A `.env.example` a Compose fejlesztői alapértékeit tartalmazza. Ha a helyi `.env` fájlban módosítod az adatbázis beállításait, a backend indításakor állítsd be hozzá a `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` és `SPRING_DATASOURCE_PASSWORD` környezeti változókat.

A leállításhoz zárd be a két fejlesztői szervert a termináljukban, és futtasd a projekt gyökeréből a `docker compose stop` parancsot.
