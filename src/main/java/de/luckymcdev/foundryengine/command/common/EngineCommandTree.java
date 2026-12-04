package de.luckymcdev.foundryengine.command.common;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

/**
 * Builds the shared `/engine` root and registers individual command branches.
 */
public final class EngineCommandTree {
	private EngineCommandTree() {
	}

	public static LiteralArgumentBuilder<CommandSourceStack> root() {
		return Commands.literal("engine");
	}

	public static void register(
		CommandDispatcher<CommandSourceStack> dispatcher,
		LiteralArgumentBuilder<CommandSourceStack> command
	) {
		dispatcher.register(root().then(command));
	}
}
