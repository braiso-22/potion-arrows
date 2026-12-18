package potionarrows

//? if neoforge {
/*import net.minecraft.core.registries.Registries
import net.neoforged.fml.common.Mod
import net.neoforged.fml.loading.FMLEnvironment
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.registries.RegisterEvent
import thedarkcolour.kotlinforforge.neoforge.forge.MOD_BUS

@Mod(PotionArrows.MOD_ID)
object PotionArrowsNeoForge {
    init {
        PotionArrows.init()

        MOD_BUS.addListener<RegisterEvent> { event ->
            when (event.registryKey) {
                Registries.ENTITY_TYPE -> ModContent.registerEntityTypes { key, type ->
                    event.register(Registries.ENTITY_TYPE, key.identifier()) { type }
                }
                Registries.ITEM -> ModContent.registerItems { key, item ->
                    event.register(Registries.ITEM, key.identifier()) { item }
                }
            }
        }

        MOD_BUS.addListener<BuildCreativeModeTabContentsEvent> { event ->
            if (event.tabKey == ModContent.COMBAT_TAB) ModContent.splashArrows().forEach { event.accept(it) }
        }

        if (FMLEnvironment.getDist().isClient) PotionArrowsNeoForgeClient.init()
    }
}
*///?}
