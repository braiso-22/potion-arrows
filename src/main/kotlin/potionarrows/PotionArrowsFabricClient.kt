package potionarrows

//? if fabric {
import net.fabricmc.api.ClientModInitializer
import net.minecraft.client.gui.screens.MenuScreens
import net.minecraft.client.renderer.entity.EntityRendererProvider
import potionarrows.client.FletchingScreen
import potionarrows.client.PotionArrowRenderer
//? if >=26.4 {
/*import net.minecraft.client.core.registries.BuiltInClientRegistries
import net.minecraft.core.Registry
import net.minecraft.core.WritableRegistry
*///?} else {
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry
//?}

object PotionArrowsFabricClient : ClientModInitializer {
    override fun onInitializeClient() {
        //? if >=26.4 {
        /*// Since 26.4 renderers and screens live in client registries, under the id of their entity type or menu
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, ModContent.SPLASH_ARROW_ID, EntityRendererProvider(::PotionArrowRenderer))
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, ModContent.AREA_ARROW_ID, EntityRendererProvider(::PotionArrowRenderer))
        @Suppress("UNCHECKED_CAST")
        val screens = BuiltInClientRegistries.MENU_SCREEN as WritableRegistry<MenuScreens.ScreenConstructor<*, *>>
        MenuScreens.register(screens, ModContent.FLETCHING_MENU, ::FletchingScreen)
        *///?} else {
        EntityRendererRegistry.register(ModContent.SPLASH_ARROW_ENTITY, EntityRendererProvider(::PotionArrowRenderer))
        EntityRendererRegistry.register(ModContent.AREA_ARROW_ENTITY, EntityRendererProvider(::PotionArrowRenderer))
        MenuScreens.register(ModContent.FLETCHING_MENU, ::FletchingScreen)
        //?}
    }
}
//?}
