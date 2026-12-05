# THE FINALS Weapon Tracker

Prog5 beadandó a THE FINALS játékbeli fegyvereinek és gadgetjeinek összehasonlítására.

A tervezett funkciókat a [projektterv](PROJEKTTERV.md) írja le.

## Helyi fejlesztés

Java 25, Node.js 24 npm-mel és Docker Compose szükséges. A backend Maven Wrappert használ. Az alkalmazás Spring Boot 4.1.2-re, Spring Data JPA-ra, Spring Securityre, PostgreSQL 17-re és Angular 21.2-re épül.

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

Nyisd meg a [kezdőoldalt](http://localhost:4205/), majd válaszd a **Weapons** vagy a **Gadgets** katalógust. Keress név szerint vagy szűrj kasztra. Jelölj ki két különböző elemet ugyanabból a katalógusból, és kattints a **Compare** gombra.

- **Casual** nézetben a katalógus kaszt szerint csoportosít, a főbb statisztikai különbségeket összehasonlító sávok jelzik.
- **Hardcore** nézetben a katalógus kategória szerint csoportosít és pontos értékeket mutat. A fegyverek összehasonlításában a rendelkezésre álló adatokból sebzés–távolság grafikon is készül.

A két katalógusban hat-hat elem található. Az értékek demonstrációs adatok, amit az összehasonlítás **Source** sora jelez.

A katalógus végpontjai a `GET /api/weapons` és a `GET /api/gadgets`. Mindkettő támogatja a `q` és a `contestantClass` paramétert, például `/api/weapons?q=akm&contestantClass=MEDIUM`. Két azonosítóval a `GET /api/comparisons` végpont adja az összehasonlítást. Az Angular fejlesztői proxy továbbítja a kéréseket a backendnek.

Alapértelmezésben a PostgreSQL a `127.0.0.1:5545`, a backend a `127.0.0.1:8085` címen érhető el. A Compose névvel ellátott volume-ban tárolja az adatokat.

A `.env.example` a Compose fejlesztői alapértékeit tartalmazza. Ha a helyi `.env` fájlban módosítod az adatbázis beállításait, a backend indításakor állítsd be hozzá a `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` és `SPRING_DATASOURCE_PASSWORD` környezeti változókat.

A leállításhoz zárd be a két fejlesztői szervert a termináljukban, és futtasd a projekt gyökeréből a `docker compose stop` parancsot.

## Saját összehasonlítások

A **Sign in** oldalon a **Create an account** hivatkozással regisztrálhatsz. Belépés után az összehasonlítás alatt adhatsz nevet a párnak és elmentheted. A **Saved comparisons** oldalon újranyithatod, átnevezheted és törölheted a mentéseidet. A megnyitott pár az adatbázisban aktuálisan tárolt felszerelésadatokat mutatja.

A Spring Security munkamenettel azonosítja a felhasználót. Az `/api/saved-comparisons` a bejelentkezett fiókhoz tartozó mentéseket kezeli, a módosító kéréseket CSRF-token védi.

## Katalóguskezelés

Az első adminfiók létrehozásához add meg a backend indítási környezetében a `FINALS_ADMIN_USERNAME` és a `FINALS_ADMIN_PASSWORD` változókat. IntelliJ IDEA-ban ezeket a **Run → Edit Configurations → Environment variables** mezőben lehet megadni. Válassz szabad felhasználónevet. A backend az első indításkor létrehozza az adminfiókot, és a következő indítások már a meglévő fiókot használják. A két változó a létrehozás után elhagyható.

Az adminfiókkal belépve a **Manage catalog** oldalon felvehetsz, szerkeszthetsz és archiválhatsz fegyvereket és gadgeteket. Katalóguselem mentésekor meg kell adni az adatforrást és a játékverziót is. Az archivált elem eltűnik a nyilvános listából, a korábban elmentett pároknál pedig továbbra is megjelenik az **Archived** jelöléssel.
