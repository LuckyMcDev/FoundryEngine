package de.luckymcdev.foundryengine.area.client;

import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.area.client.module.AreaRenderModule;
import de.luckymcdev.foundryengine.area.common.AABBArea;
import de.luckymcdev.foundryengine.area.common.Area;
import de.luckymcdev.foundryengine.gizmo.client.WorldGizmo;
import de.luckymcdev.foundryengine.manager.common.EngineManager;
import de.luckymcdev.foundryengine.util.common.color.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.jspecify.annotations.Nullable;

import java.util.List;
import de.luckymcdev.foundryengine.Client;

public class ClientAreaManager implements EngineManager {
	private final double HANDLE_SIZE = 0.125;

	public @Nullable Area selectedCornerArea;
	public boolean draggingMin = false;
	public double storedDistance = 0;

	public void render() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null) {
			return;
		}

		ClientLevel level = mc.level;
		List<Area> areas = Common.getAreaManager().getAreasForDimension(level.dimension());
		if (areas == null || areas.isEmpty()) {
			return;
		}

		Vec3 eye = mc.player.getEyePosition();
		Vec3 look = mc.player.getViewVector(1.0f);

		for (Area area : areas) {
			WorldGizmo.renderOutline(area.bounds(), area.color(), 4.0f);

			if (area instanceof AABBArea) {
				var b = area.bounds();
				Vec3 min = new Vec3(b.minX, b.minY, b.minZ);
				Vec3 max = new Vec3(b.maxX, b.maxY, b.maxZ);

				boolean isSelected = selectedCornerArea != null && selectedCornerArea.id().equals(area.id());
				boolean hoverMin = WorldGizmo.isHovered(min, eye, look);
				boolean hoverMax = WorldGizmo.isHovered(max, eye, look);

				Color minColor = (isSelected && draggingMin) || hoverMin ? Color.ORANGE : Color.WHITE;
				Color maxColor = (isSelected && !draggingMin) || hoverMax ? Color.ORANGE : Color.WHITE;
				WorldGizmo.renderBox(min, HANDLE_SIZE, minColor);
				WorldGizmo.renderBox(max, HANDLE_SIZE, maxColor);
			}
		}
	}

	//? if >=26.2 {
	/*public void renderAreaModules(RenderLevelStageEvent.AfterLevel event, net.minecraft.client.renderer.SubmitNodeStorage submitNodes) {
		var mc = Minecraft.getInstance();
		if (!(mc.level instanceof ClientLevel level)) {
			return;
		}

		var poseStack = event.getPoseStack();
		float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);

		for (Area area : Common.getAreaManager().getAreasForDimension(level.dimension())) {
			for (Identifier mid : area.moduleIds()) {
				var module = Common.getAreaManager().getModuleType(mid);
				if (module instanceof AreaRenderModule renderModule) {
					renderModule.render(level, area, poseStack, submitNodes, partialTick);
				}
			}
		}
	}
	*///?} else {
	public void renderAreaModules(RenderLevelStageEvent.AfterLevel event) {
		var mc = Minecraft.getInstance();
		if (!(mc.level instanceof ClientLevel level)) {
			return;
		}

		var poseStack = event.getPoseStack();
		var buffer = mc.renderBuffers().bufferSource();
		float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);

		for (Area area : Common.getAreaManager().getAreasForDimension(level.dimension())) {
			for (Identifier mid : area.moduleIds()) {
				var module = Common.getAreaManager().getModuleType(mid);
				if (module instanceof AreaRenderModule renderModule) {
					renderModule.render(level, area, poseStack, buffer, partialTick);
				}
			}
		}
	}
	//?}

	//? if >=26.2 {
	/*
	public void onRenderAfterLevel(RenderLevelStageEvent.AfterLevel event) {
		var submitNodes = Client.getSubmitNodeStorage();
		if (submitNodes != null) {
			renderAreaModules(event, submitNodes);
		}
	}*/
	//?} else {
	public void onRenderAfterLevel(RenderLevelStageEvent.AfterLevel event) {
		renderAreaModules(event);
	}
	//?}
}