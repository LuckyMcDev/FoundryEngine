package de.luckymcdev.foundryengine.waypoint;

import de.luckymcdev.foundryengine.Client;
import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.config.ModuleConfig;
import de.luckymcdev.foundryengine.editor.EditorMod;
import de.luckymcdev.foundryengine.util.common.EngineModPart;
import de.luckymcdev.foundryengine.util.common.EngineModule;
import de.luckymcdev.foundryengine.waypoint.client.ClientWaypointManager;
import de.luckymcdev.foundryengine.waypoint.client.panel.WaypointPanel;
import de.luckymcdev.foundryengine.waypoint.common.WaypointManager;
import de.luckymcdev.foundryengine.waypoint.common.packet.WaypointPacket;
import de.luckymcdev.foundryengine.waypoint.server.command.WaypointCommand;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jspecify.annotations.Nullable;

/**
 * Composes the Waypoint feature and registers its managers, events, packet, and editor panel.
 */
@Mod(WaypointMod.MODID)
public final class WaypointMod implements EngineModPart {
	public static final String MODID = "foundryengine_waypoint";
	private static final ModuleConfig MODULE = new ModuleConfig(EngineModule.WAYPOINT);
	private @Nullable WaypointManager waypointManager;

	public WaypointMod(IEventBus modBus, ModContainer modContainer) {
		if (!MODULE.registerAndCheck(modContainer)) {
			return;
		}
		this.wire(modBus);
		WaypointManager waypointManager = Common.getManagers().register(
			new WaypointManager(Common.getSavedDataManager()));
		this.waypointManager = waypointManager;
		bus().addListener(new WaypointCommand(waypointManager)::onRegisterCommands);
		if (FMLEnvironment.getDist().isClient()) {
			var clientWaypointManager = Client.getManagers().register(new ClientWaypointManager(waypointManager));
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
		WaypointManager waypointManager = this.waypointManager;
		if (waypointManager != null) {
			Common.getNetworkManager().register(WaypointPacket.definition(waypointManager));
		}
	}

	@Override
	public void onClientSetup(FMLClientSetupEvent event) {
		WaypointManager waypointManager = this.waypointManager;
		if (EditorMod.isEnabled() && waypointManager != null) {
			var editor = Client.getEditorManager();
			var panel = new WaypointPanel(waypointManager);
			editor.register(panel);
			panel.getPopups().forEach(editor::register);
		}
	}

}