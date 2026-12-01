# Easyreplace

Fabric client-mods voor **Minecraft 1.21.4**. Elke mod staat in een eigen map en wordt als eigen jar gebouwd.

| Mod | Wat het doet |
|---|---|
| [Fenix Litematica Addon](litematica-addon/README.md) | Litematica Easy Place zet een vervangend blok: dirt voor gras, cobblestone voor stone, ... (aan/uit met M + X) |
| [UselessXray](uselessxray/README.md) | Gewone resources (dirt, zand, klei, ...) in kleur door muren heen zien (highlight) of als x-ray. Ores kunnen niet. |

## Bouwen
```
./gradlew build
```
Jars: `litematica-addon/build/libs/` en `uselessxray/build/libs/`. Java 21. GitHub Actions bouwt beide bij elke push
(**Actions → Build → Artifacts**).
