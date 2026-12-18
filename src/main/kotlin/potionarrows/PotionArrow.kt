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
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult

/**
 * An arrow carrying a potion that, wherever it lands (a mob, a player or a block), breaks like a
 * thrown potion and is gone: it cannot be picked up. Vanilla does the breaking: a thrown potion of
 * the same potion, never added to the world, applies it where the arrow landed. In flight it looks
 * like a vanilla tipped arrow of the potion's colour.
 */
abstract class PotionArrow : AbstractArrow {
    constructor(type: EntityType<out PotionArrow>, level: Level) : super(type, level)

    constructor(type: EntityType<out PotionArrow>, level: Level, owner: LivingEntity, pickup: ItemStack, firedFromWeapon: ItemStack?) :
        super(type, owner, level, pickup, firedFromWeapon) {
        updateColor()
    }

    constructor(type: EntityType<out PotionArrow>, level: Level, x: Double, y: Double, z: Double, pickup: ItemStack, firedFromWeapon: ItemStack?) :
        super(type, x, y, z, level, pickup, firedFromWeapon) {
        updateColor()
    }

    val potion: PotionContents
        get() = pickupItemStackOrigin.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)

    /** The potion's colour, synced so that the client tints the arrow and its particles. */
    val color: Int get() = entityData.get(COLOR)

    /** Breaks a thrown potion of [potionItem] at [hitResult]. */
    protected abstract fun breakPotion(level: ServerLevel, potionItem: ItemStack, hitResult: HitResult)

    /** The thrown potion this arrow breaks like: a splash or a lingering potion. */
    protected abstract fun potionItem(): ItemStack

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
        val potionItem = potionItem().apply { set(DataComponents.POTION_CONTENTS, potion) }
        if (potion.hasEffects()) breakPotion(level, potionItem, hitResult)

        // Particles and sound of a breaking potion (AbstractThrownPotion.onHit)
        val instant = potion.potion().map { it.value().hasInstantEffects() }.orElse(false)
        val pos = BlockPos.containing(hitResult.location)
        level.levelEvent(if (instant) INSTANT_SPLASH_EVENT else SPLASH_EVENT, pos, potion.color)
        if (!isSilent) level.levelEvent(if (instant) INSTANT_SPLASH_SOUND else SPLASH_SOUND, pos, 0)
        discard()
    }

    companion object {
        private const val NO_COLOR = -1
        private val COLOR: EntityDataAccessor<Int> = SynchedEntityData.defineId(PotionArrow::class.java, EntityDataSerializers.INT)

        // Level events of AbstractThrownPotion.onHit
        private const val SPLASH_EVENT = 2002
        private const val INSTANT_SPLASH_EVENT = 2007
        private const val SPLASH_SOUND = 1053
        private const val INSTANT_SPLASH_SOUND = 1054
    }
}

/** Splash arrow: bursts like a splash potion, with its reach, falloff and full duration. */
class SplashArrow : PotionArrow {
    constructor(type: EntityType<out SplashArrow>, level: Level) : super(type, level)

    constructor(level: Level, owner: LivingEntity, pickup: ItemStack, firedFromWeapon: ItemStack?) :
        super(ModContent.SPLASH_ARROW_ENTITY, level, owner, pickup, firedFromWeapon)

    constructor(level: Level, x: Double, y: Double, z: Double, pickup: ItemStack, firedFromWeapon: ItemStack?) :
        super(ModContent.SPLASH_ARROW_ENTITY, level, x, y, z, pickup, firedFromWeapon)

    override fun getDefaultPickupItem(): ItemStack = ItemStack(ModContent.SPLASH_ARROW)

    override fun potionItem(): ItemStack = ItemStack(Items.SPLASH_POTION)

    override fun breakPotion(level: ServerLevel, potionItem: ItemStack, hitResult: HitResult) {
        val where = hitResult.location
        ThrownSplashPotion(level, where.x, where.y, where.z, potionItem).apply { setOwner(getOwner()) }
            .onHitAsPotion(level, potionItem, hitResult)
    }
}

/**
 * Area arrow: leaves the cloud of a lingering potion, the same as vanilla's (radius 3, about 30 s,
 * shrinking as it is used, a quarter of the duration: a lingering potion carries that scale).
 */
class AreaArrow : PotionArrow {
    constructor(type: EntityType<out AreaArrow>, level: Level) : super(type, level)

    constructor(level: Level, owner: LivingEntity, pickup: ItemStack, firedFromWeapon: ItemStack?) :
        super(ModContent.AREA_ARROW_ENTITY, level, owner, pickup, firedFromWeapon)

    constructor(level: Level, x: Double, y: Double, z: Double, pickup: ItemStack, firedFromWeapon: ItemStack?) :
        super(ModContent.AREA_ARROW_ENTITY, level, x, y, z, pickup, firedFromWeapon)

    override fun getDefaultPickupItem(): ItemStack = ItemStack(ModContent.AREA_ARROW)

    override fun potionItem(): ItemStack = ItemStack(Items.LINGERING_POTION)

    override fun breakPotion(level: ServerLevel, potionItem: ItemStack, hitResult: HitResult) {
        val where = hitResult.location
        ThrownLingeringPotion(level, where.x, where.y, where.z, potionItem).apply { setOwner(getOwner()) }
            .onHitAsPotion(level, potionItem, hitResult)
    }
}
