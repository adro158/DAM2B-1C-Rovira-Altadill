# Contactes — Pràctica 1C

**Autor:** Adam Rovira Altadill · DAM2B
**Mòdul:** 0489 Programació Multimèdia i Dispositius Mòbils

## Descripció

**Contactes** és una agenda per a Android que carrega els contactes d'Internet
(`https://jsonplaceholder.typicode.com/users`) i, si no hi ha connexió, de la còpia local
`assets/contactes.json`, mostrant un avís taronja.

Té dues pantalles:

- **Llista** (`MainActivity`): cercador que filtra per nom, ciutat o correu; botó
  «Actualitza»; barra de progrés; i una llista (`RecyclerView`) amb les inicials, el nom,
  la ciutat, el correu i una casella de favorit. En acabar la càrrega es demana el permís
  de notificacions i es mostra una notificació amb el nombre de contactes.
- **Fitxa** (`ContacteDetallActivity`): foto (avatar de la xarxa, dibuix per defecte o una
  foto triada de la galeria), dades del contacte, favorit i sis botons que obren altres
  aplicacions amb Intents implícits: Trucar, Escriu, Mapa, Web, Alarma i Galeria.

Les dues pantalles comparteixen les dades amb un `object` (`ContactesRepository`) i l'Intent
que obre la fitxa només transporta l'`id` del contacte.

L'app està traduïda al català, al castellà i a l'anglès i té tema clar i tema nocturn.

## Estructura

```
app/src/main/java/cat/institut/dam/contactes/
├── MainActivity.kt            Llista: càrrega, cerca, favorits i permís de notificacions
├── ContacteDetallActivity.kt  Fitxa del contacte i els sis Intents implícits
├── ContacteAdapter.kt         Adapter i ViewHolder del RecyclerView
├── ContactesRepository.kt     Singleton amb les dades compartides (llista, favorits, fotos)
├── ContactesService.kt        Petició HTTP, còpia local, parseig del JSON i baixada d'imatges
├── Contacte.kt                Model de dades (data class) i conversió des de JSON
├── Notificacions.kt           Canal i notificació de «contactes carregats»
└── Finestres.kt               Insets i edge-to-edge (del projecte base)
```

L'informe de la pràctica és a [`informe/informe-prac1c.pdf`](informe/informe-prac1c.pdf).

## Com executar-la

1. Obre **Android Studio** → `File` → `Open` → selecciona la carpeta del repositori
   (la que conté `settings.gradle.kts`).
2. Espera que acabi el **Gradle Sync**.
3. Tria un emulador (recomanat API 35) o un mòbil connectat.
4. Prem **Run** (▶).

Des de la línia d'ordres:

```bash
./gradlew assembleDebug
```

L'APK queda a `app/build/outputs/apk/debug/app-debug.apk`.

> El projecte fa servir Gradle 8.7 i AGP 8.6.1, que necessiten un JDK entre el 17 i el 21.
> Si Android Studio té configurat un JDK més nou, canvia'l a
> `Settings → Build Tools → Gradle → Gradle JDK`.

## Resum de les proves

Les proves són les de l'apartat 5 de l'enunciat. El detall i les captures són a l'informe.

| # | Prova | Resultat esperat |
|---|---|---|
| 1 | Obrir l'app amb connexió | 10 contactes i el títol |
| 2 | Prémer «Actualitza» | Torna a carregar la llista |
| 3 | Cercar «Barcelona» amb dades locals | Marta Ferrer, Anna Sala i Clara Vidal |
| 4 | Cercar una lletra que no hi és | «Cap contacte coincideix amb la cerca» |
| 5 | Marcar un favorit | Es manté en tornar de la fitxa |
| 6–7 | Obrir una fila i tornar enrere | Fitxa amb les dades; el favorit es conserva |
| 8–13 | Botons Trucar, Escriu, Mapa, Web, Alarma i Galeria | S'obre l'app corresponent |
| 14 | Sense xarxa i «Actualitza» | Dades locals i avís taronja |
| 15 | Denegar el permís de notificacions | L'app continua funcionant |
| — | Idiomes (ca, es, en) | Tots els textos traduïts |
| — | Tema fosc | Interfície llegible amb els colors de `values-night/` |
| — | Edge-to-edge (API 35) | Res queda sota les barres del sistema ni el teclat |

Verificacions automàtiques fetes:

- `./gradlew assembleDebug` compila sense errors.
- `./gradlew lintDebug`: 0 errors.
- Amb `assets/contactes.json`, la cerca «Barcelona» retorna exactament 3 contactes i la cerca
  buida en retorna 10.
- `values/`, `values-es/` i `values-en/` tenen exactament les mateixes claus de text.
