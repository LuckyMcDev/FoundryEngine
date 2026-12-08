package de.luckymcdev.foundryengine.dialogue;

import de.luckymcdev.foundryengine.Client;
import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.config.ModuleConfig;
import de.luckymcdev.foundryengine.dialogue.client.ClientDialogueManager;
import de.luckymcdev.foundryengine.dialogue.common.DialogueManager;
import de.luckymcdev.foundryengine.dialogue.common.DialogueNode;
import de.luckymcdev.foundryengine.dialogue.common.DialogueSession;
import de.luckymcdev.foundryengine.dialogue.server.command.DialogueCommand;
import de.luckymcdev.foundryengine.editor.EditorMod;
import de.luckymcdev.foundryengine.editor.client.panel.editor.DialogueEditorPanel;
import de.luckymcdev.foundryengine.event.common.DialogueEvents;
import de.luckymcdev.foundryengine.network.common.packet.dialogue.ClientboundDialoguePacket;
import de.luckymcdev.foundryengine.network.common.packet.dialogue.DialogueSavePacket;
import de.luckymcdev.foundryengine.network.common.packet.dialogue.ServerboundDialoguePacket;
import de.luckymcdev.foundryengine.util.common.EngineModPart;
import de.luckymcdev.foundryengine.util.common.EngineModule;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(DialogueMod.MODID)
public final class DialogueMod implements EngineModPart {
	public static final String MODID = "foundryengine_dialogue";
	private static final ModuleConfig MODULE = new ModuleConfig(EngineModule.DIALOGUE);

	public DialogueMod(IEventBus modBus, ModContainer modContainer) {
		if (!MODULE.registerAndCheck(modContainer)) {
			return;
		}
		DialogueEvents.Internal.register(bus());
		this.wire(modBus);
		var dialogueManager = Common.getManagers().register(new DialogueManager(Common.getSavedDataManager()));
		bus().addListener(new DialogueCommand(dialogueManager)::onRegisterCommands);
		if (FMLEnvironment.getDist().isClient()) {
			Client.getManagers().register(new ClientDialogueManager());
		}
		var b = bus();
		b.addListener(dialogueManager::onPlayerLoggedOut);
	}

	public static boolean isEnabled() {
		return MODULE.ENABLED.get();
	}

	@Override
	public void onCommonSetup(FMLCommonSetupEvent event) {
		var network = Common.getNetworkManager();
		network.register(ClientboundDialoguePacket.DEFINITION);
		network.register(ServerboundDialoguePacket.DEFINITION);
		network.register(DialogueSavePacket.DEFINITION);
	}

	@Override
	public void onClientSetup(FMLClientSetupEvent event) {
		if (EditorMod.isEnabled()) {
			var editor = Client.getEditorManager();
			var dialogueEditor = DialogueEditorPanel.INSTANCE;
			editor.register(dialogueEditor);
			dialogueEditor.getPopups().forEach(editor::register);
		}
		ClientboundDialoguePacket.CLIENT_HANDLER = p -> {
			var mgr = Client.getDialogueManager();
			switch (p.action()) {
				case SHOW -> mgr.startDialogue(p.treeId(),
					DialogueSession.fromNbt(p.session()), DialogueNode.fromNbt(p.node()));
				case ADVANCE -> mgr.advanceDialogue(
					DialogueSession.fromNbt(p.session()), DialogueNode.fromNbt(p.node()));
				case ENDED -> mgr.endDialogue();
			}
		};
	}

}