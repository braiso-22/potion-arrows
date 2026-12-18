package potionarrows

import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.alchemy.PotionContents

/**
 * Everything the mod registers. Each loader calls the `register*` functions at the right
 * moment with its own way of registering; the objects exist only after that.
 */
object ModContent {
    val SPLASH_ARROW_ID: Identifier = PotionArrows.id("splash_arrow")
    val SPLASH_ARROW_KEY: ResourceKey<Item> = ResourceKey.create(Registries.ITEM, SPLASH_ARROW_ID)
    val SPLASH_ARROW_ENTITY_KEY: ResourceKey<EntityType<*>> = ResourceKey.create(Registries.ENTITY_TYPE, SPLASH_ARROW_ID)

    /** The splash arrows go with the tipped arrows, in the combat tab. */
    val COMBAT_TAB: ResourceKey<CreativeModeTab> =
        ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("combat"))

    lateinit var SPLASH_ARROW: Item
        private set
    lateinit var SPLASH_ARROW_ENTITY: EntityType<SplashArrow>
        private set

    fun registerEntityTypes(register: (ResourceKey<EntityType<*>>, EntityType<*>) -> Unit) {
        // Same size and tracking as vanilla arrows
        SPLASH_ARROW_ENTITY = EntityType.Builder.of({ type, level -> SplashArrow(type, level) }, MobCategory.MISC)
            .noLootTable()
            .sized(0.5f, 0.5f)
            .eyeHeight(0.13f)
            .clientTrackingRange(4)
            .updateInterval(20)
            .build(SPLASH_ARROW_ENTITY_KEY)
        register(SPLASH_ARROW_ENTITY_KEY, SPLASH_ARROW_ENTITY)
    }

    fun registerItems(register: (ResourceKey<Item>, Item) -> Unit) {
        SPLASH_ARROW = SplashArrowItem(
            Item.Properties().setId(SPLASH_ARROW_KEY).component(DataComponents.POTION_CONTENTS, PotionContents.EMPTY),
        )
        register(SPLASH_ARROW_KEY, SPLASH_ARROW)
    }

    /** One splash arrow of each potion that has effects, for the creative tab. */
    fun splashArrows(): List<ItemStack> = BuiltInRegistries.POTION.listElements().toList()
        .filter { it.value().effects.isNotEmpty() }
        .map { potion -> ItemStack(SPLASH_ARROW).apply { set(DataComponents.POTION_CONTENTS, PotionContents(potion)) } }
}
