package potionarrows

//? if fabric {
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.fabricmc.api.ModInitializer

object PotionArrowsFabric : ModInitializer {
    override fun onInitialize() {
        PotionArrows.init()
        ModContent.registerDataComponents { id, type -> Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id, type) }
        ModContent.registerItems { key, item -> Registry.register(BuiltInRegistries.ITEM, key, item) }
    }
}
//?}
