package de.luckymcdev.foundryengine;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import de.luckymcdev.foundryengine.command.client.FoundryCommandsClient;
import de.luckymcdev.foundryengine.command.client.ItemCommandManager;
import de.luckymcdev.foundryengine.command.client.suggest.nbt.NbtSuggestions;
import de.luckymcdev.foundryengine.config.Config;
import de.luckymcdev.foundryengine.event.client.registry.RegistryEventClient;
import de.luckymcdev.foundryengine.gizmo.client.GizmoBuffer;
import de.luckymcdev.foundryengine.gizmo.client.GizmoRenderer;
import de.luckymcdev.foundryengine.render.client.EngineSceneDepth;
import de.luckymcdev.foundryengine.render.client.MeshRenderer;
import de.luckymcdev.foundryengine.render.client.obj.ObjModelManager;
import de.luckymcdev.foundryengine.tooltip.client.TooltipManager;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import net.neoforged.neoforge.client.event.*;

//? if >=26.2 {
/*import net.minecraft.client.PreferredGraphicsApi;
import de.luckymcdev.foundryengine.exception.common.EngineException;
*///?} else {
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
//?}

/**
 * Core client entrypoint — shared registry handling, commands, and render-frame coordination.
 */
@Mod(value = Common.MODID, dist = Dist.CLIENT)
public class EngineClientMod {
	public static final Identifier LOGO_TRANSPARENT = Common.id("textures/logo_transparent.png");
	public static final Identifier LOGO_BLACK = Common.id("textures/logo_black.png");
	public static final Identifier LOGO_WHITE = Common.id("textures/logo_white.png");
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final IEventBus BUS = NeoForge.EVENT_BUS;

	public EngineClientMod(IEventBus modBus, ModContainer modContainer) {
		Client.getManagers().register(new MeshRenderer());
		var objModelManager = Client.getManagers().register(new ObjModelManager());
		var itemCommandManager = Client.getManagers().register(new ItemCommandManager());
		var tooltipManager = Client.getManagers().register(new TooltipManager());
		modBus.addListener(this::onClientSetup);
		modBus.addListener(objModelManager::onAddClientReloadListeners);
		modBus.addListener(this::onRegisterMenuScreens);
		BUS.addListener(this::onRegisterCommands);
		BUS.addListener(EventPriority.HIGHEST, this::onRenderLevelStart);
		BUS.addListener(EventPriority.LOWEST, this::onRenderLevelEnd);
		BUS.addListener(this::onAfterOpaqueFeatures);
		var savedData = Common.getSavedDataManager();
		BUS.addListener(savedData::onClientTick);
		BUS.addListener(savedData::onClientLogout);
		BUS.addListener(itemCommandManager::onItemTooltip);
		BUS.addListener(tooltipManager::onItemTooltip);
		BUS.addListener(itemCommandManager::onRightClickItem);

		Config.registerClient(modContainer);
	}

	private void onClientSetup(FMLClientSetupEvent event) {
		//? if >=26.2 {
		/*if (Minecraft.getInstance().options.preferredGraphicsBackend().get() == PreferredGraphicsApi.VULKAN) {
			//throw new EngineException("Sadly due to how FoundryEngine renders its InGame Editor, Vulkan is not supported at this Time. Switch to OpenGL. or delte the Mod.");
		}
		*///?}
		NbtSuggestions.init();
		var collector = Common.getRegistryCollector();
		if (collector != null) {
			RegistryEventClient.registerRenderers(collector);
		}
	}

	private void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
		var collector = Common.getRegistryCollector();
		if (collector != null) {
			RegistryEventClient.registerMenuScreens(event, collector);
		}
	}

	private void onRegisterCommands(RegisterClientCommandsEvent event) {
		FoundryCommandsClient.registerAll(event.getDispatcher(), event.getBuildContext());
	}

	private void onAfterOpaqueFeatures(RenderLevelStageEvent.AfterOpaqueFeatures event) {
		EngineSceneDepth.update();
	}

	private void onRenderLevelStart(RenderLevelStageEvent.AfterLevel event) {
		var camState = event.getLevelRenderState().cameraRenderState;
		Client.updateMain(camState.viewRotationMatrix, camState.projectionMatrix);
		GizmoBuffer.startFrame();
		//? if >=26.2 {
		/*Client.setSubmitNodeStorage(new net.minecraft.client.renderer.SubmitNodeStorage());
		*///?}
	}

	//? if >=26.2 {
	/*private void onRenderLevelEnd(RenderLevelStageEvent.AfterLevel event) {
		var submitNodeStorage = Client.getSubmitNodeStorage();
		if (submitNodeStorage == null) {
			return;
		}
		try {
			var camState = event.getLevelRenderState().cameraRenderState;
			GizmoRenderer.render(submitNodeStorage, camState, false);
			Minecraft.getInstance().gameRenderer.featureRenderDispatcher().renderAllFeatures(submitNodeStorage);
		} finally {
			Client.setSubmitNodeStorage(null);
		}
	}
	*///?} else {
	private void onRenderLevelEnd(RenderLevelStageEvent.AfterLevel event) {
		var camState = event.getLevelRenderState().cameraRenderState;
		var mc = Minecraft.getInstance();
		var poseStack = new PoseStack();
		var bufferSource = mc.renderBuffers().bufferSource();

		var modelViewStack = RenderSystem.getModelViewStack();
		modelViewStack.pushMatrix();
		modelViewStack.mul(camState.viewRotationMatrix);
		GizmoRenderer.render(poseStack, bufferSource, camState, camState.viewRotationMatrix);
		modelViewStack.popMatrix();
	}
	//?}
}