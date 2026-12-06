package tektonikal.customblockhighlight.mixin;

//? if >=26.3 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import tektonikal.customblockhighlight.config.BlockHighlightConfig;

// block entity cracks (chests, signs, skulls) go to the solid pass before the highlight, the breaking overlay phase runs after it
@Mixin(SubmitNodeCollection.class)
public class CrumblingOverlayMixin {
	// under oit this also picks oit's destroy types, which draw over the solid pass like the translucent ones
	@ModifyExpressionValue(method = "submitCrumblingOverlay", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderType;hasBlending()Z"))
	private boolean cbh$cracksOverHighlight(boolean translucent) {
		BlockHighlightConfig cfg = BlockHighlightConfig.getActiveInstance();
		return translucent || cfg.enableModRendering && !cfg.fillOverCracks;
	}
}
//?}
