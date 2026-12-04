package de.luckymcdev.foundryengine.manager.common;

import com.mojang.logging.LogUtils;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class EngineManagers {
	private static final Logger LOGGER = LogUtils.getLogger();
	private final List<EngineManager> managers = new ArrayList<>();

	public <T extends EngineManager> T register(T manager) {
		if (managers.contains(manager)) {
			throw new IllegalStateException("Manager instance is already registered: " + manager.getClass().getName());
		}
		managers.add(manager);
		return manager;
	}

	public void registerAll(EngineManager... managers) {
		for (EngineManager manager : managers) {
			register(manager);
		}
	}

	public boolean unregister(EngineManager manager) {
		return managers.remove(manager);
	}

	@Nullable
	public <T extends EngineManager> T get(Class<T> type) {
		for (EngineManager manager : managers) {
			if (type.isInstance(manager)) {
				return type.cast(manager);
			}
		}
		return null;
	}

	public <T extends EngineManager> @Nullable T requireOrNull(Class<T> type) {
		T manager = get(type);
		if (manager == null) {
			LOGGER.error("No manager registered for type {}", type.getName());
		}
		return manager;
	}

	public <T> List<T> getAll(Class<T> type) {
		List<T> matching = new ArrayList<>();
		for (EngineManager manager : managers) {
			if (type.isInstance(manager)) {
				matching.add(type.cast(manager));
			}
		}
		return Collections.unmodifiableList(matching);
	}

	public boolean has(Class<? extends EngineManager> type) {
		return get(type) != null;
	}

	public List<EngineManager> getManagers() {
		return Collections.unmodifiableList(managers);
	}
}
