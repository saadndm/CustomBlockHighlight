package tektonikal.customblockhighlight.mixin;

//? if >1.8.9 && <26.2 {
/*import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tektonikal.customblockhighlight.Renderer;

// the highlight draws where vanilla draws its outline, right before or after the crack flush and before translucent terrain
@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
	//? if >=26.1 {
	/^@Inject(method = "lambda$addMainPass$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;endBatch()V", ordinal = 2))
	private void cbh$beforeCracks(CallbackInfo ci) {
		Renderer.drawAt(Renderer.Slot.BEFORE_CRACKS);
	}

	@WrapWithCondition(method = "lambda$addMainPass$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;endBatch()V", ordinal = 2))
	private boolean cbh$deferCracks(MultiBufferSource.BufferSource cracks) {
		return !Renderer.deferCracks();
	}

	@Inject(method = "lambda$addMainPass$0", at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiling/ProfilerFiller;push(Ljava/lang/String;)V", args = "ldc=translucentTerrain"))
	private void cbh$afterCracks(CallbackInfo ci) {
		Renderer.drawAt(Renderer.Slot.AFTER_CRACKS);
	}
	^///?} elif >=1.21.10 {
	/^@Inject(method = "method_62214", at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiling/ProfilerFiller;push(Ljava/lang/String;)V", args = "ldc=destroyProgress"))
	private void cbh$beforeCracks(CallbackInfo ci) {
		Renderer.drawAt(Renderer.Slot.BEFORE_CRACKS);
	}

	@WrapWithCondition(method = "method_62214", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;endBatch()V", ordinal = 0))
	private boolean cbh$deferCracks(MultiBufferSource.BufferSource cracks) {
		return !Renderer.deferCracks();
	}

	@Inject(method = "method_62214", at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiling/ProfilerFiller;push(Ljava/lang/String;)V", args = "ldc=translucent"))
	private void cbh$afterCracks(CallbackInfo ci) {
		Renderer.drawAt(Renderer.Slot.AFTER_CRACKS);
	}
	^///?} elif >=1.21.2 {
	/^@Inject(method = "method_62214", at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V", args = "ldc=destroyProgress"))
	private void cbh$beforeCracks(CallbackInfo ci) {
		Renderer.drawAt(Renderer.Slot.BEFORE_CRACKS);
	}

	@WrapWithCondition(method = "method_62214", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;endBatch()V", ordinal = 0))
	private boolean cbh$deferCracks(MultiBufferSource.BufferSource cracks) {
		return !Renderer.deferCracks();
	}

	@Inject(method = "method_62214", at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V", args = "ldc=translucent"))
	private void cbh$afterCracks(CallbackInfo ci) {
		Renderer.drawAt(Renderer.Slot.AFTER_CRACKS);
	}
	^///?} else {
	/^@Inject(method = "renderLevel", at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V", args = "ldc=destroyProgress"))
	private void cbh$beforeCracks(CallbackInfo ci) {
		Renderer.drawAt(Renderer.Slot.BEFORE_CRACKS);
	}

	@WrapWithCondition(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;endBatch()V", ordinal = 0))
	private boolean cbh$deferCracks(MultiBufferSource.BufferSource cracks) {
		return !Renderer.deferCracks();
	}

	@Inject(method = "renderLevel", at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V", args = "ldc=translucent"))
	private void cbh$afterCracks(CallbackInfo ci) {
		Renderer.drawAt(Renderer.Slot.AFTER_CRACKS);
	}
	^///?}
}
*///?}
