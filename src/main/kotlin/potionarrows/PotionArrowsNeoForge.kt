package potionarrows

//? if neoforge {
/*import net.minecraft.core.registries.Registries
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.registries.RegisterEvent
import thedarkcolour.kotlinforforge.neoforge.forge.MOD_BUS

@Mod(PotionArrows.MOD_ID)
object PotionArrowsNeoForge {
    init {
        PotionArrows.init()

        MOD_BUS.addListener<RegisterEvent> { event ->
            when (event.registryKey) {
                Registries.DATA_COMPONENT_TYPE -> ModContent.registerDataComponents { id, type ->
                    event.register(Registries.DATA_COMPONENT_TYPE, id) { type }
                }
                Registries.ITEM -> ModContent.registerItems { key, item ->
                    event.register(Registries.ITEM, key.identifier()) { item }
                }
            }
        }
    }
}
*///?}
