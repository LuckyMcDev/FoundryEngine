package de.luckymcdev.foundryengine.cutscene;

import de.luckymcdev.foundryengine.Client;
import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.config.ModuleConfig;
import de.luckymcdev.foundryengine.cutscene.client.ClientCutsceneManager;
import de.luckymcdev.foundryengine.cutscene.common.CutsceneManager;
import de.luckymcdev.foundryengine.cutscene.common.CutsceneSessionManager;
import de.luckymcdev.foundryengine.cutscene.common.util.ServerScreenEffectManager;
import de.luckymcdev.foundryengine.cutscene.server.command.CutsceneCommand;
import de.luckymcdev.foundryengine.cutscene.server.command.ScreenEffectCommand;
import de.luckymcdev.foundryengine.editor.EditorMod;
import de.luckymcdev.foundryengine.editor.client.panel.cutscene.CutscenePanel;
import de.luckymcdev.foundryengine.editor.client.panel.cutscene.CutsceneTimelinePanel;
import de.luckymcdev.foundryengine.network.common.packet.editor.CutsceneCommandPacket;
import de.luckymcdev.foundryengine.network.common.packet.editor.CutscenePacket;
import de.luckymcdev.foundryengine.network.common.packet.editor.LinearizeCutscenePacket;
import de.luckymcdev.foundryengine.network.common.packet.sync.ScreenEffectPacket;
import de.luckymcdev.foundryengine.post.PostProcessingMod;
import de.luckymcdev.foundryengine.util.common.EngineModPart;
import de.luckymcdev.foundryengine.util.common.EngineModule;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(CutsceneMod.MODID)
public final class CutsceneMod implements EngineModPart {
	public static final String MODID = "foundryengine_cutscene";
	private static final ModuleConfig MODULE = new ModuleConfig(EngineModule.CUTSCENE);

	public CutsceneMod(IEventBus modBus, ModContainer modContainer) {
		if (!MODULE.registerAndCheck(modContainer)) {
			return;
		}
		this.wire(modBus);
		var cutsceneManager = Common.getManagers().register(new CutsceneManager(Common.getSavedDataManager()));
		var sessionManager = Common.getManagers().register(new CutsceneSessionManager());
		var screenEffectManager = Common.getManagers().register(new ServerScreenEffectManager());
		var cutsceneCommand = new CutsceneCommand(cutsceneManager, sessionManager, Common.getSavedDataManager());
		var screenEffectCommand = new ScreenEffectCommand(screenEffectManager);
		bus().addListener(cutsceneCommand::onRegisterCommands);
		bus().addListener(screenEffectCommand::onRegisterCommands);
		if (FMLEnvironment.getDist().isClient()) {
			var clientManager = Client.getManagers().register(new ClientCutsceneManager());
			bus().addListener(clientManager::onClientTick);
			bus().addListener(clientManager::onRenderAfterLevel);
		}
		var b = bus();
		b.addListener(sessionManager::onServerTick);
		b.addListener(sessionManager::onPlayerLoggedOut);
		b.addListener(screenEffectManager::onServerTick);
		b.addListener(screenEffectManager::onPlayerLoggedOut);
	}

	public static boolean isEnabled() {
		return MODULE.ENABLED.get();
	}

	@Override
	public void onCommonSetup(FMLCommonSetupEvent event) {
		var network = Common.getNetworkManager();
		network.register(CutscenePacket.DEFINITION);
		network.register(CutsceneCommandPacket.DEFINITION);
		network.register(LinearizeCutscenePacket.DEFINITION);
		network.register(ScreenEffectPacket.DEFINITION);
	}

	@Override
	public void onClientSetup(FMLClientSetupEvent event) {
		if (EditorMod.isEnabled()) {
			Client.getEditorManager().register(CutscenePanel.INSTANCE, CutsceneTimelinePanel.INSTANCE);
		}
		CutscenePacket.CLIENT_HANDLER = p -> Client.getCutsceneManager().handlePacket(p);
		if (PostProcessingMod.isEnabled()) {
			ScreenEffectPacket.CLIENT_HANDLER = p -> Client.getPostEffectManager()
				.startScreenEffect(p.name(), p.introTicks(), p.holdTicks(), p.outroTicks(), p.lerpType());
		}
	}

}