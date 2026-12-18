package potionarrows

//? if neoforge {
/*import net.minecraft.core.registries.Registries
import net.minecraft.world.InteractionResult
import net.neoforged.fml.common.Mod
import net.neoforged.fml.loading.FMLEnvironment
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent
import net.neoforged.neoforge.registries.RegisterEvent
import potionarrows.fletching.FletchingTable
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
                Registries.MENU -> ModContent.registerMenus { id, type ->
                    event.register(Registries.MENU, id) { type }
                }
            }
        }

        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.RightClickBlock::class.java) { event ->
            val result = FletchingTable.use(event.entity, event.level, event.hitVec)
            if (result != InteractionResult.PASS) {
                event.isCanceled = true
                event.cancellationResult = result
            }
        }

        MOD_BUS.addListener<BuildCreativeModeTabContentsEvent> { event ->
            if (event.tabKey == ModContent.COMBAT_TAB) ModContent.potionArrows().forEach { event.accept(it) }
        }

        if (FMLEnvironment.getDist().isClient) PotionArrowsNeoForgeClient.init()
    }
}
*///?}
