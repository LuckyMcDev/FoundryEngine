package de.luckymcdev.foundryengine.command.server;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import de.luckymcdev.foundryengine.command.common.EngineCommandTree;
import de.luckymcdev.foundryengine.command.server.builtin.DumpCommand;
import de.luckymcdev.foundryengine.command.server.builtin.HandCommand;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;

import java.util.List;

/**
 * Command Registry.
 *
 * <p>Only core-owned server commands live here. Feature commands register through their owning modules.</p>
 */
public class FoundryCommands {
	public static void registerCore(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
		LiteralArgumentBuilder<CommandSourceStack> engineRoot = EngineCommandTree.root();
		for (EngineCommand command : commands()) {
			engineRoot.then(command.build(context));
		}
		dispatcher.register(engineRoot);
	}

	private static List<EngineCommand> commands() {
		return List.of(
			new DumpCommand(),
			new HandCommand()
		);
	}
}