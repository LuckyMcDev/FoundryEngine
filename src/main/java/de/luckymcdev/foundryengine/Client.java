package de.luckymcdev.foundryengine;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import de.luckymcdev.foundryengine.area.client.ClientAreaManager;
import de.luckymcdev.foundryengine.command.client.ItemCommandManager;
import de.luckymcdev.foundryengine.cutscene.client.ClientCutsceneManager;
import de.luckymcdev.foundryengine.dialogue.client.ClientDialogueManager;
import de.luckymcdev.foundryengine.editor.client.CutsceneTool;
import de.luckymcdev.foundryengine.editor.client.EditorController;
import de.luckymcdev.foundryengine.editor.client.EditorManager;
import de.luckymcdev.foundryengine.editor.client.MainMenu;
import de.luckymcdev.foundryengine.exception.common.UtilityClassException;
import de.luckymcdev.foundryengine.icon.client.IconExporterLayer;
import de.luckymcdev.foundryengine.ide.client.WorkspaceState;
import de.luckymcdev.foundryengine.imgui.client.ImGraphicsExtractor;
import de.luckymcdev.foundryengine.imgui.client.ImGuiManager;
import de.luckymcdev.foundryengine.imgui.client.hotkey.HotKeyManager;
import de.luckymcdev.foundryengine.manager.common.EngineManagers;
import de.luckymcdev.foundryengine.particle.client.ParticleManager;
import de.luckymcdev.foundryengine.post.client.PostEffectManager;
import de.luckymcdev.foundryengine.render.client.MeshRenderer;
import de.luckymcdev.foundryengine.render.client.obj.ObjModelManager;
import de.luckymcdev.foundryengine.skybox.client.SkyboxManager;
import de.luckymcdev.foundryengine.tooltip.client.TooltipManager;
import de.luckymcdev.foundryengine.waypoint.client.ClientWaypointManager;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

//? if >=26.2 {
/*import com.mojang.blaze3d.GpuFormat;
import net.minecraft.client.renderer.SubmitNodeStorage;
 *///?}

/**
 * Client-side access facade for client subsystems and utility methods.
 */
public final class Client {
	public static final Matrix4f MODEL_VIEW = new Matrix4f();
	public static final Matrix4f PROJECTION = new Matrix4f();
	public static final Matrix4f WORLD = new Matrix4f();
	public static final Matrix4f INVERSE_WORLD = new Matrix4f();
	public static final Matrix4f PERSPECTIVE = new Matrix4f();
	public static final Matrix4f FRUSTUM = new Matrix4f();
	public static final MutableFloat DEPTH_FAR = new MutableFloat(65536.0F);
	public static final MutableFloat DEPTH_NEAR = new MutableFloat(0.05F);
	public static final KeyMapping.Category EDITOR_CATEGORY = new KeyMapping.Category(Common.id("editor"));
	public static final KeyMapping EDITOR_KEY = new KeyMapping(
		Component.translatable("key.foundryengine.editor").getString(),
		InputConstants.Type.KEYSYM,
		InputConstants.KEY_F7,
		EDITOR_CATEGORY
	);
	public static final KeyMapping MENU_BAR_KEY = new KeyMapping(
		Component.translatable("key.foundryengine.menu_bar").getString(),
		InputConstants.Type.KEYSYM,
		InputConstants.KEY_F6,
		EDITOR_CATEGORY
	);
	public static final Logger LOGGER = LogUtils.getLogger();
	private static final EngineManagers MANAGERS = new EngineManagers();
	//? if >=26.2 {
	/*private static @Nullable SubmitNodeStorage submitNodeStorage;
	 *///?}
	private static final ImGraphicsExtractor IM_GRAPHICS_EXTRACTOR = new ImGraphicsExtractor();
	private static final MainMenu MAIN_MENU = new MainMenu();
	private static final EditorController EDITOR_CONTROLLER = new EditorController();
	private static final IconExporterLayer ICON_EXPORTER_LAYER = new IconExporterLayer();
	private static final WorkspaceState WORKSPACE_STATE = new WorkspaceState();

	private Client() {
		throw new UtilityClassException();
	}

	public static EngineManagers getManagers() {
		return MANAGERS;
	}

	//? if >=26.2 {
	/*public static @Nullable SubmitNodeStorage getSubmitNodeStorage() {
		return submitNodeStorage;
	}

	public static void setSubmitNodeStorage(@Nullable SubmitNodeStorage storage) {
		submitNodeStorage = storage;
	}
	*///?}

	/**
	 * Returns the recipe manager from the integrated server, or null.
	 */
	public static @Nullable RecipeManager getRecipeManager() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.getSingleplayerServer() != null) {
			return mc.getSingleplayerServer().getRecipeManager();
		}
		return null;
	}

	/**
	 * Returns the ImGui manager, or null if unavailable.
	 */
	public static @Nullable ImGuiManager getImGuiManager() {
		return MANAGERS.requireOrNull(ImGuiManager.class);
	}

	/**
	 * Returns the shared ImGraphicsExtractor for drawing ImGui widgets with style stacking.
	 */
	public static ImGraphicsExtractor getImGraphics() {
		return IM_GRAPHICS_EXTRACTOR;
	}

	/**
	 * Returns the main menu.
	 */
	public static MainMenu getMainMenu() {
		return MAIN_MENU;
	}

	/**
	 * Returns the editor manager, or null if unavailable.
	 */
	public static @Nullable EditorManager getEditorManager() {
		return MANAGERS.requireOrNull(EditorManager.class);
	}

	/**
	 * Returns the particle manager, or null if unavailable.
	 */
	public static @Nullable ParticleManager getParticleManager() {
		return MANAGERS.requireOrNull(ParticleManager.class);
	}

	/**
	 * Returns the mesh renderer, or null if unavailable.
	 */
	public static @Nullable MeshRenderer getMeshRenderer() {
		return MANAGERS.requireOrNull(MeshRenderer.class);
	}

	/**
	 * Returns the OBJ model manager, or null if unavailable.
	 */
	public static @Nullable ObjModelManager getObjModelManager() {
		return MANAGERS.requireOrNull(ObjModelManager.class);
	}

	/**
	 * Returns the workspace state.
	 */
	public static WorkspaceState getWorkspaceState() {
		return WORKSPACE_STATE;
	}

	public static @Nullable ItemCommandManager getItemCommandManager() {
		return MANAGERS.requireOrNull(ItemCommandManager.class);
	}

	/**
	 * Returns the waypoint renderer, or null if unavailable.
	 */
	public static @Nullable ClientWaypointManager getWaypointRenderer() {
		return MANAGERS.requireOrNull(ClientWaypointManager.class);
	}

	/**
	 * Returns the client area manager, or null if unavailable.
	 */
	public static @Nullable ClientAreaManager getAreaManager() {
		return MANAGERS.requireOrNull(ClientAreaManager.class);
	}

	/**
	 * Returns the client cutscene manager, or null if unavailable.
	 */
	public static @Nullable ClientCutsceneManager getCutsceneManager() {
		return MANAGERS.requireOrNull(ClientCutsceneManager.class);
	}

	/**
	 * Returns the post-effect manager, or null if unavailable.
	 */
	public static @Nullable PostEffectManager getPostEffectManager() {
		return MANAGERS.requireOrNull(PostEffectManager.class);
	}

	/**
	 * Returns the editor controller.
	 */
	public static EditorController getEditorController() {
		return EDITOR_CONTROLLER;
	}

	/**
	 * Returns the cutscene editor tool.
	 */
	public static CutsceneTool getCutsceneEditor() {
		return EDITOR_CONTROLLER.getCutsceneTool();
	}

	/**
	 * Returns the client dialogue manager, or null if unavailable.
	 */
	public static @Nullable ClientDialogueManager getDialogueManager() {
		return MANAGERS.requireOrNull(ClientDialogueManager.class);
	}

	/**
	 * Returns the icon exporter layer for non-blocking icon generation.
	 */
	public static IconExporterLayer getIconExporterLayer() {
		return ICON_EXPORTER_LAYER;
	}

	/**
	 * Returns the hotkey manager, or null if unavailable.
	 */
	public static @Nullable HotKeyManager getHotKeyManager() {
		return MANAGERS.requireOrNull(HotKeyManager.class);
	}

	/**
	 * Returns the tooltip manager, or null if unavailable.
	 */
	public static @Nullable TooltipManager getTooltipManager() {
		return MANAGERS.requireOrNull(TooltipManager.class);
	}

	public static @Nullable SkyboxManager getSkyboxManager() {
		return MANAGERS.requireOrNull(SkyboxManager.class);
	}

	/**
	 * Returns the block position the player is looking at, or null.
	 */
	public static @Nullable Vec3i getBlockHitOrNull() {
		HitResult hit = Minecraft.getInstance().hitResult;
		if (hit != null && hit.getType() == (HitResult.Type.BLOCK)) {
			BlockHitResult blockHit = (BlockHitResult) hit;
			return blockHit.getBlockPos();
		}
		return null;
	}

	/**
	 * Returns the main render target, abstracting over per-version access paths.
	 */
	public static RenderTarget getMainRenderTarget() {
		Minecraft mc = Minecraft.getInstance();
		//? if >=26.2 {
		/*return mc.gameRenderer.mainRenderTarget();
		 *///?} else {
		return mc.getMainRenderTarget();
		//?}
	}

	/**
	 * Returns the currently displayed screen, or null.
	 */
	public static @Nullable Screen getCurrentScreen() {
		Minecraft mc = Minecraft.getInstance();
		//? if >=26.2 {
		/*return mc.gui.screen();
		 *///?} else {
		return mc.screen;
		//?}
	}

	/**
	 * Sets the currently displayed screen, abstracting over per-version access paths.
	 */
	public static void setScreen(@Nullable Screen screen) {
		Minecraft mc = Minecraft.getInstance();
		//? if >=26.2 {
		/*mc.gui.setScreen(screen);
		 *///?} else {
		mc.setScreen(screen);
		//?}
	}

	/**
	 * Returns the level renderer render target for the given target id, or null if unavailable.
	 */
	public static @Nullable RenderTarget getLevelRendererTarget(Identifier targetId) {
		Minecraft mc = Minecraft.getInstance();
		if (targetId.equals(LevelTargetBundle.TRANSLUCENT_TARGET_ID)) {
			//? if >=26.2 {
			/*return mc.levelRenderer.translucentTarget();
			 *///?} else {
			return mc.levelRenderer.getTranslucentTarget();
			//?}
		}
		if (targetId.equals(LevelTargetBundle.ITEM_ENTITY_TARGET_ID)) {
			//? if >=26.2 {
			/*return mc.levelRenderer.itemEntityTarget();
			 *///?} else {
			return mc.levelRenderer.getItemEntityTarget();
			//?}
		}
		if (targetId.equals(LevelTargetBundle.PARTICLES_TARGET_ID)) {
			//? if >=26.2 {
			/*return mc.levelRenderer.particlesTarget();
			 *///?} else {
			return mc.levelRenderer.getParticlesTarget();
			//?}
		}
		if (targetId.equals(LevelTargetBundle.WEATHER_TARGET_ID)) {
			//? if >=26.2 {
			/*return mc.levelRenderer.weatherTarget();
			 *///?} else {
			return mc.levelRenderer.getWeatherTarget();
			//?}
		}
		if (targetId.equals(LevelTargetBundle.CLOUDS_TARGET_ID)) {
			//? if >=26.2 {
			/*return mc.levelRenderer.cloudsTarget();
			 *///?} else {
			return mc.levelRenderer.getCloudsTarget();
			//?}
		}
		if (targetId.equals(LevelTargetBundle.ENTITY_OUTLINE_TARGET_ID)) {
			return mc.levelRenderer.entityOutlineTarget();
		}
		return null;
	}

	/**
	 * Creates a depth-capable {@link TextureTarget}, abstracting over per-version constructors.
	 */
	public static TextureTarget createSnapshotTarget(String name, int width, int height) {
		//? if >=26.2 {
		/*return new TextureTarget(name, width, height, true, GpuFormat.RGBA8_UNORM);
		 *///?} else {
		return new TextureTarget(name, width, height, true);
		//?}
	}

	/**
	 * Returns the content of the resource at {@code location} as a UTF-8 string.
	 */
	public static String getIdSource(Identifier location) {
		return getIdSource(location, StandardCharsets.UTF_8);
	}

	/**
	 * Returns the content of the resource at {@code location} decoded with {@code charset}.
	 */
	public static String getIdSource(Identifier location, Charset charset) {
		try (InputStream stream = Minecraft.getInstance().getResourceManager().getResourceOrThrow(location).open()) {
			return new String(stream.readAllBytes(), charset);
		} catch (IOException e) {
			LOGGER.error("Failed to load resource: {}", location, e);
			return "";
		}
	}

	/**
	 * Updates the main view and projection matrices and their derived matrices.
	 */
	public static void updateMain(Matrix4fc modelView, Matrix4fc projection) {
		MODEL_VIEW.set(modelView);
		PROJECTION.set(projection);
		WORLD.set(projection).mul(modelView);
		INVERSE_WORLD.set(WORLD).invert();
	}

	public enum Fonts {
		LIGHT(new FontDescription.Resource(Common.id("jbmononflight"))),
		REGULAR(new FontDescription.Resource(Common.id("jbmononfregular"))),
		MEDIUM(new FontDescription.Resource(Common.id("jbmononfmedium"))),
		SEMIBOLD(new FontDescription.Resource(Common.id("jbmononfsemibold"))),
		BOLD(new FontDescription.Resource(Common.id("jbmononfbold"))),
		ITALIC(new FontDescription.Resource(Common.id("jbmononfitalic"))),
		BOLD_ITALIC(new FontDescription.Resource(Common.id("jbmononfbolditalic"))),
		FALLBACK(new FontDescription.Resource(Common.id("jbregular")));

		private final FontDescription.Resource fontDescription;

		Fonts(FontDescription.Resource fontDescription) {
			this.fontDescription = fontDescription;
		}

		public FontDescription.Resource get() {
			return fontDescription;
		}
	}
}