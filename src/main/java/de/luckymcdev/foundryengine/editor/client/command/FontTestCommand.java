package de.luckymcdev.foundryengine.editor.client.command;

import de.luckymcdev.foundryengine.Client;
import de.luckymcdev.foundryengine.command.common.EngineCommandTree;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

/**
 * Registers the editor font preview command.
 */
public class FontTestCommand {
	public void onRegisterClientCommands(RegisterClientCommandsEvent event) {
		EngineCommandTree.register(
			event.getDispatcher(),
			Commands.literal("test")
				.then(Commands.literal("font")
					.then(Commands.literal("check")
						.executes(context -> {
							var player = context.getSource().getPlayer();
							if (player == null) {
								return 0;
							}
							player.sendSystemMessage(Component.literal("Component Test")
								.withStyle(style -> style.withFont(Client.Fonts.BOLD_ITALIC.get())));
							return 1;
						}))));
	}
}
