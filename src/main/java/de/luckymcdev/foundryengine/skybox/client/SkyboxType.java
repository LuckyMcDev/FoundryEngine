package de.luckymcdev.foundryengine.skybox.client;

import de.luckymcdev.foundryengine.Common;
import net.minecraft.resources.Identifier;

public enum SkyboxType {
	TEXTURE(Common.id("engine_texture_skybox")),
	SHADER(Common.id("engine_shader_skybox"));

	private final Identifier identifier;

	SkyboxType(Identifier identifier) {
		this.identifier = identifier;
	}

	public Identifier identifier() {
		return identifier;
	}
}