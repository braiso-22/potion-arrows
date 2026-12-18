package potionarrows.fletching

import net.minecraft.world.InteractionResult
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ContainerLevelAccess
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.phys.BlockHitResult

/**
 * Right-clicking a fletching table opens [FletchingMenu]. In vanilla it is a plain block with no use,
 * so each loader calls [use] from its own right-click event.
 */
object FletchingTable {
    /** SUCCESS if it opened (or, on the client, will open) the menu; PASS to let the game go on. */
    fun use(player: Player, level: Level, hit: BlockHitResult): InteractionResult {
        val pos = hit.blockPos
        if (player.isSpectator || !level.getBlockState(pos).`is`(Blocks.FLETCHING_TABLE)) return InteractionResult.PASS
        // Sneaking with something in hand places it, as with the crafting table
        if (player.isSecondaryUseActive && !(player.mainHandItem.isEmpty && player.offhandItem.isEmpty)) return InteractionResult.PASS
        if (!level.isClientSide) {
            player.openMenu(
                SimpleMenuProvider(
                    { containerId, inventory, _ -> FletchingMenu(containerId, inventory, ContainerLevelAccess.create(level, pos)) },
                    Blocks.FLETCHING_TABLE.name,
                ),
            )
        }
        return InteractionResult.SUCCESS
    }
}
