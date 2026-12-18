package potionarrows

import potionarrows.domain.Tally
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level

/** Adapter: using the stick adds a mark ([Tally]), stored in the stack. */
class TallyStickItem(properties: Properties) : Item(properties) {
    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResult {
        val stack = player.getItemInHand(hand)
        if (!level.isClientSide) mark(stack)
        return InteractionResult.SUCCESS
    }

    companion object {
        fun tally(stack: ItemStack): Tally = Tally(stack.getOrDefault(ModContent.TALLY, 0))

        fun mark(stack: ItemStack) {
            stack.set(ModContent.TALLY, tally(stack).mark().marks)
        }
    }
}
