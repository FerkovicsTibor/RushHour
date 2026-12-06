# Rush Hour

A projekt egy Java 21-ben készült parancssoros logikai játék,
amelyben a játékos a számítógép ellen játszik.

## Felhasznált technológiák

- Java 21
- Maven
- SQLite
- JUnit 5 és Mockito
- JaCoCo
- Checkstyle
- SLF4J és Logback
- Git és GitHub

## A játék működése

A játék egy N x M méretű táblán zajlik.
A játékos az A, a számítógép pedig a B járművel próbál
kijutni a tábláról.

Alapból az A jármű kijárata a jobb oldalon,
a B járműé a bal oldalon található.
Ez a pályafájlban módosítható.

A járművek csak a saját tengelyük mentén mozoghatnak,
nem mehetnek át egymáson és nem fedhetik egymást.

A játékos és a gép felváltva lép.
A gép véletlenszerűen választ a szabályos lépések közül.

A táblán a sorokat számok, az oszlopokat kisbetűk jelölik.
Nagyobb táblán a z után aa, ab stb. következik.

## Funkciók

- Új játék indítása
- Saját pálya betöltése fájlból
- Tartalékpálya használata betöltési hiba esetén
- Játék mentése és folytatása
- Játékosok és győzelmek tárolása
- Ranglista
- Naplózás

## A projekt felépítése

A forráskód három fő csomagra van bontva:

- game: a játék vezérlése és a gépi játékos
- model: a tábla, a járművek és az értékobjektumok
- persistence: fájlkezelés és adatbázis-kezelés

A Main osztály indítja el a programot.

Az értékobjektumok Java record segítségével készültek.
A mentett játékállás nem az eredeti táblát tárolja,
hanem annak adatait. A listák másolása List.copyOf
segítségével történik, így a mentett állapot nem módosítható.

A tesztek a forráskódhoz hasonló csomagokban találhatók.

## Fordítás és futtatás

A projekthez Java 21 és Maven szükséges.

Fordítás:

```bash
mvn clean install
```

Futtatás:

```bash
java -jar target/rush-hour-1.0-SNAPSHOT-jar-with-dependencies.jar
```

## Főmenü

1. Új játék
2. Pálya betöltése fájlból
3. Mentett játék folytatása
4. Ranglista
5. Kilépés

## Játékparancsok

| Parancs | Jelentés |
|---|---|
| A 2 | Az A jármű mozgatása két mezővel jobbra |
| B -2 | A B jármű mozgatása két mezővel balra |
| C 1 | A C jármű mozgatása pozitív irányba |
| save teszt | Játék mentése teszt néven |
| exit | Visszatérés a főmenübe |

A pozitív érték jobbra vagy lefelé,
a negatív érték balra vagy felfelé mozgatja a járművet.

## Pályafájl

Példa egy 6 x 12 méretű pályára:

```text
6 12
EXIT A RIGHT
EXIT B LEFT
A 3 2 2 H
B 4 10 2 H
C 1 5 3 V
D 3 8 3 V
E 1 9 2 H
F 4 3 3 V
G 6 6 3 H
H 1 1 2 V
```

Az első sorban a tábla mérete található.

A kijáratok az EXIT sorokban adhatók meg.
A RIGHT jobb oldali, a LEFT bal oldali kijáratot jelent.
Ha ezek a sorok hiányoznak, az alapértelmezett
kijáratok lesznek használva.

A járművek megadásának formátuma:

```text
azonosító sor oszlop hossz irány
```

A fájlban a koordináták 1-től kezdődnek.

- H: vízszintes
- V: függőleges

Ha a pályafájl nem található vagy hibás,
a program egy beépített 6 x 12-es pályával indul el.
A hibát WARN szinten naplózza.

## Adatbázis

A program SQLite adatbázist használ,
amely automatikusan létrejön rushhour.db néven.

Ebben tárolódnak a játékosok nevei és a győzelmeik.
A ranglista a győzelmek száma szerint csökkenő
sorrendben jelenik meg.

## Mentés és naplózás

A játék a saját körünkben menthető.
A mentések a saves könyvtárba kerülnek.

A mentési fájl tartalmazza a tábla méretét,
a járműveket, a kijáratokat és azt is,
hogy melyik játékos következik.

Betöltéskor a mentett adatokból új tábla jön létre.
Hibás mentés esetén a program visszatér a főmenübe.

A naplófájl helye:

```text
logs/rushhour.log
```

## Tesztelés

A tesztek JUnit 5 és Mockito használatával készültek.

Futtatásuk:

```bash
mvn test
```

A tesztek a játéklogikát, a fájlkezelést,
a mentéseket, az adatbázist és a hibakezelést
is ellenőrzik.

## Tesztlefedettség

A JaCoCo jelentés elkészítése:

```bash
mvn clean verify
```

A jelentés itt található:

```text
target/site/jacoco/index.html
```

A Maven konfiguráció legalább 80%-os
utasítás- és sorlefedettséget követel meg.

## Kódminőség

A forráskód ellenőrzésére Checkstyle-t használok.

```bash
mvn checkstyle:check
```

## A projekt célja

A játék egyetemi programozási beadandóként készült.