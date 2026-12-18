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

/** What the fletching table makes: [count] arrows of [kind], and whether it uses the dragon's breath. */
data class Fletched(val kind: ArrowKind, val usesDragonsBreath: Boolean) {
    val count: Int get() = Fletching.ARROWS_PER_POTION
}

/**
 * The fletching table (docs/requisitos/flechas.md): arrows and a potion make as many potion arrows
 * as arrows go in. The potion decides the kind: a splash potion makes splash arrows, or area arrows
 * with dragon's breath (as dragon's breath turns a splash potion into a lingering one in vanilla); a
 * lingering potion makes area arrows by itself.
 */
object Fletching {
    /** Arrows that one potion turns into potion arrows. */
    const val ARROWS_PER_POTION = 4

    /**
     * What [arrows] plain arrows, a potion of [potion] form (null: no potion, or one with no effects)
     * and, if [dragonsBreath], a dragon's breath make; null if they make nothing.
     */
    fun fletch(arrows: Int, potion: PotionForm?, dragonsBreath: Boolean): Fletched? {
        if (arrows < ARROWS_PER_POTION) return null
        return when (potion) {
            null, PotionForm.DRINKABLE -> null
            PotionForm.LINGERING -> Fletched(ArrowKind.AREA, usesDragonsBreath = false)
            PotionForm.SPLASH ->
                if (dragonsBreath) Fletched(ArrowKind.AREA, usesDragonsBreath = true) else Fletched(ArrowKind.SPLASH, usesDragonsBreath = false)
        }
    }
}
