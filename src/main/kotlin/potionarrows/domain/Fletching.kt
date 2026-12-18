package potionarrows.domain

/** How a potion is used in vanilla: drunk, thrown, or thrown leaving a cloud. */
enum class PotionForm { DRINKABLE, SPLASH, LINGERING }

/** The arrows of the mod. Vanilla tipped arrows stay as they are, made in the crafting table. */
enum class ArrowKind {
    /** Bursts like a splash potion where it lands: hits the target and anyone nearby. */
    SPLASH,

    /** Leaves a cloud where it lands, like a lingering potion. */
    AREA,
}

/**
 * What the fletching table makes (docs/requisitos/flechas.md): the potion decides the kind of
 * arrow, and dragon's breath turns it into an area arrow, as it turns a splash potion into a
 * lingering one in vanilla.
 */
object Fletching {
    /** The arrow made from arrows and [potion], with or without [dragonsBreath]; null if none. */
    fun arrowFor(potion: PotionForm, dragonsBreath: Boolean): ArrowKind? = when {
        potion != PotionForm.SPLASH -> null
        dragonsBreath -> ArrowKind.AREA
        else -> ArrowKind.SPLASH
    }
}
