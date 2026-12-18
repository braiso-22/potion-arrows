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
- 2026-12-18: es un **mod aparte** hecho desde la plantilla, id **`potion_arrows`**, nombre
  **«Potion Arrows»**, paquete **`potionarrows`**.

## Prueba (2026-12-18)

Primera prueba para ver la flecha de dispersión en el juego, **antes de cerrar las preguntas
abiertas**. Lo que hace ahora es provisional:

- Existe la **flecha de dispersión** (`potion_arrows:splash_arrow`, con la poción en
  `potion_contents`, como las flechas con efecto). Se saca del **creativo** (pestaña Combate, una
  por cada poción con efectos) o con `/give`; **todavía no hay mesa de flechero**.
- Al impactar en lo que sea **revienta como la poción arrojadiza de vanilla**: mismo alcance (4
  bloques), misma atenuación con la distancia y **duración completa** de la arrojadiza. Lo hace la
  propia `ThrownSplashPotion.onHitAsPotion` de vanilla.
- Si da a un mob, **le hace el daño normal** de una flecha y además revienta.
- **Desaparece** al impactar: no se puede recoger.
- Arcos y ballestas la disparan porque está en `#minecraft:arrows`. Los **dispensadores todavía
  no** (la sueltan como objeto).
- Se ve como una **flecha con efecto vanilla** del color de la poción, con sus partículas en vuelo.
- No hace lo de las pociones de agua (apagar fuego, dañar a los sensibles al agua, rehidratar
  ajolotes): eso es privado en vanilla y queda para después.

## Abierto

1. **Cantidad:** ¿cuántas flechas por poción? (propuesta: 4).
2. **Potencia:** ¿duración completa de la arrojadiza (la prueba), la de una flecha con efecto (1/8)
   o algo entre medias?
3. **Daño:** ¿la flecha de dispersión hace también el daño de una flecha (la prueba) o solo el
   efecto?
4. **Entradas:** ¿pociones normales (bebibles) también, o solo arrojadizas? ¿Pociones con efectos
   personalizados (como las de Matcha) o solo las vanilla?
5. **Ballesta y dispensador:** ¿funcionan igual? (en la prueba la ballesta sí y el dispensador no).
6. **Aspecto:** ¿textura propia para distinguirla de la flecha con efecto vanilla?
7. **Flecha de área:** duración y tamaño de la nube.
8. **Interfaz de la mesa de flechero:** huecos (flechas, poción, catalizador, resultado) y cómo se
   abre.
