package potionarrows.gametest

import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.BlockPos
import net.minecraft.core.component.DataComponents
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.tags.ItemTags
import net.minecraft.world.effect.MobEffects
// Entity types moved to EntityTypes in 26.2
//? if >=26.2 {
import net.minecraft.world.entity.EntityTypes
//?} else {
/*import net.minecraft.world.entity.EntityType as EntityTypes
*///?}
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.phys.Vec3
import potionarrows.ModContent
import potionarrows.SplashArrow

/** End-to-end tests in a real server. Requirements: docs/requisitos/. */
class PotionArrowsGameTests {
    private fun slownessArrows(): ItemStack =
        ItemStack(ModContent.SPLASH_ARROW).apply { set(DataComponents.POTION_CONTENTS, PotionContents(Potions.SLOWNESS)) }

    private fun floor(helper: GameTestHelper) {
        for (x in 0..7) for (z in 0..7) helper.setBlock(BlockPos(x, 0, z), Blocks.STONE)
    }

    /** A splash arrow of slowness at [from] (relative), flying with [velocity]. */
    private fun shoot(helper: GameTestHelper, from: Vec3, velocity: Vec3): SplashArrow {
        val at = helper.absoluteVec(from)
        val arrow = SplashArrow(helper.level, at.x, at.y, at.z, slownessArrows(), null)
        arrow.deltaMovement = velocity
        helper.level.addFreshEntity(arrow)
        return arrow
    }

    private fun slowed(entity: LivingEntity) = entity.hasEffect(MobEffects.SLOWNESS)

    @GameTest
    fun splashArrowsAreArrows(helper: GameTestHelper) {
        // Bows, crossbows and the creative tab take them because they are in #arrows
        helper.assertTrue(slownessArrows().`is`(ItemTags.ARROWS), "splash arrows are in #minecraft:arrows")
        helper.succeed()
    }

    @GameTest
    fun hittingTheGroundSplashesTheMobsAround(helper: GameTestHelper) {
        floor(helper)
        val near = helper.spawn(EntityTypes.PIG, BlockPos(2, 1, 4))
        val far = helper.spawn(EntityTypes.PIG, BlockPos(7, 1, 4))
        near.setNoAi(true)
        far.setNoAi(true)
        // Straight down next to the near pig; the reach (4 blocks) counts to the pig's hitbox, and
        // the far one's is more than 5 blocks away
        val arrow = shoot(helper, Vec3(1.5, 3.0, 4.5), Vec3(0.0, -1.0, 0.0))

        helper.succeedWhen {
            helper.assertTrue(arrow.isRemoved, "the arrow is gone after bursting")
            helper.assertTrue(slowed(near), "the pig next to the arrow gets the potion")
            helper.assertFalse(slowed(far), "the pig out of reach does not")
        }
    }

    @GameTest
    fun hittingAMobHurtsItAndSplashesTheOnesNextToIt(helper: GameTestHelper) {
        floor(helper)
        val target = helper.spawn(EntityTypes.PIG, BlockPos(4, 1, 4))
        val neighbour = helper.spawn(EntityTypes.PIG, BlockPos(4, 1, 6))
        target.setNoAi(true)
        neighbour.setNoAi(true)
        val arrow = shoot(helper, Vec3(1.5, 1.5, 4.5), Vec3(1.5, 0.0, 0.0))

        helper.succeedWhen {
            helper.assertTrue(arrow.isRemoved, "the arrow is gone after bursting")
            helper.assertTrue(target.health < target.maxHealth, "the arrow still hurts what it hits")
            helper.assertTrue(slowed(target), "the target gets the potion")
            helper.assertTrue(slowed(neighbour), "and so does the pig next to it")
        }
    }
}
