package potionarrows

//? if fabric {
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents
import net.fabricmc.fabric.api.event.player.UseBlockCallback
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import potionarrows.fletching.FletchingTable

object PotionArrowsFabric : ModInitializer {
    override fun onInitialize() {
        PotionArrows.init()
        ModContent.registerEntityTypes { key, type -> Registry.register(BuiltInRegistries.ENTITY_TYPE, key, type) }
        ModContent.registerItems { key, item -> Registry.register(BuiltInRegistries.ITEM, key, item) }
        ModContent.registerMenus { id, type -> Registry.register(BuiltInRegistries.MENU, id, type) }

        UseBlockCallback.EVENT.register { player, level, _, hit -> FletchingTable.use(player, level, hit) }

        CreativeModeTabEvents.modifyOutputEvent(ModContent.COMBAT_TAB).register { output ->
            ModContent.potionArrows().forEach(output::accept)
        }
    }
}
//?}
