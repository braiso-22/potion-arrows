package potionarrows.client

import net.minecraft.client.renderer.entity.ArrowRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.TippableArrowRenderer
import net.minecraft.client.renderer.entity.state.ArrowRenderState
import net.minecraft.resources.Identifier
import potionarrows.PotionArrow

/** For now splash and area arrows look like a vanilla tipped arrow. */
class PotionArrowRenderer<T : PotionArrow>(context: EntityRendererProvider.Context) : ArrowRenderer<T, ArrowRenderState>(context) {
    override fun getTextureLocation(state: ArrowRenderState): Identifier = TippableArrowRenderer.TIPPED_ARROW_LOCATION

    override fun createRenderState(): ArrowRenderState = ArrowRenderState()
}
