package potionarrows

//? if neoforge {
/*import potionarrows.client.SplashArrowRenderer
//? if >=26.4 {
/^import net.minecraft.client.core.registries.ClientRegistries
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.neoforged.neoforge.registries.RegisterEvent
^///?} else {
import net.neoforged.neoforge.client.event.EntityRenderersEvent
//?}
import thedarkcolour.kotlinforforge.neoforge.forge.MOD_BUS

/** Client-only setup, kept apart so a server never loads client classes. */
object PotionArrowsNeoForgeClient {
    fun init() {
        //? if >=26.4 {
        /^// Since 26.4 entity renderers live in a client registry, under the id of their entity type
        MOD_BUS.addListener<RegisterEvent> { event ->
            if (event.registryKey == ClientRegistries.ENTITY_RENDERER) {
                event.register(ClientRegistries.ENTITY_RENDERER, ModContent.SPLASH_ARROW_ID) {
                    EntityRendererProvider { context -> SplashArrowRenderer(context) }
                }
            }
        }
        ^///?} else {
        MOD_BUS.addListener<EntityRenderersEvent.RegisterRenderers> { event ->
            event.registerEntityRenderer(ModContent.SPLASH_ARROW_ENTITY) { context -> SplashArrowRenderer(context) }
        }
        //?}
    }
}
*///?}
