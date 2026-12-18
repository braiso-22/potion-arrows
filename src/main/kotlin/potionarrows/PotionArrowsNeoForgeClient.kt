package potionarrows

//? if neoforge {
/*import net.minecraft.client.renderer.entity.EntityRendererProvider
import potionarrows.client.FletchingScreen
import potionarrows.client.PotionArrowRenderer
//? if >=26.4 {
/^import net.minecraft.client.core.registries.ClientRegistries
import net.minecraft.client.gui.screens.MenuScreens
import net.neoforged.neoforge.registries.RegisterEvent
import potionarrows.fletching.FletchingMenu
^///?} else {
import net.neoforged.neoforge.client.event.EntityRenderersEvent
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent
//?}
import thedarkcolour.kotlinforforge.neoforge.forge.MOD_BUS

/** Client-only setup, kept apart so a server never loads client classes. */
object PotionArrowsNeoForgeClient {
    fun init() {
        //? if >=26.4 {
        /^// Since 26.4 renderers and screens live in client registries, under the id of their entity type or menu
        MOD_BUS.addListener<RegisterEvent> { event ->
            when (event.registryKey) {
                ClientRegistries.ENTITY_RENDERER -> for (id in listOf(ModContent.SPLASH_ARROW_ID, ModContent.AREA_ARROW_ID)) {
                    event.register(ClientRegistries.ENTITY_RENDERER, id) { EntityRendererProvider(::PotionArrowRenderer) }
                }
                ClientRegistries.MENU_SCREEN -> event.register(ClientRegistries.MENU_SCREEN, ModContent.FLETCHING_MENU_ID) {
                    MenuScreens.ScreenConstructor<FletchingMenu, FletchingScreen>(::FletchingScreen)
                }
            }
        }
        ^///?} else {
        MOD_BUS.addListener<EntityRenderersEvent.RegisterRenderers> { event ->
            event.registerEntityRenderer(ModContent.SPLASH_ARROW_ENTITY, EntityRendererProvider(::PotionArrowRenderer))
            event.registerEntityRenderer(ModContent.AREA_ARROW_ENTITY, EntityRendererProvider(::PotionArrowRenderer))
        }
        MOD_BUS.addListener<RegisterMenuScreensEvent> { event -> event.register(ModContent.FLETCHING_MENU, ::FletchingScreen) }
        //?}
    }
}
*///?}
