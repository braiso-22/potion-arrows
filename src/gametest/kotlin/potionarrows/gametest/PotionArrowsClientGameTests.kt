package potionarrows.gametest

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext
import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions
import potionarrows.client.FletchingScreen
import potionarrows.fletching.FletchingMenu

/**
 * In a real client: the potion arrows render and right-clicking a fletching table opens its screen
 * (renderers and screens are registered differently since 26.4). Screenshots to look at them
 * (versions/<v>-fabric/build/run/clientGameTest/screenshots/); they do not compare pixels.
 */
class PotionArrowsClientGameTests : FabricClientGameTest {
    override fun runTest(context: ClientGameTestContext) {
        context.worldBuilder().create().use { world ->
            val server = world.server
            server.runCommand("time set noon")
            server.runCommand("weather clear")
            // Player looking south and a bit down
            server.runCommand("tp @p 0.5 -60 0.5 0 15")

            // A poison splash arrow hanging in the air, seen from behind
            server.runCommand("summon potion_arrows:splash_arrow 0.5 -59 2.5 {NoGravity:1b,${arrow("splash_arrow", "poison")}}")
            context.waitTicks(20)
            context.takeScreenshot("potion-arrows-flecha")
            server.runCommand("kill @e[type=potion_arrows:splash_arrow]")

            // Right-click a fletching table in front of the player and fill it
            server.runCommand("setblock 0 -60 2 fletching_table")
            server.runCommand("tp @p 0.5 -60 0.5 0 45")
            context.waitTicks(5)
            context.input.holdKey { it.keyUse }
            context.waitTicks(2)
            context.input.releaseKey { it.keyUse }
            context.waitForScreen(FletchingScreen::class.java)
            server.runOnServer<RuntimeException> { s ->
                val menu = s.playerList.players.single().containerMenu as FletchingMenu
                menu.getSlot(FletchingMenu.ARROWS).set(ItemStack(Items.ARROW, 16))
                menu.getSlot(FletchingMenu.POTION).set(
                    ItemStack(Items.SPLASH_POTION).apply { set(DataComponents.POTION_CONTENTS, PotionContents(Potions.SLOWNESS)) },
                )
                menu.getSlot(FletchingMenu.DRAGONS_BREATH).set(ItemStack(Items.DRAGON_BREATH))
                menu.broadcastChanges()
            }
            context.waitTicks(5)
            context.takeScreenshot("potion-arrows-mesa")
            context.runOnClient<RuntimeException> { mc -> mc.player!!.closeContainer() }
            server.runCommand("setblock 0 -60 2 air")
            server.runCommand("kill @e[type=item]")

            // A slowness area arrow falling between two pigs leaves a cloud
            server.runCommand("tp @p 0.5 -60 0.5 0 15")
            server.runCommand("summon pig -1.5 -60 6 {NoAI:1b}")
            server.runCommand("summon pig 2.5 -60 6 {NoAI:1b}")
            server.runCommand("summon potion_arrows:area_arrow 0.5 -56 6 {Motion:[0.0,-1.0,0.0],${arrow("area_arrow", "slowness")}}")
            context.waitTicks(30)
            context.takeScreenshot("potion-arrows-nube")
        }
    }

    private fun arrow(item: String, potion: String) =
        "item:{id:\"potion_arrows:$item\",components:{\"minecraft:potion_contents\":{potion:\"minecraft:$potion\"}}}"
}
