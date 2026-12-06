package de.luckymcdev.foundryengine;

import com.mojang.logging.LogUtils;
import de.luckymcdev.foundryengine.area.common.AreaManager;
import de.luckymcdev.foundryengine.bundle.common.BundleManager;
import de.luckymcdev.foundryengine.config.StartupConfig;
import de.luckymcdev.foundryengine.cutscene.common.CutsceneManager;
import de.luckymcdev.foundryengine.cutscene.common.CutsceneSessionManager;
import de.luckymcdev.foundryengine.cutscene.common.util.ServerScreenEffectManager;
import de.luckymcdev.foundryengine.dialogue.common.DialogueManager;
import de.luckymcdev.foundryengine.exception.common.UtilityClassException;
import de.luckymcdev.foundryengine.game.common.GameManager;
import de.luckymcdev.foundryengine.game.common.stage.GameStageHandler;
import de.luckymcdev.foundryengine.game.common.stage.table.StageTableManager;
import de.luckymcdev.foundryengine.manager.common.EngineManagers;
import de.luckymcdev.foundryengine.network.common.NetworkManager;
import de.luckymcdev.foundryengine.registry.common.RegistryCollector;
import de.luckymcdev.foundryengine.savedata.common.SavedDataManager;
import de.luckymcdev.foundryengine.script.common.ScriptManager;
import de.luckymcdev.foundryengine.service.common.EngineServiceManager;
import de.luckymcdev.foundryengine.util.common.CompatibilityMode;
import de.luckymcdev.foundryengine.util.common.EngineModule;
import de.luckymcdev.foundryengine.util.common.FirstRun;
import de.luckymcdev.foundryengine.waypoint.common.WaypointManager;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeVersion;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared constants and manager ownership for FoundryEngine.
 */
public final class Common {
	public static final Logger LOGGER = LogUtils.getLogger();
	public static final String MODID = "foundryengine";
	public static final String MODNAME = "FoundryEngine";
	public static final String BLOCK_DISPLAY_TAG = MODID + "_blockdisplay";
	public static final boolean FIRST_RUN = FirstRun.isFirstRun(MODID);
	private static final EngineManagers MANAGERS = new EngineManagers();
	private static final List<Runnable> EVENT_CLEARERS = new ArrayList<>();
	private static @Nullable RegistryCollector registryCollector;

	private Common() {
		throw new UtilityClassException();
	}

	public static EngineManagers getManagers() {
		return MANAGERS;
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MODID, path);
	}

	public static Identifier mId(String path) {
		return Identifier.withDefaultNamespace(path);
	}

	public static Identifier id(String namespace, String path) {
		return Identifier.fromNamespaceAndPath(namespace, path);
	}

	public static @Nullable ScriptManager getScriptManager() {
		return MANAGERS.requireOrNull(ScriptManager.class);
	}

	public static @Nullable BundleManager getBundleManager() {
		return MANAGERS.requireOrNull(BundleManager.class);
	}

	public static @Nullable NetworkManager getNetworkManager() {
		return MANAGERS.requireOrNull(NetworkManager.class);
	}

	public static @Nullable SavedDataManager getSavedDataManager() {
		return MANAGERS.requireOrNull(SavedDataManager.class);
	}

	public static @Nullable EngineServiceManager getEngineServiceManager() {
		return MANAGERS.requireOrNull(EngineServiceManager.class);
	}

	public static @Nullable GameStageHandler getGameStageHandler() {
		return MANAGERS.requireOrNull(GameStageHandler.class);
	}

	public static @Nullable StageTableManager getStageTableManager() {
		return MANAGERS.requireOrNull(StageTableManager.class);
	}

	public static @Nullable AreaManager getAreaManager() {
		return MANAGERS.requireOrNull(AreaManager.class);
	}

	public static @Nullable CutsceneManager getCutsceneManager() {
		return MANAGERS.requireOrNull(CutsceneManager.class);
	}

	public static @Nullable CutsceneSessionManager getCutsceneSessionManager() {
		return MANAGERS.requireOrNull(CutsceneSessionManager.class);
	}

	public static @Nullable ServerScreenEffectManager getServerScreenEffectManager() {
		return MANAGERS.requireOrNull(ServerScreenEffectManager.class);
	}

	public static @Nullable WaypointManager getWaypointManager() {
		return MANAGERS.requireOrNull(WaypointManager.class);
	}

	public static @Nullable DialogueManager getDialogueManager() {
		return MANAGERS.requireOrNull(DialogueManager.class);
	}

	public static @Nullable GameManager getGameManager() {
		return MANAGERS.requireOrNull(GameManager.class);
	}

	public static boolean isModuleEnabled(EngineModule module) {
		return module.isEnabled();
	}

	public static CompatibilityMode getCompatibilityMode() {
		return StartupConfig.COMPATIBILITY_MODE.get();
	}

	@Nullable
	public static RegistryCollector getRegistryCollector() {
		return registryCollector;
	}

	public static void setRegistryCollector(@Nullable RegistryCollector c) {
		registryCollector = c;
	}

	public static <T extends Event> T post(T event) {
		return NeoForge.EVENT_BUS.post(event);
	}

	public static <T extends Event> T post(EventPriority priority, T event) {
		return NeoForge.EVENT_BUS.post(priority, event);
	}

	public static void registerEventClear(Runnable clearer) {
		EVENT_CLEARERS.add(clearer);
	}

	public static void clearEvents() {
		registryCollector = null;
		for (var c : EVENT_CLEARERS) {
			c.run();
		}
	}

	public static void writeNeoForgeVersion() {
		String version = NeoForgeVersion.getVersion();
		String current = EnginePaths.getFileContent(EnginePaths.NEOFORGE_VERSION).trim();
		if (version.equals(current)) {
			return;
		}
		EnginePaths.writeFile(EnginePaths.NEOFORGE_VERSION, version);
	}
}