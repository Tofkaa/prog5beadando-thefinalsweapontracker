# THE FINALS Weapon Tracker

Prog5 beadandó a THE FINALS játékbeli fegyvereinek és gadgetjeinek összehasonlítására.

A funkciókat a [projektterv](PROJEKTTERV.md), a fejlesztés állását az [implementációs terv](docs/IMPLEMENTATION_PLAN.md) írja le.

## Helyi fejlesztés

Java 25 és Docker Compose szükséges. A backend Maven Wrappert használ.

Indítsd a PostgreSQL-t a projekt gyökeréből, majd futtasd a Spring Boot alkalmazást.

```powershell
docker compose up -d --wait postgres
Set-Location backend
.\mvnw.cmd spring-boot:run
```

Alapértelmezésben a PostgreSQL a `127.0.0.1:5545`, a backend a `127.0.0.1:8085` címen érhető el. A Compose névvel ellátott volume-ban tárolja az adatokat.

A `.env.example` a Compose fejlesztői alapértékeit tartalmazza. Ha a helyi `.env` fájlban módosítod az adatbázis beállításait, a backend indításakor állítsd be hozzá a `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` és `SPRING_DATASOURCE_PASSWORD` környezeti változókat.
