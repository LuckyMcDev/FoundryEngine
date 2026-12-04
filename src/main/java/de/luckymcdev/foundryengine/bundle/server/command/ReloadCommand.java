package de.luckymcdev.foundryengine.bundle.server.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import de.luckymcdev.foundryengine.bundle.common.BundleManager;
import de.luckymcdev.foundryengine.command.common.EngineCommandTree;
import de.luckymcdev.foundryengine.command.server.EngineCommand;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Registers the command for reloading bundles.
 */
public class ReloadCommand implements EngineCommand {
	private final BundleManager bundleManager;

	public ReloadCommand(BundleManager bundleManager) {
		this.bundleManager = bundleManager;
	}

	public void onRegisterCommands(RegisterCommandsEvent event) {
		EngineCommandTree.register(event.getDispatcher(), build(event.getBuildContext()));
	}

	@Override
	public LiteralArgumentBuilder<CommandSourceStack> build(CommandBuildContext buildContext) {
		return Commands.literal("reload")
			.requires(this::isAdmin)
			.executes(context -> {
				CommandSourceStack source = context.getSource();
				try {
					bundleManager.reload();
					source.sendSuccess(() -> Component.literal("Scripts reloaded successfully!"), true);
					return 1;
				} catch (RuntimeException e) {
					source.sendFailure(Component.literal("Failed to reload scripts: " + e.getMessage()));
					return 0;
				}
			});
	}
}