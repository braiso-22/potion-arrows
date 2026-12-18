package potionarrows.domain

//? if fabric {
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class FletchingTest {
    @Test
    fun aSplashPotionMakesSplashArrows() {
        assertEquals(ArrowKind.SPLASH, Fletching.arrowFor(PotionForm.SPLASH, dragonsBreath = false))
    }

    @Test
    fun dragonsBreathTurnsThemIntoAreaArrows() {
        assertEquals(ArrowKind.AREA, Fletching.arrowFor(PotionForm.SPLASH, dragonsBreath = true))
    }

    @Test
    fun otherPotionsMakeNothing() {
        for (form in listOf(PotionForm.DRINKABLE, PotionForm.LINGERING)) {
            for (dragonsBreath in listOf(false, true)) {
                assertNull(Fletching.arrowFor(form, dragonsBreath), "$form, dragon's breath $dragonsBreath")
            }
        }
    }
}
//?}
