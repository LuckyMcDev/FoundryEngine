package de.luckymcdev.foundryengine.game.client;

import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.game.common.GameManager;
import de.luckymcdev.foundryengine.manager.common.EngineManager;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientTickEvent;

public final class ClientGameManager implements EngineManager {
	private final GameManager gameManager;

	public ClientGameManager() {
		this.gameManager = Common.getGameManager();
	}

	public void onClientTick(ClientTickEvent.Post event) {
		Minecraft client = Minecraft.getInstance();
		gameManager.onClientTick(client, client.level);
	}
}
