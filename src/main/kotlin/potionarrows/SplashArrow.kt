package potionarrows

import net.minecraft.core.BlockPos
import net.minecraft.core.component.DataComponents
import net.minecraft.core.particles.ColorParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.arrow.AbstractArrow
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult

/**
 * Splash arrow: wherever it lands (a mob, a player or a block) it bursts like a splash potion of
 * its potion, with the same reach and the same falloff, and is gone: it cannot be picked up.
 * In flight it looks like a vanilla tipped arrow of the potion's colour.
 */
class SplashArrow : AbstractArrow {
    constructor(type: EntityType<out SplashArrow>, level: Level) : super(type, level)

    constructor(level: Level, owner: LivingEntity, pickup: ItemStack, firedFromWeapon: ItemStack?) :
        super(ModContent.SPLASH_ARROW_ENTITY, owner, level, pickup, firedFromWeapon) {
        updateColor()
    }

    constructor(level: Level, x: Double, y: Double, z: Double, pickup: ItemStack, firedFromWeapon: ItemStack?) :
        super(ModContent.SPLASH_ARROW_ENTITY, x, y, z, level, pickup, firedFromWeapon) {
        updateColor()
    }

    val potion: PotionContents
        get() = pickupItemStackOrigin.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)

    /** The potion's colour, synced so that the client tints the arrow and its particles. */
    val color: Int get() = entityData.get(COLOR)

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(COLOR, NO_COLOR)
    }

    override fun setPickupItemStack(itemStack: ItemStack) {
        super.setPickupItemStack(itemStack)
        updateColor()
    }

    private fun updateColor() {
        entityData.set(COLOR, if (potion == PotionContents.EMPTY) NO_COLOR else potion.color)
    }

    override fun getDefaultPickupItem(): ItemStack = ItemStack(ModContent.SPLASH_ARROW)

    override fun tick() {
        super.tick()
        if (level().isClientSide && !isInGround && color != NO_COLOR) {
            repeat(2) {
                level().addParticle(
                    ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, color),
                    getRandomX(0.5), randomY, getRandomZ(0.5), 0.0, 0.0, 0.0,
                )
            }
        }
    }

    override fun onHit(hitResult: HitResult) {
        super.onHit(hitResult)
        val level = level() as? ServerLevel ?: return
        burst(level, hitResult)
        discard()
    }

    /**
     * Vanilla does the burst: a splash potion of the same potion, never added to the world, applies
     * its effects where the arrow landed, as if it had broken there.
     */
    private fun burst(level: ServerLevel, hitResult: HitResult) {
        val where = hitResult.location
        val potionItem = ItemStack(Items.SPLASH_POTION).apply { set(DataComponents.POTION_CONTENTS, potion) }
        val splash = ThrownSplashPotion(level, where.x, where.y, where.z, potionItem)
        splash.setOwner(getOwner())
        if (potion.hasEffects()) splash.onHitAsPotion(level, potionItem, hitResult)

        // Particles and sound of a breaking splash potion (AbstractThrownPotion.onHit)
        val instant = potion.potion().map { it.value().hasInstantEffects() }.orElse(false)
        val pos = BlockPos.containing(where)
        level.levelEvent(if (instant) INSTANT_SPLASH_EVENT else SPLASH_EVENT, pos, potion.color)
        if (!isSilent) level.levelEvent(if (instant) INSTANT_SPLASH_SOUND else SPLASH_SOUND, pos, 0)
    }

    companion object {
        private const val NO_COLOR = -1
        private val COLOR: EntityDataAccessor<Int> = SynchedEntityData.defineId(SplashArrow::class.java, EntityDataSerializers.INT)

        // Level events of AbstractThrownPotion.onHit
        private const val SPLASH_EVENT = 2002
        private const val INSTANT_SPLASH_EVENT = 2007
        private const val SPLASH_SOUND = 1053
        private const val INSTANT_SPLASH_SOUND = 1054
    }
}
