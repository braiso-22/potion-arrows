package potionarrows.domain

/**
 * Domain example: the rules of the tally stick, with no Minecraft and no Stonecutter comments
 * (see DomainRuleTest). Minecraft code translates game events into calls here.
 */
data class Tally(val marks: Int = 0) {
    init {
        require(marks in 0..MAX_MARKS) { "marks must be in 0..$MAX_MARKS, was $marks" }
    }

    val isFull: Boolean get() = marks == MAX_MARKS

    /** One more mark; a full tally starts again from zero. */
    fun mark(): Tally = if (isFull) Tally() else Tally(marks + 1)

    companion object {
        const val MAX_MARKS = 5
    }
}
