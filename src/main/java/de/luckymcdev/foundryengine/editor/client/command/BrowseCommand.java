package de.luckymcdev.foundryengine.editor.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import de.luckymcdev.foundryengine.EnginePaths;
import de.luckymcdev.foundryengine.command.common.EngineCommandTree;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.util.Util;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

/**
 * Registers the editor command for opening FoundryEngine's working directory.
 */
public class BrowseCommand {
	public void onRegisterClientCommands(RegisterClientCommandsEvent event) {
		EngineCommandTree.register(event.getDispatcher(), build(event.getBuildContext()));
	}

	public LiteralArgumentBuilder<CommandSourceStack> build(CommandBuildContext context) {
		return Commands.literal("browse").executes(c -> {
			Util.getPlatform().openPath(EnginePaths.DIRECTORY);
			return 1;
		});
	}
}
