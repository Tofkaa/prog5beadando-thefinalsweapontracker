# THE FINALS Weapon Tracker

Prog5 beadandó a THE FINALS játékbeli fegyvereinek és gadgetjeinek összehasonlítására.

A tervezett funkciókat a [projektterv](PROJEKTTERV.md) írja le.

## Indítás Docker Compose-zal

Futó Docker mellett a projekt gyökeréből indítsd a teljes alkalmazást.

```powershell
docker compose up -d --build --wait
```

Ez felépíti és elindítja a PostgreSQL-t, a Spring Boot backendet és az Angular felületet kiszolgáló Nginxet. A [kezdőoldal](http://localhost:4205/) és az API ugyanazon a címen érhető el. A bemutatókatalógus az első indításkor automatikusan feltöltődik, az alapfunkciók `.env` fájl és Arenyze-kulcs nélkül is kipróbálhatók. Egyedi portokat és az adminfiókot a `.env.example` alapján beállított helyi `.env` fájlban adhatsz meg.

A `docker compose down` leállítja a szolgáltatásokat. A névvel ellátott PostgreSQL-volume megőrzi a fiókokat, a mentéseket és a katalógus módosításait a következő indításhoz.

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

Nyisd meg a [kezdőoldalt](http://localhost:4205/), majd válaszd a **Weapons** vagy a **Gadgets & Specializations** menüpontot. Utóbbiban külön lapon találod a gadgeteket és a specializációkat. Keress név szerint vagy szűrj kasztra. Jelölj ki két különböző elemet ugyanabból a katalógusból, és kattints a **Compare** gombra.

- **Casual** nézetben a katalógus kaszt szerint csoportosít. Az összehasonlító sávokhoz mindkét felszerelésnél szükség van az adott értékre. Ha nincs közös adat, a felület ezt jelzi.
- **Hardcore** nézetben a katalógus kategória szerint csoportosít és pontos értékeket mutat. A fegyverek sebzés–távolság grafikonján a **Body damage** és a **Headshot damage** között válthatsz. A görbe lineáris becslés. A fejlövés alapértékére ugyanazt a falloff-tartományt és minimumszorzót alkalmazza, mint a testsebzésre. Az egérmutató jelzi a távolságot és a becsült értékeket. Az alsó csúszkával vagy Ctrl + görgetéssel nagyíthatsz, a **Reset zoom** visszaállítja a teljes tartományt.

Üres adatbázis esetén az alkalmazás az Arenyze-katalógus csomagolt pillanatképét tölti be. Ez 38 fegyvert, 39 gadgetet és 12 specializációt tartalmaz és API-kulcs nélkül elérhető. Az összehasonlítás **Source** sorában látható az adatok forrása. Egy későbbi indítás megőrzi a meglévő katalógust és az admin módosításait.

A katalógus végpontjai a `GET /api/weapons`, a `GET /api/gadgets` és a `GET /api/specializations`. Mindhárom támogatja a `q` és a `contestantClass` paramétert, például `/api/weapons?q=akm&contestantClass=MEDIUM`. Két azonosítóval a `GET /api/comparisons` végpont adja az összehasonlítást. Az Angular fejlesztői proxy továbbítja a kéréseket a backendnek.

Helyi fejlesztéskor a PostgreSQL alapértelmezett címe `127.0.0.1:5545`, a Spring Boot alkalmazásé `127.0.0.1:8085`.

A `.env.example` a Compose fejlesztői alapértékeit tartalmazza. Ha a helyi `.env` fájlban módosítod az adatbázis beállításait, a backend indításakor állítsd be hozzá a `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` és `SPRING_DATASOURCE_PASSWORD` környezeti változókat.

A leállításhoz zárd be a két fejlesztői szervert a termináljukban, és futtasd a projekt gyökeréből a `docker compose stop` parancsot.

## Képek

A katalógusképek az [Arenyze THE FINALS katalógusából](https://docs.arenyze.com/thefinals#items-of-a-section) érkeznek. A kezdőlapi grafikák az Embark hivatalos bejegyzéseiből származnak. [Prime Time](https://www.reachthefinals.com/patchnotes/12-00) · [Galaxy Masters](https://www.reachthefinals.com/patchnotes/11-00) · [3. évforduló](https://www.reachthefinals.com/patchnotes/12-70)

A Weapons kezdőlapi háttér az alkalmazással együtt érkezik. A többi kezdőlapi háttér és a felszerelésképek a források CDN-jéről töltődnek be. A katalógus és a navigáció internetkapcsolat nélkül is használható.

## Backend unit tesztek

A JUnit és Mockito tesztek Java 25-tel futtathatók. Nem igényelnek futó adatbázist, Spring alkalmazást vagy Arenyze-kulcsot.

```powershell
Set-Location backend
.\mvnw.cmd test
```

A tesztek az összehasonlítás érvényességi szabályait, a mentések tulajdonos szerinti kezelését és a fióklétrehozás szabályait ellenőrzik. A backend Docker-képfelépítése is lefuttatja őket.

## Saját összehasonlítások

A **Sign in** oldalon a **Create an account** hivatkozással regisztrálhatsz. Belépés után az összehasonlítás alatt adhatsz nevet a párnak és elmentheted. A **Saved comparisons** oldalon újranyithatod, átnevezheted és törölheted a mentéseidet. A megnyitott pár az adatbázisban aktuálisan tárolt felszerelésadatokat mutatja.

A Spring Security munkamenettel azonosítja a felhasználót. Az `/api/saved-comparisons` a bejelentkezett fiókhoz tartozó mentéseket kezeli, a módosító kéréseket CSRF-token védi.

## Katalóguskezelés

Az első adminfiók létrehozásához add meg a `FINALS_ADMIN_USERNAME` és a `FINALS_ADMIN_PASSWORD` változókat. Compose-nál a projekt gyökerében lévő helyi `.env` fájlba kerülnek. IntelliJ IDEA-ban a **Run → Edit Configurations → Environment variables** mezőben add meg őket. Válassz szabad felhasználónevet, amely 3–32 angol betűből, számjegyből vagy aláhúzásból áll. A backend a fiókot az első indításkor létrehozza, utána a két változó elhagyható.

Az adminfiókkal belépve a **Manage catalog** oldalon felvehetsz, szerkeszthetsz és archiválhatsz fegyvereket, gadgeteket és specializációkat. Katalóguselem mentésekor meg kell adni az adatforrást és a játékverziót is. Az archivált elem eltűnik a nyilvános listából, a korábban elmentett pároknál pedig továbbra is megjelenik az **Archived** jelöléssel.

Az adminlistában névre kereshetsz, a találatokat felszereléstípus, kaszt és archiválási állapot szerint szűrheted.

## Arenyze-import

1. Az [Arenyze Workbenchben](https://workbench.arenyze.com/#/live/keys) létrehozott API-kulcsot add meg `ARENYZE_API_KEY` néven a projekt gyökerében lévő, Git által ignorált `.env` fájlban. Helyi fejlesztésnél a Spring Boot futtatási konfigurációjában állítsd be.
2. Indítsd újra az alkalmazást a Compose-indítóparanccsal. A **Manage catalog** oldalon válaszd a **Preview Arenyze import** gombot. A lista mutatja az új tételeket és mezőnként a változásokat.
3. Az **Import changes** gomb menti a jóváhagyott előnézetet. Az import frissíti a felismert mintaelemeket és a korábban importált rekordokat, így a mentett párok ugyanazokra az azonosítókra hivatkoznak. Az előnézet külön jelzi a kihagyott, kézzel felvett vagy archivált tételeket.

Az API-kulcsot a Spring Boot használja. Az importált forrásmezőben **Arenyze** szerepel, a játékverzió mező üres, mert a katalógusválasz nem ad meg hozzá patchszámot. Az összehasonlítás API-kulcs nélkül is a helyi adatbázisból működik. [Arenyze API-referencia](https://docs.arenyze.com/thefinals#items-of-a-section)

A gadgeteknél az **Ammo**, a **Charges**, a **Damage** és a **Health** külön mezők. Egy korábbi Arenyze-import után az új mezők a következő jóváhagyott importtal töltődnek fel. Ellenőrzött hiányzó értéket a **Manage catalog** oldalon lehet felvenni a forrással és a játékverzióval együtt. Az import kihagyja az így felülvizsgált rekordokat.

## Patch Notes

A **Patch Notes** oldalon felszerelésnév, verzió vagy dátum szerint lehet keresni, és külön szűrhetők a buffok és a nerfek. A bejegyzéseket a backend PostgreSQL-ben tárolja. Az első indításkor a korábbi válogatás is bekerül az adatbázisba.

A katalóguskártyák **More info** része mutatja az elérhető statisztikákat, azok forrását, valamint az utolsó rögzített buff és nerf verzióját és dátumát. A **View patch history** az adott felszerelésre szűrt listát nyitja meg, a rögzített statisztikák régi és új értékeivel.

Adminisztrátorként nyisd meg a **Manage catalog** oldalon a **Manage patch notes** szerkesztőt. Új patchhez adj meg verziót, dátumot, hivatalos Embark-linket és saját összefoglalót. Az **Add item change** résznél válassz felszerelést és buffot vagy nerfet. Az **Add stat edit** gombbal módosíthatod a katalógus egyes mezőit. A **Save patch** együtt menti a patch bejegyzését, az előzményeket és a katalógusértékeket.

Régebbi patchhez szöveges előzmény is rögzíthető. Ha a katalógusértéket már egy újabb patchhez ellenőrizték, az értéket az újabb patch alatt lehet módosítani. A mentett statisztikai sor ugyanahhoz a tételhez marad kötve, az érték javításakor pedig megmarad az eredeti kiinduló érték.

## Bemutató

1. Vendégként a **Weapons** oldalon szűrj Medium kasztra, majd válaszd ki az AKM-et és az FCAR-t. Az összehasonlításban válts **Casual** és **Hardcore** között.
2. Lépj be adminisztrátorként, vegyél fel egy Medium kasztú próbafegyvert a **Manage catalog** oldalon, majd jelentkezz ki.
3. Regisztrálj egy felhasználót, hasonlítsd össze az AKM-et a próbafegyverrel, és mentsd el a párost. A **Saved comparisons** oldalon nyisd meg vagy nevezd át a mentést.
4. Adminisztrátorként módosítsd a próbafegyver sebzését, majd archiváld az elemet. A próbafegyver kikerül a nyilvános katalógusból, a felhasználó mentett összehasonlításában pedig megjelenik az új sebzés és az **Archived** jelölés.
