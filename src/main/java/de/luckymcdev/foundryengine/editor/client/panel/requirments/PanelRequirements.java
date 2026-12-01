package de.luckymcdev.foundryengine.editor.client.panel.requirments;

import net.minecraft.server.permissions.PermissionLevel;

public interface PanelRequirements {
	boolean requireWorld();

	boolean requireWorld(String customMessage);

	boolean requireLevel(PermissionLevel level);

	boolean requireLevel(PermissionLevel level, String customMessage);

	boolean requireLevelOnServer(PermissionLevel level);

	boolean requireLevelOnServer(PermissionLevel level, String customMessage);

	boolean requireLocal();
}
