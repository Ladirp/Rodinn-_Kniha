# Rodinná kniha

Android aplikace s rodokmenem. Každý člen rodiny v ní má vlastní knihu, která začíná jeho jménem
a vede zpátky přes rodiče a prarodiče. Kniha se dopisuje průběžně.

## Stažení
Nejnovější APK: **Releases → Latest&Greatest** (soubor `RodinnaKniha.apk`).
Při instalaci povol „Instalovat neznámé aplikace“.

## Jak se kniha dopisuje
- Všechna data jsou v `app/src/main/assets/rodina.json`.
- Po změně zvyš číslo `"verze"` v tom souboru. Aplikace si nová data stáhne sama při dalším spuštění,
  i bez instalace nové verze.
- Každý push do `main` navíc sestaví novou APK a vydá ji jako `Latest&Greatest`; aplikace pak nabídne aktualizaci.
- Komu se zobrazí vlastní kniha, určuje seznam `"knihy"` (id osob).
- U žijících lidí se neuvádějí data narození (repozitář je veřejný).
