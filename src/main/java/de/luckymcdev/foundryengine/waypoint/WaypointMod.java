package de.luckymcdev.foundryengine.waypoint;

import de.luckymcdev.foundryengine.Client;
import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.config.ModuleConfig;
import de.luckymcdev.foundryengine.editor.EditorMod;
import de.luckymcdev.foundryengine.editor.client.panel.tool.WaypointPanel;
import de.luckymcdev.foundryengine.network.common.packet.editor.WaypointPacket;
import de.luckymcdev.foundryengine.util.common.EngineModPart;
import de.luckymcdev.foundryengine.util.common.EngineModule;
import de.luckymcdev.foundryengine.waypoint.client.ClientWaypointManager;
import de.luckymcdev.foundryengine.waypoint.common.WaypointManager;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(WaypointMod.MODID)
public final class WaypointMod implements EngineModPart {
	public static final String MODID = "foundryengine_waypoint";
	private static final ModuleConfig MODULE = new ModuleConfig(EngineModule.WAYPOINT);

	public WaypointMod(IEventBus modBus, ModContainer modContainer) {
		if (!MODULE.registerAndCheck(modContainer)) {
			return;
		}
		this.wire(modBus);
		Common.getManagers().register(new WaypointManager(Common.getSavedDataManager()));
		if (FMLEnvironment.getDist().isClient()) {
			var clientWaypointManager = Client.getManagers().register(new ClientWaypointManager());
			bus().addListener(clientWaypointManager::onRenderAfterLevel);
			bus().addListener(clientWaypointManager::onClientTickPost);
			modBus.addListener(clientWaypointManager::onRegisterKeyMappings);
		}
	}

	public static boolean isEnabled() {
		return MODULE.ENABLED.get();
	}

	@Override
	public void onCommonSetup(FMLCommonSetupEvent event) {
		Common.getNetworkManager().register(WaypointPacket.DEFINITION);
	}

	@Override
	public void onClientSetup(FMLClientSetupEvent event) {
		if (EditorMod.isEnabled()) {
			Client.getEditorManager().register(WaypointPanel.INSTANCE);
		}
	}

}