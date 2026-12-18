package potionarrows.domain

//? if fabric {
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class FletchingTest {
    private val enough = Fletching.ARROWS_PER_POTION

    @Test
    fun aSplashPotionMakesFourSplashArrows() {
        val fletched = Fletching.fletch(enough, PotionForm.SPLASH, dragonsBreath = false)
        assertEquals(Fletched(ArrowKind.SPLASH, usesDragonsBreath = false), fletched)
        assertEquals(4, fletched?.count)
    }

    @Test
    fun dragonsBreathTurnsThemIntoAreaArrows() {
        assertEquals(Fletched(ArrowKind.AREA, usesDragonsBreath = true), Fletching.fletch(enough, PotionForm.SPLASH, dragonsBreath = true))
    }

    @Test
    fun aLingeringPotionMakesAreaArrowsWithoutUsingDragonsBreath() {
        for (dragonsBreath in listOf(false, true)) {
            assertEquals(Fletched(ArrowKind.AREA, usesDragonsBreath = false), Fletching.fletch(enough, PotionForm.LINGERING, dragonsBreath))
        }
    }

    @Test
    fun drinkablePotionsOrNoPotionMakeNothing() {
        for (potion in listOf(PotionForm.DRINKABLE, null)) {
            for (dragonsBreath in listOf(false, true)) {
                assertNull(Fletching.fletch(enough, potion, dragonsBreath), "$potion, dragon's breath $dragonsBreath")
            }
        }
    }

    @Test
    fun fewerArrowsThanAPotionMakesMakeNothing() {
        assertNull(Fletching.fletch(enough - 1, PotionForm.SPLASH, dragonsBreath = false))
        assertEquals(ArrowKind.SPLASH, Fletching.fletch(64, PotionForm.SPLASH, dragonsBreath = false)?.kind)
    }
}
//?}
