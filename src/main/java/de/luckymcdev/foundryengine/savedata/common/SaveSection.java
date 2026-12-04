package de.luckymcdev.foundryengine.savedata.common;

import java.util.Objects;

public record SaveSection(String key) {
	public SaveSection {
		Objects.requireNonNull(key, "key");
		if (key.isBlank()) {
			throw new IllegalArgumentException("Save section key cannot be blank");
		}
	}
}
