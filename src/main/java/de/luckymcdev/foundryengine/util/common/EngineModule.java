package de.luckymcdev.foundryengine.util.common;

/**
 * Single source of truth for which FoundryEngine modules are enabled.
 * Each {@link EngineModPart} flips its flag via {@link #setEnabled(boolean)} when it loads.
 */
public enum EngineModule {
	CORE("Core", true),
	BUNDLE("Bundle", true),
	AREA("Area"),
	CUTSCENE("Cutscene"),
	DIALOGUE("Dialogue"),
	EDITOR("Editor"),
	GAME("Game"),
	PARTICLE("Particle"),
	POST_PROCESSING("Post Processing"),
	SOUND("Sound"),
	WAYPOINT("Waypoint"),
	SKYBOX("Skybox"),
	WORLD("World");

	private final String displayName;
	private volatile boolean enabled;

	EngineModule(String displayName) {
		this(displayName, false);
	}

	EngineModule(String displayName, boolean enabled) {
		this.displayName = displayName;
		this.enabled = enabled;
	}

	/**
	 * Builds the multi-line status block used for the startup log.
	 */
	public static String statusReport() {
		StringBuilder sb = new StringBuilder("\nFoundry Engine Modules:");
		for (EngineModule module : values()) {
			sb.append(String.format("%n  %-16s: %s", module.displayName, module.enabled ? "ENABLED" : "DISABLED"));
		}
		return sb.toString();
	}

	public String displayName() {
		return displayName;
	}

	public boolean isEnabled() {
		return enabled;
	}

	/**
	 * Called by the module's {@link EngineModPart} when it loads.
	 */
	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}
}