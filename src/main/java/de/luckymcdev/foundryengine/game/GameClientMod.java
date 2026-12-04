package de.luckymcdev.foundryengine.game;

import de.luckymcdev.foundryengine.Client;
import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.debug.client.screen.GameStagesDebugEntry;
import de.luckymcdev.foundryengine.game.client.ClientGameManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterDebugEntriesEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = GameMod.MODID, dist = Dist.CLIENT)
public final class GameClientMod {
	public GameClientMod(IEventBus modBus, ModContainer modContainer) {
		if (!GameMod.isEnabled()) {
			return;
		}
		var clientGameManager = Client.getManagers().register(new ClientGameManager());
		NeoForge.EVENT_BUS.addListener(clientGameManager::onClientTick);
		modBus.addListener(this::onRegisterDebugEntry);
	}

	private void onRegisterDebugEntry(RegisterDebugEntriesEvent event) {
		event.register(Common.id("gamestages_info"), new GameStagesDebugEntry());
	}
}
