# Flechas de pociones

## Decidido

- 2026-12-11: el tipo de flecha lo decide **la poción que se mete en la mesa de flechero**, no
  contra qué impacta:

  | En la mesa | Flecha | Al impactar (en lo que sea) |
  |---|---|---|
  | — (receta vanilla en la mesa de crafteo) | Flecha con efecto vanilla | Igual que ahora. No se toca. |
  | Flechas + poción arrojadiza | **Flecha de dispersión** | Revienta como una poción arrojadiza: afecta al objetivo y a quien esté cerca. |
  | Flechas + poción arrojadiza + **aliento de dragón** | **Flecha de área** | Deja una nube como una poción persistente. |

  Regla en `potionarrows.domain.Fletching`.
- 2026-12-11: el aliento de dragón va en un **hueco de catalizador** de la mesa: en vanilla es lo
  que convierte una arrojadiza en persistente.
- 2026-12-11: **pocas flechas por poción** y que **no se puedan recoger** tras impactar, para que no
  sean munición infinita (cuántas exactamente sigue abierto).
- 2026-12-18: **4 flechas + 1 poción → 4 flechas** de dispersión o de área.
- 2026-12-18: la flecha de dispersión aplica la **duración completa** de la poción arrojadiza (el
  coste está en gastar una poción cada 4 disparos).
- 2026-12-18: **entradas** de la mesa: poción **arrojadiza** → dispersión; arrojadiza + **aliento de
  dragón** → área; poción **persistente** → área directamente, sin catalizador (si hay aliento, no se
  gasta). Las pociones **bebibles no** sirven.
- 2026-12-18: **interfaz** de la mesa: se abre con **clic derecho**; huecos de **flechas, poción,
  catalizador (opcional) y resultado**; fabrica **al momento**, como la mesa de crafteo, sin tiempo
  ni combustible.
- 2026-12-18: la **nube** de la flecha de área es **igual que la de una poción persistente** de
  vanilla (radio 3, unos 30 s, se encoge al usarse, un cuarto de la duración).
- 2026-12-18: es un **mod aparte** hecho desde la plantilla, id **`potion_arrows`**, nombre
  **«Potion Arrows»**, paquete **`potionarrows`**.

## Hecho (2026-12-18)

- **Mesa de flechero:** clic derecho la abre (`fletching.FletchingTable`, desde el evento de clic de
  cada loader: en vanilla es un bloque sin uso). Huecos de flechas (solo flechas normales), poción
  (arrojadiza o persistente con efectos), aliento de dragón y resultado; como en la mesa de
  herrería, lo que queda dentro vuelve al jugador al cerrarla.
- **Flecha de dispersión** y **flecha de área** (`potion_arrows:splash_arrow` / `area_arrow`, con la
  poción en `potion_contents`). Al impactar en lo que sea, la poción arrojadiza o persistente de
  vanilla hace el trabajo (`onHitAsPotion`), y la flecha desaparece.
- Si dan a un mob, **le hacen el daño normal** de una flecha (pendiente de decidir, ver «Abierto»).
- Arcos y ballestas las disparan (`#minecraft:arrows`); también salen en el creativo (Combate).
- Se ven como una flecha con efecto vanilla del color de la poción.
- No hacen lo de las pociones de agua (apagar fuego, etc.): no se pueden meter en la mesa, porque no
  tienen efectos.

## Abierto

1. **Daño:** ¿la flecha de dispersión hace también el daño de una flecha (la prueba) o solo el
   efecto? ¿Y la de área?
2. **Pociones con efectos personalizados** (como las de Matcha): ¿sí o solo las vanilla? (de
   momento, cualquiera con efectos).
3. **Dispensador:** ¿dispara las flechas nuevas? (la ballesta sí, por estar en `#arrows`).
4. **Aspecto:** ¿textura propia para distinguirlas de la flecha con efecto vanilla?
