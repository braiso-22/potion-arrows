package potionarrows.gametest

import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.component.DataComponents
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.server.level.ServerPlayer
import net.minecraft.tags.ItemTags
import net.minecraft.world.InteractionHand
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.AreaEffectCloud
// Entity types moved to EntityTypes in 26.2
//? if >=26.2 {
import net.minecraft.world.entity.EntityTypes
//?} else {
/*import net.minecraft.world.entity.EntityType as EntityTypes
*///?}
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.inventory.ContainerLevelAccess
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import potionarrows.AreaArrow
import potionarrows.ModContent
import potionarrows.PotionArrow
import potionarrows.SplashArrow
import potionarrows.fletching.FletchingMenu

/** End-to-end tests in a real server with a mock player. Requirements: docs/requisitos/flechas.md. */
class PotionArrowsGameTests {
    // Marked for removal in Minecraft with no replacement yet: kept in one place.
    @Suppress("DEPRECATION")
    private fun mockPlayer(helper: GameTestHelper): ServerPlayer = helper.makeMockServerPlayerInLevel()

    private fun slowness(item: Item, count: Int = 1): ItemStack =
        ItemStack(item, count).apply { set(DataComponents.POTION_CONTENTS, PotionContents(Potions.SLOWNESS)) }

    private fun floor(helper: GameTestHelper) {
        for (x in 0..7) for (z in 0..7) helper.setBlock(BlockPos(x, 0, z), Blocks.STONE)
    }

    private fun pig(helper: GameTestHelper, x: Int, z: Int): LivingEntity =
        helper.spawn(EntityTypes.PIG, BlockPos(x, 1, z)).apply { setNoAi(true) }

    /** A potion arrow made by [arrow] at [from] (relative), flying with [velocity]. */
    private fun <T : PotionArrow> shoot(helper: GameTestHelper, from: Vec3, velocity: Vec3, arrow: (Vec3) -> T): T {
        val at = helper.absoluteVec(from)
        return arrow(at).also {
            it.deltaMovement = velocity
            helper.level.addFreshEntity(it)
        }
    }

    private fun splashArrow(helper: GameTestHelper, from: Vec3, velocity: Vec3) = shoot(helper, from, velocity) { at ->
        SplashArrow(helper.level, at.x, at.y, at.z, slowness(ModContent.SPLASH_ARROW), null)
    }

    private fun slowed(entity: LivingEntity) = entity.hasEffect(MobEffects.SLOWNESS)

    @GameTest
    fun potionArrowsAreArrows(helper: GameTestHelper) {
        // Bows, crossbows and the creative tab take them because they are in #arrows
        for (item in listOf(ModContent.SPLASH_ARROW, ModContent.AREA_ARROW)) {
            helper.assertTrue(ItemStack(item).`is`(ItemTags.ARROWS), "$item is in #minecraft:arrows")
        }
        helper.succeed()
    }

    @GameTest
    fun hittingTheGroundSplashesTheMobsAround(helper: GameTestHelper) {
        floor(helper)
        val near = pig(helper, 2, 4)
        val far = pig(helper, 7, 4)
        // Straight down next to the near pig; the reach (4 blocks) counts to the pig's hitbox, and
        // the far one's is more than 5 blocks away
        val arrow = splashArrow(helper, Vec3(1.5, 3.0, 4.5), Vec3(0.0, -1.0, 0.0))

        helper.succeedWhen {
            helper.assertTrue(arrow.isRemoved, "the arrow is gone after bursting")
            helper.assertTrue(slowed(near), "the pig next to the arrow gets the potion")
            helper.assertFalse(slowed(far), "the pig out of reach does not")
        }
    }

    @GameTest
    fun hittingAMobHurtsItAndSplashesTheOnesNextToIt(helper: GameTestHelper) {
        floor(helper)
        val target = pig(helper, 4, 4)
        val neighbour = pig(helper, 4, 6)
        val arrow = splashArrow(helper, Vec3(1.5, 1.5, 4.5), Vec3(1.5, 0.0, 0.0))

        helper.succeedWhen {
            helper.assertTrue(arrow.isRemoved, "the arrow is gone after bursting")
            helper.assertTrue(target.health < target.maxHealth, "the arrow still hurts what it hits")
            helper.assertTrue(slowed(target), "the target gets the potion")
            helper.assertTrue(slowed(neighbour), "and so does the pig next to it")
        }
    }

    @GameTest
    fun anAreaArrowLeavesALingeringCloud(helper: GameTestHelper) {
        floor(helper)
        val pig = pig(helper, 4, 4)
        val arrow = shoot(helper, Vec3(3.5, 3.0, 3.5), Vec3(0.0, -1.0, 0.0)) { at ->
            AreaArrow(helper.level, at.x, at.y, at.z, slowness(ModContent.AREA_ARROW), null)
        }
        val area = AABB.encapsulatingFullBlocks(helper.absolutePos(BlockPos(0, 0, 0)), helper.absolutePos(BlockPos(7, 4, 7)))

        helper.succeedWhen {
            helper.assertTrue(arrow.isRemoved, "the arrow is gone after breaking")
            val clouds = helper.level.getEntitiesOfClass(AreaEffectCloud::class.java, area)
            helper.assertTrue(clouds.size == 1, "it leaves one cloud, found ${clouds.size}")
            helper.assertTrue(clouds.single().radius <= 3f, "the cloud of a lingering potion (radius 3)")
            helper.assertTrue(slowed(pig), "the pig standing in the cloud gets the potion")
        }
    }

    // Fletching table

    private fun fletchingMenu(helper: GameTestHelper, player: ServerPlayer): FletchingMenu {
        helper.setBlock(BlockPos(1, 1, 1), Blocks.FLETCHING_TABLE)
        return FletchingMenu(1, player.inventory, ContainerLevelAccess.create(helper.level, helper.absolutePos(BlockPos(1, 1, 1))))
    }

    /** Puts the inputs in, takes the result as the player would and returns it (empty if none). */
    private fun fletch(menu: FletchingMenu, player: ServerPlayer, arrows: ItemStack, potion: ItemStack, dragonsBreath: ItemStack): ItemStack {
        menu.getSlot(FletchingMenu.ARROWS).set(arrows)
        menu.getSlot(FletchingMenu.POTION).set(potion)
        menu.getSlot(FletchingMenu.DRAGONS_BREATH).set(dragonsBreath)
        menu.clicked(FletchingMenu.RESULT, 0, ContainerInput.PICKUP, player)
        return menu.carried.copy().also { menu.carried = ItemStack.EMPTY }
    }

    private fun GameTestHelper.assertStack(expected: Item, count: Int, actual: ItemStack, what: String) {
        assertTrue(actual.`is`(expected) && actual.count == count, "$what: expected $count $expected, got $actual")
    }

    @GameTest
    fun theFletchingTableMakesFourArrowsFromArrowsAndAPotion(helper: GameTestHelper) {
        val player = mockPlayer(helper)
        val menu = fletchingMenu(helper, player)

        val splash = fletch(menu, player, ItemStack(Items.ARROW, 10), slowness(Items.SPLASH_POTION), ItemStack.EMPTY)
        helper.assertStack(ModContent.SPLASH_ARROW, 4, splash, "arrows + splash potion")
        helper.assertTrue(splash.get(DataComponents.POTION_CONTENTS) == PotionContents(Potions.SLOWNESS), "the arrows carry the potion")
        helper.assertStack(Items.ARROW, 6, menu.getSlot(FletchingMenu.ARROWS).item, "four arrows used")
        helper.assertTrue(menu.getSlot(FletchingMenu.POTION).item.isEmpty, "the potion is used")
        helper.succeed()
    }

    @GameTest
    fun dragonsBreathTurnsASplashPotionIntoAreaArrows(helper: GameTestHelper) {
        val player = mockPlayer(helper)
        val menu = fletchingMenu(helper, player)

        val area = fletch(menu, player, ItemStack(Items.ARROW, 4), slowness(Items.SPLASH_POTION), ItemStack(Items.DRAGON_BREATH, 2))
        helper.assertStack(ModContent.AREA_ARROW, 4, area, "arrows + splash potion + dragon's breath")
        helper.assertStack(Items.DRAGON_BREATH, 1, menu.getSlot(FletchingMenu.DRAGONS_BREATH).item, "one dragon's breath used")
        helper.succeed()
    }

    @GameTest
    fun aLingeringPotionMakesAreaArrowsWithoutUsingDragonsBreath(helper: GameTestHelper) {
        val player = mockPlayer(helper)
        val menu = fletchingMenu(helper, player)

        val area = fletch(menu, player, ItemStack(Items.ARROW, 4), slowness(Items.LINGERING_POTION), ItemStack(Items.DRAGON_BREATH, 2))
        helper.assertStack(ModContent.AREA_ARROW, 4, area, "arrows + lingering potion")
        helper.assertStack(Items.DRAGON_BREATH, 2, menu.getSlot(FletchingMenu.DRAGONS_BREATH).item, "no dragon's breath used")
        helper.succeed()
    }

    @GameTest
    fun drinkablePotionsAndTooFewArrowsMakeNothing(helper: GameTestHelper) {
        val player = mockPlayer(helper)
        val menu = fletchingMenu(helper, player)

        helper.assertFalse(menu.getSlot(FletchingMenu.POTION).mayPlace(slowness(Items.POTION)), "a drinkable potion does not go in")
        helper.assertFalse(menu.getSlot(FletchingMenu.POTION).mayPlace(ItemStack(Items.SPLASH_POTION)), "nor a potion with no effects")
        helper.assertFalse(menu.getSlot(FletchingMenu.ARROWS).mayPlace(slowness(Items.TIPPED_ARROW)), "only plain arrows go in")

        val nothing = fletch(menu, player, ItemStack(Items.ARROW, 3), slowness(Items.SPLASH_POTION), ItemStack.EMPTY)
        helper.assertTrue(nothing.isEmpty, "three arrows are not enough, got $nothing")
        helper.assertStack(Items.ARROW, 3, menu.getSlot(FletchingMenu.ARROWS).item, "nothing used")
        helper.succeed()
    }

    @GameTest
    fun rightClickingAFletchingTableOpensIt(helper: GameTestHelper) {
        val player = mockPlayer(helper)
        val pos = helper.absolutePos(BlockPos(1, 1, 1))
        helper.setBlock(BlockPos(1, 1, 1), Blocks.FLETCHING_TABLE)

        // Through the game mode, where the loaders fire their right-click events
        val hit = BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)
        player.gameMode.useItemOn(player, helper.level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, hit)
        helper.assertTrue(player.containerMenu is FletchingMenu, "the fletching table's menu is open, got ${player.containerMenu}")
        helper.succeed()
    }
}
