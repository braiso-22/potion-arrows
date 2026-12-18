package potionarrows.client

import net.minecraft.client.renderer.entity.ArrowRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.TippableArrowRenderer
import net.minecraft.client.renderer.entity.state.ArrowRenderState
import net.minecraft.resources.Identifier
import potionarrows.SplashArrow

/** For now a splash arrow looks like a vanilla tipped arrow. */
class SplashArrowRenderer(context: EntityRendererProvider.Context) : ArrowRenderer<SplashArrow, ArrowRenderState>(context) {
    override fun getTextureLocation(state: ArrowRenderState): Identifier = TippableArrowRenderer.TIPPED_ARROW_LOCATION

    override fun createRenderState(): ArrowRenderState = ArrowRenderState()
}
