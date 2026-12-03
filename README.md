# Rush Hour

Parancssoros Rush Hour játék, ember a gép ellen. Az ember az A autót, a gép a B autót próbálja kivezetni, de bárki bármelyik autót tolhatja.

## Indítás

```
mvn clean install
java -jar target/rush-hour-1.0-jar-with-dependencies.jar
```

A pálya a `palyak/alap.txt` fájlból jön. Ha nincs meg vagy rossz, akkor egy beépített pálya indul.

## Parancsok

- `move A 2` - A autó 2-t jobbra/lefelé, `move A -2` balra/felfelé
- `exit` - ha az A a jobb szélen van, kimegy és nyertél
- `save fajl.txt` - mentés
- `load fajl.txt` - betöltés
- `scores` - eredmények
- `quit` - kilépés

Az ember kezd, utána a gép lép egy véletlen autóval. Ha a B autó a bal szélre ér, a gép nyer.

## Pálya fájl

`.` az üres mező, betű az autó. Az autók 2 vagy 3 hosszúak. Az A és a B kötelező és vízszintes.
Az első sor lehet `NEXT HUMAN` vagy `NEXT COMPUTER`, ez mondja meg ki jön (mentésnél ez is bekerül).

```
NEXT HUMAN
....C.......
....C.EEE...
.AA.C.......
.....D..BB..
.....D......
............
```

Az eredmények a `scores.db`-be, a log a `rush-hour.log`-ba kerül.
