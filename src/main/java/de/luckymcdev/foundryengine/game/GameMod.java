package de.luckymcdev.foundryengine.game;

import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.config.ModuleConfig;
import de.luckymcdev.foundryengine.event.common.GameEvents;
import de.luckymcdev.foundryengine.game.common.GameManager;
import de.luckymcdev.foundryengine.game.common.stage.GameStageHandler;
import de.luckymcdev.foundryengine.game.common.stage.table.StageTableManager;
import de.luckymcdev.foundryengine.game.server.command.StageCommand;
import de.luckymcdev.foundryengine.game.server.command.TestCommand;
import de.luckymcdev.foundryengine.util.common.EngineModPart;
import de.luckymcdev.foundryengine.util.common.EngineModule;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(GameMod.MODID)
public final class GameMod implements EngineModPart {
	public static final String MODID = "foundryengine_game";
	private static final ModuleConfig MODULE = new ModuleConfig(EngineModule.GAME);

	public GameMod(IEventBus modBus, ModContainer modContainer) {
		if (!MODULE.registerAndCheck(modContainer)) {
			return;
		}
		this.wire(modBus);
		var gameManager = Common.getManagers().register(new GameManager());
		var gameStageHandler = Common.getManagers().register(new GameStageHandler());
		var stageTableManager = Common.getManagers().register(new StageTableManager());
		var b = bus();
		b.addListener(new StageCommand(gameStageHandler, stageTableManager)::onRegisterCommands);
		b.addListener(new TestCommand()::onRegisterCommands);
		GameEvents.Internal.register(b);
		gameStageHandler.register(modBus);

		b.register(gameStageHandler.blocks());
		b.register(gameStageHandler.dimensions());
		b.register(gameStageHandler.item());
		b.register(gameStageHandler.loot());
		b.register(gameStageHandler.mobs());
		b.register(gameStageHandler.recipes());
		b.addListener(gameManager::onServerStarted);
		b.addListener(gameManager::onServerStopping);
		b.addListener(gameManager::onServerTick);
		b.addListener(gameManager::onLevelTick);
		b.addListener(gameStageHandler::onServerTick);

	}

	public static boolean isEnabled() {
		return MODULE.ENABLED.get();
	}

}