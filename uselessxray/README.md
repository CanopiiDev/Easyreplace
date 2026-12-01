# UselessXray

Fabric client-mod voor **Minecraft 1.21.4**: een x-ray voor **gewone resources**. Zet aan welke blokken je zoekt
(dirt, zand, klei, grind, ...) en de rest van de wereld wordt onzichtbaar. **Ores kunnen niet**, vandaar "Useless".

- **G**: x-ray aan/uit (melding boven je hotbar).
- **H**: blokkenmenu. Zoeken op naam of id, per blok **ON/OFF**, "Toon: alleen aan", "Alles uit", en een knop om de
  x-ray aan/uit te zetten. Toetsen zijn te wijzigen in Opties → Besturing → UselessXray.
- Standaard staan dirt, gravel, sand en clay aan. De keuze wordt bewaard in `config/uselessxray.json`.
- Ores en ancient debris staan niet in de lijst en worden ook nooit getekend, ook niet als je ze in het json-bestand
  zet (herkend op naam, bv. `*_ore`, en op de ore-tags, dus ook modded ores).
- Met de x-ray aan: volle helderheid, geen ambient occlusion, chunk-culling uit (anders verdwijnen grotten achter
  "onzichtbare" steen). Bij aan/uit en bij een wijziging in de lijst worden de chunks opnieuw gebouwd.
- Kisten en andere block entities verdwijnen ook, tenzij je ze aanzet.

## Installeren
In `mods/` met **Fabric API** en Fabric Loader ≥ 0.16. Werkt niet samen met **Sodium** (die tekent chunks zelf);
de loader waarschuwt daarvoor. De jar staat na elke push bij **Actions → Build → Artifacts** (`uselessxray`).

Let op: op servers kan een x-ray tegen de regels zijn, ook al toont deze geen ores.

## Bouwen en testen
```
./gradlew :uselessxray:build
```
Jar: `uselessxray/build/libs/uselessxray-1.21.4-<versie>.jar`. Unit-tests (`OreFilterTest`) draaien mee.

Client-gametest (start een echte client, maakt een testwereld met dirt en een diamond ore in steen, controleert dat de
ore niet aan kan en maakt screenshots in `uselessxray/build/run/clientGameTest/screenshots/`):
```
./gradlew :uselessxray:runClientGameTest
```
Heeft een scherm nodig (op Linux zonder scherm: `xvfb-run -a ./gradlew :uselessxray:runClientGameTest`).

## Hoe het werkt
Mixins in de vanilla chunk-bouw (`SectionBuilder.build`): blokken, vloeistoffen en block entities die niet aan staan
worden overgeslagen; `Block.shouldDrawSide` tekent de zijkanten van zichtbare blokken tegen onzichtbare buren;
`WorldRenderer.getLightmapCoordinates` geeft volle helderheid en `MinecraftClient.isAmbientOcclusionEnabled` staat uit.
