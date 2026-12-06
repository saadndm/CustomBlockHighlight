package tektonikal.customblockhighlight.mixin;

//? if >=26.2 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.SubmitRenderPhase;
import net.fabricmc.fabric.api.client.rendering.v1.SubmitRenderPhases;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import tektonikal.customblockhighlight.config.BlockHighlightConfig;

import java.util.List;
//? if <26.3
//import net.minecraft.client.renderer.block.dispatch.BlockStateModel;

// vanilla draws cracks before the highlight (in the solid pass on 26.3), so the highlighted block's cracks move to the phase after it
@Mixin(LevelRenderer.class)
public class BreakingOverlayMixin {
	// the crack is filed here first, fabric's renderer api builds it from its own mesh so it can't be rebuilt by hand
	@Unique
	private static final SubmitNodeStorage cbh$scratch = new SubmitNodeStorage();

	//? if >=26.3 {
	@WrapOperation(method = "submitBlockDestroyAnimation", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitBreakingBlockModel(Lcom/mojang/blaze3d/vertex/PoseStack;Ljava/util/List;IZ)V"))
	private void cbh$cracksOverHighlight(SubmitNodeCollector collector, PoseStack poseStack, List<BlockStateModelPart> parts, int progress, boolean translucent, Operation<Void> original, @Local(name = "pos") BlockPos pos) {
		if (!cbh$afterHighlight(pos)) {
			original.call(collector, poseStack, parts, progress, translucent);
			return;
		}
		original.call(cbh$scratch, poseStack, parts, progress, translucent);
		cbh$moveCracks(collector, translucent);
	}
	//?} else {
	/*@WrapOperation(method = "submitBlockDestroyAnimation", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitBreakingBlockModel(Lcom/mojang/blaze3d/vertex/PoseStack;Ljava/util/List;I)V"))
	private void cbh$cracksOverHighlight(SubmitNodeCollector collector, PoseStack poseStack, List<BlockStateModelPart> parts, int progress, Operation<Void> original, @Local(name = "pos") BlockPos pos, @Local(name = "model") BlockStateModel model) {
		if (!cbh$afterHighlight(pos)) {
			original.call(collector, poseStack, parts, progress);
			return;
		}
		original.call(cbh$scratch, poseStack, parts, progress);
		cbh$moveCracks(collector, model.hasMaterialFlag(1));
	}
	*///?}

	@Unique
	private static boolean cbh$afterHighlight(BlockPos pos) {
		BlockHighlightConfig cfg = BlockHighlightConfig.getActiveInstance();
		Minecraft mc = Minecraft.getInstance();
		//? if >=26.3
		if (mc.gameRenderer.useImprovedTransparency()) return false;
		return cfg.enableModRendering && !cfg.fillOverCracks && mc.hitResult instanceof BlockHitResult hit && hit.getType() != HitResult.Type.MISS && hit.getBlockPos().equals(pos);
	}

	// translucent targets draw after terrain, where a later order runs after the highlight
	@Unique
	private static void cbh$moveCracks(SubmitNodeCollector collector, boolean translucent) {
		OrderedSubmitNodeCollector target = collector.order(translucent ? 1 : 0);
		SubmitRenderPhase<SubmitNode> phase = translucent ? SubmitRenderPhases.AFTER_TERRAIN : SubmitRenderPhases.BREAKING_OVERLAY;
		FeatureRenderPhase.Output output = (submit, strictlyOrdered) -> target.submitCustom(phase, submit);
		SubmitNodeCollection pending = cbh$scratch.order(0);
		pending.solid.sortInto(output);
		pending.breakingOverlay.sortInto(output);
	}
}
//?}
