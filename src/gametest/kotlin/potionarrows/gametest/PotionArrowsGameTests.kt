package potionarrows.gametest

import potionarrows.ModContent
import potionarrows.TallyStickItem
import potionarrows.domain.Tally
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.item.ItemStack

/** End-to-end tests in a real server with a mock player. Requirements: docs/requisitos/. */
class PotionArrowsGameTests {
    // Marked for removal in Minecraft with no replacement yet: kept in one place.
    @Suppress("DEPRECATION")
    private fun mockPlayer(helper: GameTestHelper): ServerPlayer = helper.makeMockServerPlayerInLevel()

    @GameTest
    fun usingTheStickAddsAMarkAndStartsAgainWhenFull(helper: GameTestHelper) {
        val player = mockPlayer(helper)
        val stick = ItemStack(ModContent.TALLY_STICK)
        player.setItemInHand(InteractionHand.MAIN_HAND, stick)

        repeat(Tally.MAX_MARKS) { stick.use(helper.level, player, InteractionHand.MAIN_HAND) }
        helper.assertTrue(TallyStickItem.tally(stick).isFull, "full after ${Tally.MAX_MARKS} uses")

        stick.use(helper.level, player, InteractionHand.MAIN_HAND)
        helper.assertTrue(TallyStickItem.tally(stick) == Tally(0), "starts again after a full tally")
        helper.succeed()
    }
}
