package potionarrows

import com.mojang.serialization.Codec
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.Registries
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.Item

/**
 * Everything the mod registers. Each loader calls the `register*` functions at the right
 * moment with its own way of registering; the objects exist only after that.
 */
object ModContent {
    val TALLY_STICK_KEY: ResourceKey<Item> = ResourceKey.create(Registries.ITEM, PotionArrows.id("tally_stick"))
    val TALLY_ID: Identifier = PotionArrows.id("tally")

    lateinit var TALLY: DataComponentType<Int>
        private set
    lateinit var TALLY_STICK: Item
        private set

    fun registerDataComponents(register: (Identifier, DataComponentType<*>) -> Unit) {
        TALLY = DataComponentType.builder<Int>()
            .persistent(Codec.INT)
            .networkSynchronized(ByteBufCodecs.VAR_INT)
            .build()
        register(TALLY_ID, TALLY)
    }

    fun registerItems(register: (ResourceKey<Item>, Item) -> Unit) {
        TALLY_STICK = TallyStickItem(Item.Properties().setId(TALLY_STICK_KEY).stacksTo(1))
        register(TALLY_STICK_KEY, TALLY_STICK)
    }
}
