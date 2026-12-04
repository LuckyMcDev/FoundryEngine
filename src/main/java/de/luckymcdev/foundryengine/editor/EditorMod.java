package de.luckymcdev.foundryengine.editor;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import de.luckymcdev.foundryengine.Client;
import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.config.ModuleConfig;
import de.luckymcdev.foundryengine.editor.client.EditorManager;
import de.luckymcdev.foundryengine.editor.client.command.BrowseCommand;
import de.luckymcdev.foundryengine.editor.client.command.FontTestCommand;
import de.luckymcdev.foundryengine.editor.client.command.GenerateIconsCommand;
import de.luckymcdev.foundryengine.editor.client.panel.editor.RecipeEditorPanel;
import de.luckymcdev.foundryengine.editor.client.panel.explorer.ExplorerPanel;
import de.luckymcdev.foundryengine.editor.client.panel.test.GizmoTestPanel;
import de.luckymcdev.foundryengine.editor.client.panel.test.NodeTestPanel;
import de.luckymcdev.foundryengine.editor.client.panel.test.SmokeTestPanel;
import de.luckymcdev.foundryengine.editor.client.panel.test.TestPanel;
import de.luckymcdev.foundryengine.editor.client.panel.test.TextEditorTestPanel;
import de.luckymcdev.foundryengine.editor.client.panel.tool.CataloguePanel;
import de.luckymcdev.foundryengine.editor.client.panel.tool.ConsolePanel;
import de.luckymcdev.foundryengine.editor.client.panel.tool.DevToolsPanel;
import de.luckymcdev.foundryengine.editor.client.panel.tool.EffectPanel;
import de.luckymcdev.foundryengine.editor.client.panel.tool.GitPanel;
import de.luckymcdev.foundryengine.editor.client.panel.tool.MinecraftToolsPanel;
import de.luckymcdev.foundryengine.editor.client.panel.tool.OutlinePanel;
import de.luckymcdev.foundryengine.editor.client.panel.tool.PakkuPanel;
import de.luckymcdev.foundryengine.editor.client.panel.tool.ProblemsPanel;
import de.luckymcdev.foundryengine.editor.client.panel.tool.StopwatchPanel;
import de.luckymcdev.foundryengine.editor.client.panel.view.HotkeySettingsPanel;
import de.luckymcdev.foundryengine.editor.client.panel.view.InfoPanel;
import de.luckymcdev.foundryengine.editor.client.panel.view.ThemeSelectorPanel;
import de.luckymcdev.foundryengine.editor.client.popup.test.TestPopUp;
import de.luckymcdev.foundryengine.imgui.client.ImGraphicsExtractor;
import de.luckymcdev.foundryengine.imgui.client.ImGuiManager;
import de.luckymcdev.foundryengine.imgui.client.hotkey.HotKeyManager;
import de.luckymcdev.foundryengine.network.common.packet.editor.GiveItemPacket;
import de.luckymcdev.foundryengine.network.common.packet.explorer.ClientBoundExplorerPacket;
import de.luckymcdev.foundryengine.network.common.packet.explorer.ServerBoundExplorerPacket;
import de.luckymcdev.foundryengine.post.PostProcessingMod;
import de.luckymcdev.foundryengine.util.common.EngineModPart;
import de.luckymcdev.foundryengine.util.common.EngineModule;
import foundry.imgui.api.ImGuiMC;
import foundry.imgui.neoforge.api.event.ImGuiLoadEventsNeoforge;
import foundry.imgui.neoforge.api.event.RegisterImGuiFontsEventNeoforge;
import foundry.imgui.neoforge.api.event.RenderImGuiEventsNeoforge;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.slf4j.Logger;

import java.util.concurrent.CompletableFuture;

/**
 * Owns the ImGui editor, its panels, hotkeys, icon exporter and reload listeners.
 */
@Mod(value = EditorMod.MODID, dist = Dist.CLIENT)
public final class EditorMod implements EngineModPart {
	public static final String MODID = "foundryengine_editor";
	public static final ModuleConfig MODULE = new ModuleConfig(EngineModule.EDITOR);
	private static final Logger LOGGER = LogUtils.getLogger();

	public EditorMod(IEventBus modBus, ModContainer modContainer) {
		if (!MODULE.registerAndCheck(modContainer)) {
			return;
		}
		this.wire(modBus);
		var browseCommand = new BrowseCommand();
		var fontTestCommand = new FontTestCommand();
		var generateIconsCommand = new GenerateIconsCommand();
		bus().addListener(browseCommand::onRegisterClientCommands);
		bus().addListener(fontTestCommand::onRegisterClientCommands);
		bus().addListener(generateIconsCommand::onRegisterClientCommands);
		Client.getManagers().register(new ImGuiManager());
		var editorManager = Client.getManagers().register(new EditorManager());
		Client.getManagers().register(new HotKeyManager());
		var b = bus();
		b.addListener(editorManager::onRenderAfterLevel);
		b.addListener(editorManager::onClientTickPost);
		modBus.addListener(this::onRegisterKeyMapping);
		modBus.addListener(this::onRegisterGuiLayers);
		modBus.addListener(this::addClientReloadListener);
		modBus.addListener(this::loadImGuiEvent);
		modBus.addListener(this::registerImGuiFonts);
		b.addListener(this::renderImGuiEvent);
		b.addListener(this::onClientTickPost);
		b.addListener(this::onRenderFramePost);
	}

	public static boolean isEnabled() {
		return MODULE.ENABLED.get();
	}

	@Override
	public void onCommonSetup(FMLCommonSetupEvent event) {
		var network = Common.getNetworkManager();
		network.register(ServerBoundExplorerPacket.DEFINITION);
		network.register(ClientBoundExplorerPacket.DEFINITION);
		network.register(GiveItemPacket.DEFINITION);
	}

	@Override
	public void onClientSetup(FMLClientSetupEvent event) {
		Client.getEditorManager().register(TestPanel.INSTANCE, NodeTestPanel.INSTANCE, GizmoTestPanel.INSTANCE, TextEditorTestPanel.INSTANCE, SmokeTestPanel.INSTANCE);
		Client.getEditorManager().register(MinecraftToolsPanel.INSTANCE, DevToolsPanel.INSTANCE);
		Client.getEditorManager().register(PakkuPanel.INSTANCE, GitPanel.INSTANCE);
		Client.getEditorManager().register(RecipeEditorPanel.INSTANCE, CataloguePanel.INSTANCE);
		Client.getEditorManager().register(StopwatchPanel.INSTANCE, ThemeSelectorPanel.INSTANCE, HotkeySettingsPanel.INSTANCE, InfoPanel.INSTANCE);
		Client.getEditorManager().register(ExplorerPanel.INSTANCE, ConsolePanel.INSTANCE, ProblemsPanel.INSTANCE, OutlinePanel.INSTANCE);

		Client.getEditorManager().register(TestPopUp.INSTANCE);
		if (PostProcessingMod.isEnabled()) {
			Client.getEditorManager().register(EffectPanel.INSTANCE);
		}

		var hkm = Client.getHotKeyManager();
		Common.getSavedDataManager().registerPersistable(hkm);
		hkm.register(Common.id("code_editor.save"), "Save", "Save active file", null, InputConstants.KEY_LCONTROL, InputConstants.KEY_S);
		hkm.register(Common.id("code_editor.find"), "Find", "Find in active file", null, InputConstants.KEY_LCONTROL, InputConstants.KEY_F);
		hkm.register(Common.id("code_editor.replace"), "Find/Replace", "Find and replace", null, InputConstants.KEY_LCONTROL, InputConstants.KEY_H);
		hkm.register(Common.id("code_editor.goto_line"), "Go to Line", "Go to a specific line", null, InputConstants.KEY_LCONTROL, InputConstants.KEY_G);
		hkm.getImHotKey().setOnHotKeySet(() ->
			Common.getSavedDataManager().update(hkm));
		Common.getSavedDataManager().load();

		ClientBoundExplorerPacket.CLIENT_HANDLER = p -> {
			switch (p.action()) {
				case FILE_LIST -> ExplorerPanel.INSTANCE.receiveRemoteFileList(p.entries());
				case FILE_CONTENT -> ExplorerPanel.INSTANCE.receiveRemoteFileContent(p.path(), p.payload());
				case RESOURCE_LIST -> ExplorerPanel.INSTANCE.receiveResourceList(p.resourceIds());
				case RESOURCE_CONTENT -> ExplorerPanel.INSTANCE.receiveResourceContent(p.path(), p.payload());
			}
		};
	}

	private void onRegisterKeyMapping(RegisterKeyMappingsEvent event) {
		event.registerCategory(Client.EDITOR_CATEGORY);
		event.register(Client.EDITOR_KEY);
		event.register(Client.MENU_BAR_KEY);
	}

	private void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
		event.registerAboveAll(Common.id("icon_exporter"), Client.getIconExporterLayer());
	}

	private void addClientReloadListener(AddClientReloadListenersEvent event) {
		event.addListener(Common.id("item_icon_cache"),
			createReloadListener(ImGraphicsExtractor::clearItemIconCache));
	}

	private PreparableReloadListener createReloadListener(Runnable r) {
		return (s, bg, barrier, game) ->
			CompletableFuture.<Void>supplyAsync(() -> null, bg)
				.thenCompose(barrier::wait)
				.thenAcceptAsync(v -> r.run(), game);
	}

	private void loadImGuiEvent(ImGuiLoadEventsNeoforge.Pre event) {
		Client.getImGuiManager().create();
		Client.getMainMenu().register();
	}

	private void registerImGuiFonts(RegisterImGuiFontsEventNeoforge event) {
		try (var ctx = ImGuiMC.withImGui()) {
			var font = ImGuiMC.getFont(ImGuiManager.FONT, false, false);
			font.setScale(font.getScale() * ImGuiManager.scaleOverride);
			ctx.io().setFontDefault(font);
			event.getAtlas().setFreeTypeRenderer(true);
		}
	}

	private void renderImGuiEvent(RenderImGuiEventsNeoforge.Pre event) {
		var imgui = Client.getImGuiManager();
		if (!imgui.isEnabled()) {
			return;
		}
		var mainMenu = Client.getMainMenu();
		var editor = Client.getEditorManager();
		try {
			imgui.begin();
			mainMenu.handleShortcuts();
			if (imgui.isMenuBarVisible()) {
				mainMenu.render();
			}
			editor.handleRender();
		} catch (Exception e) {
			LOGGER.error("ImGui editor frame failed", e);
		}
	}

	private void onClientTickPost(ClientTickEvent.Post event) {
		Client.getEditorController().clientTick();
	}

	private void onRenderFramePost(RenderFrameEvent.Post event) {
		Client.getIconExporterLayer().onPostRender();
	}
}