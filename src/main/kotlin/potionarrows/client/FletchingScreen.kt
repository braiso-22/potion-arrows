package potionarrows.client

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.player.Inventory
import potionarrows.PotionArrows
import potionarrows.fletching.FletchingMenu

/** The fletching table's screen: vanilla's ItemCombinerScreen draws the background and the slots. */
class FletchingScreen(menu: FletchingMenu, inventory: Inventory, title: Component) :
    ItemCombinerScreen<FletchingMenu>(menu, inventory, title, TEXTURE) {

    // Nothing goes wrong in the fletching table: either the inputs make arrows or they do not
    override fun extractErrorIcon(graphics: GuiGraphicsExtractor, xo: Int, yo: Int) {}

    private companion object {
        val TEXTURE: Identifier = PotionArrows.id("textures/gui/container/fletching_table.png")
    }
}
