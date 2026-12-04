package de.luckymcdev.foundryengine.bundle.server.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.logging.LogUtils;
import de.luckymcdev.foundryengine.command.common.EngineCommandTree;
import de.luckymcdev.foundryengine.command.server.EngineCommand;
import de.luckymcdev.foundryengine.config.StartupConfig;
import de.luckymcdev.foundryengine.script.common.ScriptTimeout;
import de.luckymcdev.foundryengine.script.common.ScriptTimeoutException;
import de.luckymcdev.foundryengine.script.common.sandbox.FilteringClassLoader;
import de.luckymcdev.foundryengine.util.common.ErrorHandler;
import groovy.lang.Binding;
import groovy.lang.GroovyShell;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.codehaus.groovy.control.CompilerConfiguration;
import org.slf4j.Logger;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Registers the server-side Groovy evaluation command for bundles.
 */
public class EvalCommand implements EngineCommand {
	private static final Logger LOGGER = LogUtils.getLogger();

	public void onRegisterCommands(RegisterCommandsEvent event) {
		EngineCommandTree.register(event.getDispatcher(), build(event.getBuildContext()));
	}

	@Override
	public LiteralArgumentBuilder<CommandSourceStack> build(CommandBuildContext buildContext) {
		return Commands.literal("eval")
			.requires(src -> is(src, StartupConfig.EVAL_COMMAND_PERMISSION.get()))
			.then(Commands.argument("code", StringArgumentType.greedyString()).executes(this::execute));
	}

	private int execute(CommandContext<CommandSourceStack> ctx) {
		if (!StartupConfig.EVAL_COMMAND_ENABLED.get()) {
			sendFailure(ctx, "Eval command is disabled in the config.");
			return 0;
		}
		String code = StringArgumentType.getString(ctx, "code");

		ByteArrayOutputStream capturedOut = new ThreadSafeByteArrayOutputStream();
		PrintStream capturePs = new PrintStream(capturedOut);
		PrintStream oldOut = System.out;
		System.setOut(capturePs);

		try {
			Binding binding = new Binding();

			binding.setVariable("player", ctx.getSource().getPlayer());
			binding.setVariable("level", ctx.getSource().getLevel());
			binding.setVariable("server", ctx.getSource().getServer());
			binding.setVariable("source", ctx.getSource());

			GroovyShell shell = new GroovyShell(
				new FilteringClassLoader(
					Thread.currentThread().getContextClassLoader()
				),
				binding,
				new CompilerConfiguration()
			);

			Object result = ScriptTimeout.call(() -> shell.evaluate(code),
				StartupConfig.SCRIPT_TIMEOUT_SECONDS.get(), "eval");
			System.setOut(oldOut);

			StringBuilder response = new StringBuilder();
			String printed = capturedOut.toString().trim();
			if (!printed.isEmpty()) {
				response.append(printed);
			}
			if (result != null) {
				if (!response.isEmpty()) {
					response.append("\n");
				}
				response.append("Result: ").append(result);
			} else if (response.isEmpty()) {
				response.append("Executed successfully (null)");
			}

			sendSuccess(ctx, response.toString(), false);
		} catch (ScriptTimeoutException e) {
			System.setOut(oldOut);
			sendFailure(ctx, "Eval timed out after " + StartupConfig.SCRIPT_TIMEOUT_SECONDS.get() + "s");
		} catch (Exception e) {
			System.setOut(oldOut);
			StackTraceElement scriptFrame = ErrorHandler.findScriptFrame(e);
			String loc = scriptFrame != null ? " at line " + scriptFrame.getLineNumber() : "";
			LOGGER.error("Error evaluating code{}: {}", loc, e.getMessage(), e);
			sendFailure(ctx, "Error: " + ErrorHandler.getShortErrorMessage(e) + loc);
		}
		return 1;
	}

	private static final class ThreadSafeByteArrayOutputStream extends ByteArrayOutputStream {

		@Override
		public synchronized void write(int b) {
			super.write(b);
		}

		@Override
		public synchronized void write(byte[] b, int off, int len) {
			super.write(b, off, len);
		}

		@Override
		public synchronized String toString() {
			return super.toString();
		}
	}
}