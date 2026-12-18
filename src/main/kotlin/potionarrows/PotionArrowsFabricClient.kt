package potionarrows

//? if fabric {
import net.fabricmc.api.ClientModInitializer
import potionarrows.client.SplashArrowRenderer
//? if >=26.4 {
/*import net.minecraft.client.core.registries.BuiltInClientRegistries
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.core.Registry
*///?} else {
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry
//?}

object PotionArrowsFabricClient : ClientModInitializer {
    override fun onInitializeClient() {
        //? if >=26.4 {
        /*// Since 26.4 entity renderers live in a client registry, under the id of their entity type
        Registry.register(
            BuiltInClientRegistries.ENTITY_RENDERER,
            ModContent.SPLASH_ARROW_ID,
            EntityRendererProvider { context -> SplashArrowRenderer(context) },
        )
        *///?} else {
        EntityRendererRegistry.register(ModContent.SPLASH_ARROW_ENTITY) { context -> SplashArrowRenderer(context) }
        //?}
    }
}
//?}
