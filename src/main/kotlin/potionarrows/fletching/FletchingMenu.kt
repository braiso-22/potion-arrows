package potionarrows.fletching

import net.minecraft.core.component.DataComponents
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ContainerLevelAccess
import net.minecraft.world.inventory.ItemCombinerMenu
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import potionarrows.ModContent
import potionarrows.domain.Fletched
import potionarrows.domain.Fletching
import potionarrows.domain.PotionForm

/**
 * Adapter of [Fletching]: the fletching table's menu. Slots for arrows, a potion, dragon's breath and
 * the result; the result is there as soon as the inputs make something, as in the crafting table,
 * and taking it uses them up. Like the smithing table, the inputs go back to the player on closing.
 */
class FletchingMenu(containerId: Int, inventory: Inventory, access: ContainerLevelAccess) :
    ItemCombinerMenu(ModContent.FLETCHING_MENU, containerId, inventory, access, SLOTS) {

    /** On the client, which does not know where the table is. */
    constructor(containerId: Int, inventory: Inventory) : this(containerId, inventory, ContainerLevelAccess.NULL)

    override fun isValidBlock(state: BlockState): Boolean = state.`is`(Blocks.FLETCHING_TABLE)

    private fun fletched(): Fletched? = Fletching.fletch(
        arrows = inputSlots.getItem(ARROWS).count,
        potion = potionForm(inputSlots.getItem(POTION)),
        dragonsBreath = !inputSlots.getItem(DRAGONS_BREATH).isEmpty,
    )

    override fun createResult() {
        val fletched = fletched()
        val result = if (fletched == null) ItemStack.EMPTY else {
            ItemStack(ModContent.arrowItem(fletched.kind), fletched.count).apply {
                set(DataComponents.POTION_CONTENTS, inputSlots.getItem(POTION).get(DataComponents.POTION_CONTENTS))
            }
        }
        resultSlots.setItem(0, result)
    }

    override fun onTake(player: Player, carried: ItemStack) {
        val fletched = fletched() ?: return
        carried.onCraftedBy(player, carried.count)
        inputSlots.removeItem(ARROWS, Fletching.ARROWS_PER_POTION)
        inputSlots.removeItem(POTION, 1)
        if (fletched.usesDragonsBreath) inputSlots.removeItem(DRAGONS_BREATH, 1)
        access.execute { level, pos -> level.playSound(null, pos, SoundEvents.VILLAGER_WORK_FLETCHER, SoundSource.BLOCKS, 1f, 1f) }
    }

    companion object {
        const val ARROWS = 0
        const val POTION = 1
        const val DRAGONS_BREATH = 2
        const val RESULT = 3

        /** The form of a potion that has effects; null for anything else. */
        fun potionForm(stack: ItemStack): PotionForm? {
            if (!stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).hasEffects()) return null
            return when {
                stack.`is`(Items.SPLASH_POTION) -> PotionForm.SPLASH
                stack.`is`(Items.LINGERING_POTION) -> PotionForm.LINGERING
                stack.`is`(Items.POTION) -> PotionForm.DRINKABLE
                else -> null
            }
        }

        /** Positions match textures/gui/container/fletching_table.png. */
        private val SLOTS: ItemCombinerMenuSlotDefinition = ItemCombinerMenuSlotDefinition.create()
            .withSlot(ARROWS, 26, 47) { it.`is`(Items.ARROW) }
            .withSlot(POTION, 48, 47) { potionForm(it).let { form -> form == PotionForm.SPLASH || form == PotionForm.LINGERING } }
            .withSlot(DRAGONS_BREATH, 70, 47) { it.`is`(Items.DRAGON_BREATH) }
            .withResultSlot(RESULT, 124, 47)
            .build()
    }
}
