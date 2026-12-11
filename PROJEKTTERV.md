# THE FINALS Weapon Tracker – Prog5 projektterv

A játékos kiválaszt két fegyvert, két gadgetet vagy két specializációt, és egymás mellett látja a játékbeli tulajdonságaikat. A saját fiókjába elmentheti a párost, az adminisztrátor pedig egy új patch után frissítheti a katalógust.

## A beadandó terjedelme

| Szereplő | Mit tud elvégezni? |
|---|---|
| Vendég | Megnyitja a katalógust, névre keres, Light, Medium vagy Heavy kasztra szűr, és összehasonlít két különböző, azonos típusú elemet. |
| Felhasználó (`USER`) | Regisztrálás és belépés után névvel elmenthet egy párost. A saját mentéseit listázhatja, megnyithatja, átnevezheti és törölheti. |
| Adminisztrátor (`ADMIN`) | Felvesz és szerkeszt katalóguselemeket, megadja az adatok forrását és a játékverziót. A kivezetett elemeket archiválja. |

Az induló katalógus hat fegyvert, hat gadgetet és négy specializációt tartalmaz. A kezdőoldalon a fegyverkatalógus, a közös **Gadgets & Specializations** belépő és a Patch Notes érhető el. A katalógusokban név szerint lehet keresni, kasztra lehet szűrni és két azonos típusú elemet lehet kijelölni. A **More info** rész a felszerelés elérhető statisztikáit és a rögzített buffokat, nerfeket mutatja. A Patch Notes oldalon felszerelésre és változástípusra lehet szűrni a feldolgozott Embark-jegyzeteket.

- **Casual** az alapnézet. A lista kaszt szerint csoportosít, az összehasonlító nézet a főbb eltéréseket szöveges jelzésekkel és sávokkal mutatja a gyors választáshoz.
- **Hardcore** felszereléskategóriák szerint rendezi a listát. A pontos értékek megjelennek a katalógusban és az összehasonlításban. Ha az adatok rendelkezésre állnak, egy grafikon is szemlélteti, hogyan változik a fegyver sebzése a játékbeli távolsággal.

A nézetváltás megtartja a kijelölt párost. A böngésző megjegyzi a választott nézetet.

[Eredeti Figma-prototípus](https://www.figma.com/proto/vDUtCVtsy7A7xpLKclgCEU/UI-UX-Project-HW---Figma?node-id=56-36)

## Technológiai felépítés

| Technológia | Szerepe az alkalmazásban |
|---|---|
| Angular | Megjeleníti a katalógust, az összehasonlításokat és a felhasználói felületeket. Az adatokat a REST API-tól kéri le. |
| Apache ECharts | A Hardcore nézet nagyítható sebzés–távolság grafikonját rajzolja. |
| Spring Boot | A REST API a katalógus, az összehasonlítások, a fiókok és az adminisztráció műveleteit szolgálja ki. |
| Spring Data JPA és PostgreSQL | A katalógus, a fiókok és a mentett összehasonlítások tartós tárolását biztosítja. |
| Spring Security | Kezeli a munkamenet-alapú bejelentkezést, a jelszóhash-elést, a CSRF-védelmet és a szerveroldali jogosultságokat. Regisztrációkor a szerver `USER` szerepet ad. |
| Docker Compose és Nginx | A Compose együtt indítja a három szolgáltatást. Az Nginx egy címen szolgálja ki az Angular felületet és továbbítja az API-kéréseket. |

## Adatmodell és működési döntések

- **Felhasználó** – egyedi felhasználónév, jelszóhash és szerepkör. Egy felhasználóhoz több mentett összehasonlítás tartozhat.
- **Felszerelés** – név, típus, használható kasztok, forrás, ellenőrzött játékverzió és archiválási állapot. A kasztokat JPA enumgyűjtemény tárolja, mert egy gadget több kaszt számára is elérhető.
- **Fegyver- és gadgetadatok** – a felszerelés típusához tartozó mezők. Fegyvernél például játékbeli sebzés, tárméret és újratöltési idő, gadgetnél töltetszám, újrahasználati idő és hatástartam. A felület feltünteti a mértékegységet. A hiányzó vagy nem értelmezhető érték helyén gondolatjel jelenik meg.
- **Mentett összehasonlítás** – név, tulajdonos és két hivatkozás felszerelésekre. Újranyitáskor az aktuálisan tárolt statisztikák és a hozzájuk tartozó patch látszanak. Az archivált elem a korábbi mentésből továbbra is megnyitható, új párhoz az aktív katalógusból lehet választani.

## Fejlesztési sorrend

| Lépés | Feladat | Mikor tekinthető késznek? |
|---|---|---|
| 1. Első működő összehasonlítás | PostgreSQL, JPA, olvasási végpont, egyszerű Angular-lista és összehasonlító nézet. Első két adat az AKM és az FCAR. | A böngészőből kijelölhető a két fegyver, a táblázat a saját Spring API-ból kapott értékeket mutatja. |
| 2. Katalógus | Gadgetek, keresés, kasztszűrés, valamint Casual és Hardcore nézet. | Mindkét típus összevethető. Nézetváltáskor megmarad a kijelölés. Az API ellenőrzi a duplikált és a vegyes típusú párokat. |
| 3. Fiókok és mentések | Regisztráció, belépés, kilépés és a saját mentések kezelése. | A mentés kilépés és szerverújraindítás után is megvan. Másik felhasználó közvetlen API-kéréssel sem tudja elolvasni vagy módosítani. |
| 4. Adminisztráció | Katalógusűrlapok, mezőellenőrzés, patch és forrás megadása, archiválás. | Az admin által módosított érték megjelenik az összehasonlításban. Egy USER közvetlen kérése az adminvégpontra tiltást kap. |
| 5. Bemutatópróba | A teljes alkalmazás indítása Compose-zal és a folyamat végigjátszása vendéggel, normál fiókkal és adminnal. | Az alkalmazás külső szolgáltatás nélkül is bemutatható, és a konténerek újralétrehozása megőrzi az admin módosításait és a mentéseket. |
| 6. Interaktív sebzésgrafikon | A Hardcore grafikon nagyítható távolságtengelyt és egérmutatós leolvasást kap. | A kijelölt tartomány nagyítható és visszaállítható. A mutatónál leolvasható a távolság és az egyes fegyverek becsült testsebzése. |
| 7. Arenyze-adatimport | API-kulccsal letölthető a fegyver- és gadgetkatalógus. | Az admin az előnézetben átnézi és jóváhagyja a változásokat. A mentett párok a frissített tételeket ugyanazon azonosítóval érik el. |
| 8. Patch Notes és katalógushasználat | Kereshető frissítéskártyák és rögzített kijelölősáv. | A verziók és a változások kereshetők. A kijelölt elemek és a Compare gomb mobilon és asztali nézetben is elérhető görgetés közben. |
| 9. Specializációk | Önálló katalóguslap a gadgetek mellett, összehasonlítás, mentés és Arenyze-import. | A specializációk kereshetők és kasztra szűrhetők. Két specializáció összehasonlítható és elmenthető, az import előnézetet és jóváhagyást használ. |
| 10. Tételrészletek és egyensúlyváltozások | A **More info** hozzáférést ad a tétel adataihoz és a válogatott Embark-jegyzetekhez. | A kártyán látható az utolsó rögzített buff és nerf verziója és dátuma. A Patch Notes tételnévre és változástípusra szűrhető. |
| 11. Patch Notes szerkesztő | Az adminisztrátor hivatalos Embark-linkkel és saját összefoglalóval kezelheti a patcheket. | Az admin egy patchből frissítheti a társított katalógustétel statisztikáit. A korábbi és az új érték együtt látható a patchben és a tétel előzményeiben. |

Az első négy lépés adja a funkcionális beadandót. A kezdőadatokat csak hiányzó rekordokhoz töltjük be, így egy újraindítás megőrzi a felhasználók mentéseit és a szerkesztett katalógust.

## További prototípusfunkciók

- **Közös kereső** a kezdőoldalon. A katalógusok és a Patch Notes jelenleg saját keresőt használnak.

## Opcionális külső adatfrissítés

Az admin API-kulccsal indíthat Arenyze-adatfrissítést a Spring backenden keresztül. Az előnézet a katalógus új és módosuló értékeit mutatja. A jóváhagyás egy tranzakcióban menti a változásokat. Sikertelen lekéréskor a korábbi helyi katalógus használható. A játékbeli változások ellenőrzéséhez az Embark patch note-jai adnak hivatalos forrást.

[Arenyze tárgyadatok](https://docs.arenyze.com/thefinals) · [Embark patch notes](https://www.reachthefinals.com/patchnotes)
