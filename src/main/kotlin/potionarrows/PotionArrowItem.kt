package potionarrows

import net.minecraft.core.Direction
import net.minecraft.core.Position
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.entity.projectile.arrow.AbstractArrow
import net.minecraft.world.item.ArrowItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.level.Level
import potionarrows.domain.ArrowKind

/** A splash or area arrow in the inventory: like a vanilla tipped arrow, the potion is in the stack. */
class PotionArrowItem(properties: Properties, val kind: ArrowKind) : ArrowItem(properties) {
    override fun createArrow(level: Level, itemStack: ItemStack, owner: LivingEntity, firedFromWeapon: ItemStack?): AbstractArrow =
        when (kind) {
            ArrowKind.SPLASH -> SplashArrow(level, owner, itemStack.copyWithCount(1), firedFromWeapon)
            ArrowKind.AREA -> AreaArrow(level, owner, itemStack.copyWithCount(1), firedFromWeapon)
        }

    override fun asProjectile(level: Level, position: Position, itemStack: ItemStack, direction: Direction): Projectile =
        when (kind) {
            ArrowKind.SPLASH -> SplashArrow(level, position.x(), position.y(), position.z(), itemStack.copyWithCount(1), null)
            ArrowKind.AREA -> AreaArrow(level, position.x(), position.y(), position.z(), itemStack.copyWithCount(1), null)
        }

    override fun getDefaultInstance(): ItemStack =
        super.getDefaultInstance().apply { set(DataComponents.POTION_CONTENTS, PotionContents(Potions.POISON)) }

    /** «Splash Arrow of Poison», with the same per-potion keys as vanilla tipped arrows. */
    override fun getName(itemStack: ItemStack): Component =
        itemStack.get(DataComponents.POTION_CONTENTS)?.getName("$descriptionId.effect.") ?: super.getName(itemStack)
}
