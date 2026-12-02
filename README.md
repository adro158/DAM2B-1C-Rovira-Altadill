# Contactes - Pràctica 1C

Adam Rovira Altadill - DAM2B
M0489 Programació Multimèdia i Dispositius Mòbils

## Descripció

Agenda de contactes per a Android. Els contactes es descarreguen de
`https://jsonplaceholder.typicode.com/users` i, si no hi ha connexió, es carreguen de
`assets/contactes.json` i surt un avís taronja.

- **Pantalla principal:** cercador (per nom, ciutat o correu), botó Actualitza i la llista de
  contactes amb una casella de favorit. Quan acaba de carregar demana el permís de
  notificacions i envia una notificació amb el nombre de contactes.
- **Fitxa del contacte:** foto, dades, favorit i sis botons (Trucar, Escriu, Mapa, Web, Alarma
  i Galeria) que obren altres aplicacions amb Intents implícits.

Les dues pantalles comparteixen les dades amb un `object` (`ContactesRepository`) i l'Intent
que obre la fitxa només porta l'id del contacte. L'app està en català, castellà i anglès, i té
tema clar i fosc.

L'informe és a [`informe/informe-prac1c.pdf`](informe/informe-prac1c.pdf).

## Com executar-la

1. Obrir la carpeta del projecte amb Android Studio (`File > Open`).
2. Esperar que acabi el Gradle Sync.
3. Triar un emulador o un mòbil i prémer Run.

Gradle 8.7 necessita un JDK entre el 17 i el 21. Si Android Studio fa servir un JDK més nou,
s'ha de canviar a `Settings > Build Tools > Gradle > Gradle JDK`.

## Proves fetes

Les he fet a l'emulador d'Android Studio (API 37). Les captures són a l'informe.

- Amb connexió surten els 10 contactes i en prémer Actualitza es recarreguen i arriba la notificació.
- Sense xarxa es carreguen les dades locals amb l'avís taronja, i cercant "Barcelona" queden
  Marta Ferrer, Anna Sala i Clara Vidal.
- Si la cerca no troba res surt "Cap contacte coincideix amb la cerca".
- Els favorits es mantenen en anar i tornar de la fitxa.
- Els sis botons de la fitxa obren el marcador, Gmail, Maps, Chrome, el rellotge i el selector de fotos.
- Si es denega el permís de notificacions l'app continua funcionant.
- Els textos surten bé en català, castellà i anglès, i l'app es veu bé amb el tema fosc.
- En edge-to-edge res queda tapat per les barres del sistema ni pel teclat.
