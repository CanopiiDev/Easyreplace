# UselessXray

Fabric client-mod voor **Minecraft 1.21.4**: een x-ray voor **gewone resources**. Zet aan welke blokken je zoekt
(dirt, zand, klei, grind, ...) en zie ze door de wereld heen. **Ores kunnen niet**, vandaar "Useless".

Twee modi (te wisselen in het menu):
- **Highlight** (standaard): de wereld blijft gewoon zichtbaar; de gekozen blokken krijgen een doorzichtige kleur
  die je door muren heen ziet. Kleur = de kaartkleur van het blok (dirt bruin, zand geel, klei grijsblauw ...).
  Alleen de buitenkant van een groep blokken wordt gekleurd. Bereik 16/32/48/64 blokken (standaard 32), maximaal
  20.000 blokken tegelijk (dichtstbij eerst). De omgeving wordt steeds opnieuw doorzocht, een paar chunks per tick.
- **X-ray**: de rest van de wereld wordt onzichtbaar, alleen de gekozen blokken blijven staan.

- **G**: aan/uit (melding boven je hotbar).
- **H**: blokkenmenu. Zoeken op naam of id, per blok **ON/OFF**, modus, bereik, "Toon: alleen aan", "Alles uit" en
  aan/uit. Toetsen zijn te wijzigen in Opties → Besturing → UselessXray.
- Standaard staan dirt, gravel, sand en clay aan. Keuze, modus en bereik worden bewaard in `config/uselessxray.json`.
- Ores en ancient debris staan niet in de lijst en worden ook nooit getekend, ook niet als je ze in het json-bestand
  zet (herkend op naam, bv. `*_ore`, en op de ore-tags, dus ook modded ores).
- In de x-ray-modus: volle helderheid, geen ambient occlusion, chunk-culling uit (anders verdwijnen grotten achter
  "onzichtbare" steen). Bij aan/uit en bij een wijziging in de lijst worden de chunks opnieuw gebouwd.
- In de x-ray-modus verdwijnen kisten en andere block entities ook, tenzij je ze aanzet.

## Installeren
In `mods/` met **Fabric API** en Fabric Loader ≥ 0.16. De x-ray-modus werkt niet met **Sodium** (die tekent chunks
zelf); gebruik met Sodium de highlight-modus (niet getest met Sodium). De jar staat na elke push bij **Actions → Build → Artifacts** (`uselessxray`).

Let op: op servers kan een x-ray tegen de regels zijn, ook al toont deze geen ores.

## Bouwen en testen
```
./gradlew :uselessxray:build
```
Jar: `uselessxray/build/libs/uselessxray-1.21.4-<versie>.jar`. Unit-tests (`OreFilterTest`) draaien mee.

Client-gametest (start een echte client, maakt een testwereld met klei en een diamond ore in steen, controleert dat de
ore niet aan kan en dat de highlight de klei vindt, en maakt screenshots van beide modi in `uselessxray/build/run/clientGameTest/screenshots/`):
```
./gradlew :uselessxray:runClientGameTest
```
Heeft een scherm nodig (op Linux zonder scherm: `xvfb-run -a ./gradlew :uselessxray:runClientGameTest`).

## Hoe het werkt
Highlight: `HighlightScanner` doorzoekt chunks rond de speler (secties zonder gekozen blokken worden via het palet
overgeslagen) en bewaart per blok welke zijkanten aan iets anders grenzen; `HighlightRenderer` tekent die als
doorzichtige vlakken zonder dieptetest (`WorldRenderEvents.LAST`).

X-ray: mixins in de vanilla chunk-bouw (`SectionBuilder.build`): blokken, vloeistoffen en block entities die niet aan staan
worden overgeslagen; `Block.shouldDrawSide` tekent de zijkanten van zichtbare blokken tegen onzichtbare buren;
`WorldRenderer.getLightmapCoordinates` geeft volle helderheid en `MinecraftClient.isAmbientOcclusionEnabled` staat uit.
