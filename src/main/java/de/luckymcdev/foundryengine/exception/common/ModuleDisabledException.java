package de.luckymcdev.foundryengine.exception.common;

import de.luckymcdev.foundryengine.util.common.EngineModule;

/**
 * Thrown when a manager is requested whose owning module is disabled.
 * Extends {@link IllegalStateException} so existing handlers keep working.
 */
public class ModuleDisabledException extends IllegalStateException {
	private final EngineModule module;

	public ModuleDisabledException(EngineModule module, String detail) {
		super("Module " + module.displayName() + " is disabled: " + detail);
		this.module = module;
	}

	public EngineModule getModule() {
		return module;
	}
}