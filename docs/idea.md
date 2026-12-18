# Idea

Mod de ejemplo de la plantilla: un **palo de cuentas** que suma una marca cada vez que se usa y
vuelve a cero al llegar a cinco. Sirve para enseñar la estructura:

- `potionarrows.domain.Tally`: las reglas, sin Minecraft (dominio).
- `potionarrows.TallyStickItem`: el adaptador que traduce «usar el objeto» en una marca y la guarda
  en el stack.
- `PotionArrowsFabric` / `PotionArrowsNeoForge`: el registro de cada loader.

Al crear un mod nuevo desde la plantilla, este archivo se sustituye por la idea del mod.
