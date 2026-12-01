# Fenix Litematica Addon

Fabric client-mod voor **Minecraft 1.21.4** die **Litematica** uitbreidt: met **Easy Place** wordt een vervangend
blok geplaatst als het schematic een blok vraagt dat je (zonder silk touch) niet hebt.

| Schematic | Easy Place zet |
|---|---|
| `grass_block` | `dirt` |
| `stone` | `cobblestone` |
| `podzol`, `mycelium` | `dirt` |
| `deepslate` | `cobbled_deepslate` |

- **Aan/uit**: sneltoets **M + X** (melding in beeld). Staat standaard aan.
- **Instellingen**: **M + Z**, of in het Litematica-menu (M → Configuration) via de dropdown rechtsboven ("Fenix Litematica Addon").
  Daar staat de **vervangingslijst**: één regel per vervanging, `schematic-blok -> item`, bv.
  `minecraft:grass_block -> minecraft:dirt` (`minecraft:` mag weg, `#` = opmerking). Modded blokken kunnen ook.
- Heb je het **originele blok in je hand** (bv. gras met silk touch), dan wordt dat gewoon geplaatst.
- Litematica pakt het vervangende item zelf uit je inventory (net als normaal bij Easy Place).
- Werkt ook met **Placement Restriction**: dirt vasthouden op een gras-plek is dan toegestaan.
- Alleen Easy Place verandert. De overlay/verifier van Litematica ziet dirt op een gras-plek nog wel als "verkeerd blok".

## Installeren
In `mods/` naast **Litematica 0.21.x** en **MaLiLib 0.23.x** (1.21.4) en Fabric Loader ≥ 0.16.
De jar staat na elke push bij **Actions → Build → Artifacts** (`fenix-litematica-addon`).

## Bouwen
```
./gradlew :litematica-addon:build
```
Jar: `litematica-addon/build/libs/fenix-litematica-addon-1.21.4-<versie>.jar`. Java 21.

## Hoe het werkt
Litematica vraagt bij Easy Place via `MaterialCache#getRequiredBuildItemForState` welk item bij een schematic-blok hoort.
De mixins (`MixinWorldUtils`, `MixinEasyPlaceUtils`) vangen die aanroep af in `doEasyPlaceAction`/`handleEasyPlace` en
`placementRestrictionInEffect` en geven het vervangende item terug. Gemaakt tegen Litematica 0.21.7 (1.21.4).
