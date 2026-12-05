package de.luckymcdev.foundryengine.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.Window;
import de.luckymcdev.foundryengine.Client;
import de.luckymcdev.foundryengine.bundle.BundleClientMod;
import de.luckymcdev.foundryengine.editor.EditorMod;
import de.luckymcdev.foundryengine.interfaces.EngineMinecraft;
import net.minecraft.client.Minecraft;
import net.minecraft.client.main.GameConfig;
import net.minecraft.gizmos.SimpleGizmoCollector;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.neoforged.neoforge.client.loading.ClientModLoader;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin to enable things when Minecraft starts, and to remove things when Minecraft closes.
 */
@Mixin(Minecraft.class)
public class MinecraftMixin implements EngineMinecraft {

	@Shadow
	@Final
	private ReloadableResourceManager resourceManager;

	@Shadow
	@Final
	private Window window;

	@Shadow
	@Final
	private SimpleGizmoCollector perTickGizmos;

	@Override
	@Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;resizeGui()V", shift = At.Shift.BEFORE))
	public void engine$init(GameConfig gameConfig, CallbackInfo ci) {
	}

	@Override
	@Inject(method = "close", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/font/providers/FreeTypeUtil;destroy()V", shift = At.Shift.BEFORE))
	public void engine$close(CallbackInfo ci) {
		if (EditorMod.isEnabled()) {
			Client.getImGuiManager().free();
		}
	}

	@WrapOperation(
		method = "buildInitialScreens",
		at = @At(
			value = "INVOKE",
			target = "Lnet/neoforged/neoforge/client/loading/ClientModLoader;completeModLoading(Ljava/lang/Runnable;)Ljava/lang/Runnable;"
		)
	)
	private Runnable engine$deferCompleteModLoading(Runnable nextStep, Operation<Runnable> original) {
		Runnable wrappedNextStep = () -> {
			if (BundleClientMod.shouldDeferCompleteModLoading()) {
				BundleClientMod.showClassFilterScreen(nextStep);
			} else {
				nextStep.run();
			}
		};
		return original.call(wrappedNextStep);
	}

	@Override
	public SimpleGizmoCollector engine$perTickGizmos() {
		return perTickGizmos;
	}
}