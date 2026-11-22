package de.luckymcdev.foundryengine.manager.api;

import de.luckymcdev.foundryengine.util.common.EngineModule;

/**
 * Stable keys for built-in managers, each tied to the module that owns it.
 */
public enum ManagerKey {
	NETWORK("network", EngineModule.CORE),
	SAVED_DATA("savedData", EngineModule.CORE),
	ENGINE_SERVICE("engineService", EngineModule.CORE),
	SCRIPT("script", EngineModule.CORE),
	BUNDLE("bundle", EngineModule.BUNDLE),
	GAME("game", EngineModule.GAME),
	GAME_CLIENT("gameClient", EngineModule.GAME),
	GAME_STAGE("gameStage", EngineModule.GAME),
	STAGE_TABLE("stageTable", EngineModule.GAME),
	AREA("area", EngineModule.AREA),
	CUTSCENE("cutscene", EngineModule.CUTSCENE),
	CUTSCENE_SESSION("cutsceneSession", EngineModule.CUTSCENE),
	WAYPOINT("waypoint", EngineModule.WAYPOINT),
	DIALOGUE("dialogue", EngineModule.DIALOGUE),
	IMGUI("imgui", EngineModule.CORE),
	EDITOR("editor", EngineModule.EDITOR),
	PARTICLE("particle", EngineModule.PARTICLE),
	CLIENT_WAYPOINT("clientWaypoint", EngineModule.WAYPOINT),
	CLIENT_AREA("clientArea", EngineModule.AREA),
	MESH("mesh", EngineModule.CORE),
	OBJ_MODEL("objModel", EngineModule.CORE),
	CLIENT_CUTSCENE("clientCutscene", EngineModule.CUTSCENE),
	POST_EFFECT("postEffect", EngineModule.POST_PROCESSING),
	SKYBOX("skybox", EngineModule.WORLD),
	CLIENT_DIALOGUE("clientDialogue", EngineModule.DIALOGUE),
	ITEM_COMMAND("itemCommand", EngineModule.CORE),
	HOTKEY("hotkey", EngineModule.CORE),
	TOOLTIP("tooltip", EngineModule.CORE);

	private final String id;
	private final EngineModule module;

	ManagerKey(String id, EngineModule module) {
		this.id = id;
		this.module = module;
	}

	public String id() {
		return id;
	}

	/**
	 * The module that must be enabled for this manager to exist.
	 */
	public EngineModule module() {
		return module;
	}
}