package de.luckymcdev.foundryengine.area;

import de.luckymcdev.foundryengine.Client;
import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.area.client.ClientAreaManager;
import de.luckymcdev.foundryengine.area.common.AreaManager;
import de.luckymcdev.foundryengine.config.ModuleConfig;
import de.luckymcdev.foundryengine.editor.EditorMod;
import de.luckymcdev.foundryengine.editor.client.panel.editor.AreaPanel;
import de.luckymcdev.foundryengine.network.common.packet.editor.AreaPacket;
import de.luckymcdev.foundryengine.util.common.EngineModPart;
import de.luckymcdev.foundryengine.util.common.EngineModule;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@Mod(AreaMod.MODID)
public final class AreaMod implements EngineModPart {
	public static final String MODID = "foundryengine_area";
	private static final ModuleConfig MODULE = new ModuleConfig(EngineModule.AREA);

	public AreaMod(IEventBus modBus, ModContainer modContainer) {
		if (!MODULE.registerAndCheck(modContainer)) {
			return;
		}
		this.wire(modBus);
		var areaManager = Common.getManagers().register(new AreaManager(Common.getSavedDataManager()));
		if (FMLEnvironment.getDist().isClient()) {
			var clientAreaManager = Client.getManagers().register(new ClientAreaManager());
			bus().addListener(clientAreaManager::onRenderAfterLevel);
		}
		var b = bus();
		b.addListener(areaManager::onBlockBreak);
		b.addListener(areaManager::onBlockPlace);
		b.addListener(areaManager::onLevelTick);
	}

	public static boolean isEnabled() {
		return MODULE.ENABLED.get();
	}

	@Override
	public void onCommonSetup(FMLCommonSetupEvent event) {
		Common.getNetworkManager().register(AreaPacket.DEFINITION);
	}

	@Override
	public void onClientSetup(FMLClientSetupEvent event) {
		if (EditorMod.isEnabled()) {
			var editor = Client.getEditorManager();
			editor.register(AreaPanel.INSTANCE);
			AreaPanel.INSTANCE.getPopups().forEach(editor::register);
		}
	}

}