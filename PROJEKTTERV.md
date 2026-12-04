# THE FINALS Weapon Tracker – Prog5 projektterv

A játékos kiválaszt két fegyvert vagy két gadgetet, és egymás mellett látja a játékbeli tulajdonságaikat. A saját fiókjába elmentheti a párost, az adminisztrátor pedig egy új patch után frissítheti a katalógust.

## A beadandó terjedelme

| Szereplő | Mit tud elvégezni? |
|---|---|
| Vendég | Megnyitja a katalógust, névre keres, Light, Medium vagy Heavy kasztra szűr, és összehasonlít két különböző, azonos típusú elemet. |
| Felhasználó (`USER`) | Regisztrálás és belépés után névvel elmenthet egy párost. A saját mentéseit listázhatja, megnyithatja, átnevezheti és törölheti. |
| Adminisztrátor (`ADMIN`) | Felvesz és szerkeszt katalóguselemeket, megadja az adatok forrását és a játékverziót. A kivezetett elemeket archiválja. |

Az induló katalógushoz hat fegyvert és hat gadgetet tervezünk úgy, hogy mindhárom kaszt kipróbálható legyen. A Figma fegyverlistájából megmarad a három kaszt szerinti csoportosítás, a keresés, a kijelölés és a Compare gomb. A kezdőoldalról közvetlenül elérhető a két katalógus. A specializációk, a külön patch notes oldal és a nézetváltás későbbi bővítések.

[Eredeti Figma-prototípus](https://www.figma.com/proto/vDUtCVtsy7A7xpLKclgCEU/UI-UX-Project-HW---Figma?node-id=56-36)

## Technológiai felépítés

| Technológia | Szerepe az alkalmazásban |
|---|---|
| Angular | Megjeleníti a katalógust, az összehasonlításokat és a felhasználói felületeket. Az adatokat a REST API-tól kéri le. |
| Spring Boot | A REST API a katalógus, az összehasonlítások, a fiókok és az adminisztráció műveleteit szolgálja ki. |
| Spring Data JPA és PostgreSQL | A katalógus, a fiókok és a mentett összehasonlítások tartós tárolását biztosítja. |
| Spring Security | Kezeli a munkamenet-alapú bejelentkezést, a jelszóhash-elést, a CSRF-védelmet és a szerveroldali jogosultságokat. Regisztrációkor a szerver `USER` szerepet ad. |

## Adatmodell és működési döntések

- **Felhasználó** – egyedi felhasználónév, jelszóhash és szerepkör. Egy felhasználóhoz több mentett összehasonlítás tartozhat.
- **Felszerelés** – név, típus, használható kasztok, forrás, ellenőrzött játékverzió és archiválási állapot. A kasztokat JPA enumgyűjtemény tárolja, mert egy gadget több kaszt számára is elérhető.
- **Fegyver- és gadgetadatok** – a felszerelés típusához tartozó mezők. Fegyvernél például játékbeli sebzés, tárméret és újratöltési idő, gadgetnél töltetszám, újrahasználati idő és hatástartam. A felület feltünteti a mértékegységet. A hiányzó vagy nem értelmezhető érték helyén gondolatjel jelenik meg.
- **Mentett összehasonlítás** – név, tulajdonos és két hivatkozás felszerelésekre. Újranyitáskor az aktuálisan tárolt statisztikák és a hozzájuk tartozó patch látszanak. Az archivált elem a korábbi mentésből továbbra is megnyitható, új párhoz az aktív katalógusból lehet választani.

## Fejlesztési sorrend

| Lépés | Feladat | Mikor tekinthető késznek? |
|---|---|---|
| 1. Első működő összehasonlítás | PostgreSQL, JPA, olvasási végpont, egyszerű Angular-lista és összehasonlító nézet. Első két adat az AKM és az FCAR. | A böngészőből kijelölhető a két fegyver, a táblázat a saját Spring API-ból kapott értékeket mutatja. |
| 2. Katalógus | Bővítés gadgetekkel, név szerinti kereséssel, kasztszűrővel és helyi kezdőadatokkal. | Két gadget összevethető. A felület és az API is kezeli az azonos elem kétszeri kiválasztását és a vegyes típusú párokat. |
| 3. Fiókok és mentések | Regisztráció, belépés, kilépés és a saját mentések kezelése. | A mentés kilépés és szerverújraindítás után is megvan. Másik felhasználó közvetlen API-kéréssel sem tudja elolvasni vagy módosítani. |
| 4. Adminisztráció | Katalógusűrlapok, mezőellenőrzés, patch és forrás megadása, archiválás. | Az admin által módosított érték megjelenik az összehasonlításban. Egy USER közvetlen kérése az adminvégpontra tiltást kap. |
| 5. Bemutatópróba | A teljes folyamat végigjátszása vendéggel, normál fiókkal és adminnal. | A helyben futó alkalmazás külső szolgáltatás nélkül is bemutatható, és az újraindítás megőrzi az admin módosításait is. |

Az első négy lépés adja a funkcionális beadandót. A kezdőadatokat csak hiányzó rekordokhoz töltjük be, így egy újraindítás megőrzi a felhasználók mentéseit és a szerkesztett katalógust.

## Opcionális külső adatfrissítés

Ha a helyi változat elkészült és rendelkezésre áll API-kulcs, az admin adatfrissítést indíthat a Spring backenden keresztül. Lehetséges külső szolgáltató az Arenyze. Az import először megmutatja a változó értékeket, és csak jóváhagyás után frissíti őket. A kulcsot a backend kezeli. Sikertelen lekéréskor a korábbi katalógus használható marad. A játékbeli változások ellenőrzéséhez az Embark patch note-jai adnak hivatalos forrást.

[Arenyze tárgyadatok](https://docs.arenyze.com/thefinals) · [Embark patch notes](https://www.reachthefinals.com/patchnotes)
