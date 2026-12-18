package potionarrows.gametest

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext

/**
 * In a real client: the splash arrow renders (its renderer is registered differently since 26.4)
 * and screenshots to look at it (run/screenshots/). They do not compare pixels.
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
            server.runCommand("summon potion_arrows:splash_arrow 0.5 -59 2.5 {NoGravity:1b,${arrow("poison")}}")
            context.waitTicks(20)
            context.takeScreenshot("potion-arrows-flecha")

            // A slowness splash arrow falling between two pigs: both get the potion
            server.runCommand("summon pig -1 -60 6 {NoAI:1b}")
            server.runCommand("summon pig 2 -60 6 {NoAI:1b}")
            server.runCommand("summon potion_arrows:splash_arrow 0.5 -56 6 {Motion:[0.0,-1.0,0.0],${arrow("slowness")}}")
            context.waitTicks(4)
            context.takeScreenshot("potion-arrows-revienta")
            context.waitTicks(30)
            context.takeScreenshot("potion-arrows-cerdos-lentos")
        }
    }

    private fun arrow(potion: String) =
        "item:{id:\"potion_arrows:splash_arrow\",components:{\"minecraft:potion_contents\":{potion:\"minecraft:$potion\"}}}"
}
