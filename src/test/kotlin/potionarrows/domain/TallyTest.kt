package potionarrows.domain

//? if fabric {
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TallyTest {
    @Test
    fun marksAddUp() {
        assertEquals(Tally(3), Tally().mark().mark().mark())
    }

    @Test
    fun aFullTallyStartsAgain() {
        val full = Tally(Tally.MAX_MARKS)
        assertTrue(full.isFull)
        assertEquals(Tally(0), full.mark())
    }

    @Test
    fun marksStayInRange() {
        assertThrows(IllegalArgumentException::class.java) { Tally(-1) }
        assertThrows(IllegalArgumentException::class.java) { Tally(Tally.MAX_MARKS + 1) }
    }
}
//?}
