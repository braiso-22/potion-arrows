package potionarrows

import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.alchemy.PotionContents
import potionarrows.domain.ArrowKind
import potionarrows.fletching.FletchingMenu

/**
 * Everything the mod registers. Each loader calls the `register*` functions at the right
 * moment with its own way of registering; the objects exist only after that.
 */
object ModContent {
    val SPLASH_ARROW_ID: Identifier = PotionArrows.id("splash_arrow")
    val AREA_ARROW_ID: Identifier = PotionArrows.id("area_arrow")
    val FLETCHING_MENU_ID: Identifier = PotionArrows.id("fletching_table")

    private val SPLASH_ARROW_KEY: ResourceKey<Item> = ResourceKey.create(Registries.ITEM, SPLASH_ARROW_ID)
    private val AREA_ARROW_KEY: ResourceKey<Item> = ResourceKey.create(Registries.ITEM, AREA_ARROW_ID)

    /** The potion arrows go with the tipped arrows, in the combat tab. */
    val COMBAT_TAB: ResourceKey<CreativeModeTab> =
        ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("combat"))

    lateinit var SPLASH_ARROW: Item
        private set
    lateinit var AREA_ARROW: Item
        private set
    lateinit var SPLASH_ARROW_ENTITY: EntityType<SplashArrow>
        private set
    lateinit var AREA_ARROW_ENTITY: EntityType<AreaArrow>
        private set
    lateinit var FLETCHING_MENU: MenuType<FletchingMenu>
        private set

    fun arrowItem(kind: ArrowKind): Item = when (kind) {
        ArrowKind.SPLASH -> SPLASH_ARROW
        ArrowKind.AREA -> AREA_ARROW
    }

    fun registerEntityTypes(register: (ResourceKey<EntityType<*>>, EntityType<*>) -> Unit) {
        SPLASH_ARROW_ENTITY = arrowType(SPLASH_ARROW_ID) { type, level -> SplashArrow(type, level) }
        register(SPLASH_ARROW_ENTITY_KEY, SPLASH_ARROW_ENTITY)
        AREA_ARROW_ENTITY = arrowType(AREA_ARROW_ID) { type, level -> AreaArrow(type, level) }
        register(AREA_ARROW_ENTITY_KEY, AREA_ARROW_ENTITY)
    }

    private val SPLASH_ARROW_ENTITY_KEY: ResourceKey<EntityType<*>> = ResourceKey.create(Registries.ENTITY_TYPE, SPLASH_ARROW_ID)
    private val AREA_ARROW_ENTITY_KEY: ResourceKey<EntityType<*>> = ResourceKey.create(Registries.ENTITY_TYPE, AREA_ARROW_ID)

    /** Same size and tracking as vanilla arrows. */
    private fun <T : PotionArrow> arrowType(id: Identifier, factory: EntityType.EntityFactory<T>): EntityType<T> =
        EntityType.Builder.of(factory, MobCategory.MISC)
            .noLootTable()
            .sized(0.5f, 0.5f)
            .eyeHeight(0.13f)
            .clientTrackingRange(4)
            .updateInterval(20)
            .build(ResourceKey.create(Registries.ENTITY_TYPE, id))

    fun registerItems(register: (ResourceKey<Item>, Item) -> Unit) {
        SPLASH_ARROW = PotionArrowItem(
            Item.Properties().setId(SPLASH_ARROW_KEY).component(DataComponents.POTION_CONTENTS, PotionContents.EMPTY),
            ArrowKind.SPLASH,
        )
        register(SPLASH_ARROW_KEY, SPLASH_ARROW)
        // The cloud gives a quarter of the duration, like a lingering potion's: the tooltip shows it
        AREA_ARROW = PotionArrowItem(
            Item.Properties().setId(AREA_ARROW_KEY)
                .component(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
                .component(DataComponents.POTION_DURATION_SCALE, LINGERING_DURATION_SCALE),
            ArrowKind.AREA,
        )
        register(AREA_ARROW_KEY, AREA_ARROW)
    }

    fun registerMenus(register: (Identifier, MenuType<*>) -> Unit) {
        FLETCHING_MENU = MenuType(::FletchingMenu, FeatureFlags.VANILLA_SET)
        register(FLETCHING_MENU_ID, FLETCHING_MENU)
    }

    /** One arrow of each kind for each potion that has effects, for the creative tab. */
    fun potionArrows(): List<ItemStack> {
        val potions = BuiltInRegistries.POTION.listElements().toList().filter { it.value().effects.isNotEmpty() }
        return ArrowKind.entries.flatMap { kind ->
            potions.map { potion -> ItemStack(arrowItem(kind)).apply { set(DataComponents.POTION_CONTENTS, PotionContents(potion)) } }
        }
    }

    private const val LINGERING_DURATION_SCALE = 0.25f
}
