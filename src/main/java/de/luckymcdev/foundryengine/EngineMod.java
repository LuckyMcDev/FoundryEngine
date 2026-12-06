package de.luckymcdev.foundryengine;

import com.mojang.logging.LogUtils;
import de.luckymcdev.foundryengine.bundle.common.BundleManager;
import de.luckymcdev.foundryengine.game.common.GameManager;
import de.luckymcdev.foundryengine.log.common.EngineLogAppender;
import de.luckymcdev.foundryengine.network.common.NetworkManager;
import de.luckymcdev.foundryengine.savedata.common.SavedDataManager;
import de.luckymcdev.foundryengine.script.common.ScriptManager;
import de.luckymcdev.foundryengine.script.common.definition.ScriptEnv;
import de.luckymcdev.foundryengine.service.common.EngineServiceManager;
import de.luckymcdev.foundryengine.util.common.EngineModule;
import de.luckymcdev.foundryengine.command.server.FoundryCommands;
import de.luckymcdev.foundryengine.config.Config;
import de.luckymcdev.foundryengine.config.StartupConfig;
import de.luckymcdev.foundryengine.data.common.gen.BundleDataGenerator;
import de.luckymcdev.foundryengine.event.common.BlockEvents;
import de.luckymcdev.foundryengine.event.common.BundleEvents;
import de.luckymcdev.foundryengine.event.common.ClientEvents;
import de.luckymcdev.foundryengine.event.common.CommandEvents;
import de.luckymcdev.foundryengine.event.common.EntityEvents;
import de.luckymcdev.foundryengine.event.common.ItemEvents;
import de.luckymcdev.foundryengine.event.common.LevelEvents;
import de.luckymcdev.foundryengine.event.common.NetworkEvents;
import de.luckymcdev.foundryengine.event.common.PlayerEvents;
import de.luckymcdev.foundryengine.event.common.RecipeEvents;
import de.luckymcdev.foundryengine.event.common.ServerEvents;
import de.luckymcdev.foundryengine.event.common.SlotEvents;
import de.luckymcdev.foundryengine.event.common.StageEvents;
import de.luckymcdev.foundryengine.event.common.modification.BlockModificationEvent;
import de.luckymcdev.foundryengine.event.common.modification.ItemModificationEvent;
import de.luckymcdev.foundryengine.event.common.registry.RegistryEvent;
import de.luckymcdev.foundryengine.registry.common.RegistryCollector;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.CrashReportCallables;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeVersion;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.apache.commons.io.FileUtils;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;

/**
 * Core FoundryEngine entrypoint — owns only cross-cutting concerns:
 * registry collection, shared packets, block/item modification and saved data.
 */
@Mod(value = Common.MODID)
public class EngineMod {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final IEventBus BUS = NeoForge.EVENT_BUS;
	public static @Nullable ArtifactVersion modVersion;
	private static @Nullable IEventBus modBus;

	public EngineMod(IEventBus modBus, ModContainer modContainer) {
		EngineMod.modBus = modBus;
		EngineMod.modVersion = modContainer.getModInfo().getVersion();

		Common.writeNeoForgeVersion();
		EngineLogAppender.Holder.addAppender();

		var network = Common.getManagers().register(new NetworkManager());
		var savedData = Common.getManagers().register(new SavedDataManager(network));
		Common.getManagers().register(new EngineServiceManager());
		Common.getManagers().register(new ScriptManager(java.util.EnumSet.allOf(ScriptEnv.class)));

		ClientEvents.Internal.registerModBus(modBus);

		registerInternalEvents();

		modBus.addListener(network::onCommonSetup);
		modBus.addListener(network::handleRegistration);
		modBus.addListener(EventPriority.LOWEST, this::onLoadComplete);
		modBus.addListener(this::onItemModification);
		modBus.addListener(this::onEngineRegister);
		modBus.addListener(Config::onLoad);
		modBus.addListener(Config::onReload);

		BUS.addListener(this::onRegisterCommands);
		BUS.addListener(savedData::onServerStarted);
		BUS.addListener(savedData::onServerTick);
		BUS.addListener(savedData::onServerStopping);
		BUS.addListener(savedData::onPlayerChangedDimension);

		registerCrashReportCallables();

		Config.registerCommon(modContainer);
		Config.registerStartup(modContainer);

		if (StartupConfig.CLEAR_DATA_CACHE.get()) {
			try {
				FileUtils.deleteDirectory(BundleDataGenerator.OUTPUT_ROOT.toFile());
			} catch (IOException e) {
				LOGGER.error("Could not clear Data Cache.");
			}
			StartupConfig.CLEAR_DATA_CACHE.set(false);
		}

		LOGGER.info("""
				
				███████╗███████╗
				██╔════╝██╔════╝  Foundry Engine {}
				█████╗  █████╗    Running on NeoForge {}
				██╔══╝  ██╔══╝    Minecraft {}
				██║     ███████╗  Platform {}
				╚═╝     ╚══════╝""",
			modVersion,
			NeoForgeVersion.getVersion(),
			SharedConstants.getCurrentVersion().name(),
			Util.getPlatform().name());
	}

	@ApiStatus.Internal
	public static @Nullable IEventBus getModBus() {
		return modBus;
	}

	private void registerInternalEvents() {
		BlockEvents.Internal.register(BUS);
		ClientEvents.Internal.register(BUS);
		CommandEvents.Internal.register(BUS);
		EntityEvents.Internal.register(BUS);
		ItemEvents.Internal.register(BUS);
		LevelEvents.Internal.register(BUS);
		NetworkEvents.Internal.register(BUS);
		PlayerEvents.Internal.register(BUS);
		RecipeEvents.Internal.register(BUS);
		ServerEvents.Internal.register(BUS);
		StageEvents.Internal.register(BUS);
		SlotEvents.Internal.register(BUS);
	}

	private void onEngineRegister(RegisterEvent event) {
		if (modBus == null) {
			return;
		}
		RegistryCollector collector = new RegistryCollector();
		Common.setRegistryCollector(collector);
		RegistryEvent registryEvent = new RegistryEvent(event, collector);
		modBus.post(registryEvent);
		BundleEvents.Internal.postRegistry(registryEvent);
	}

	private void registerCrashReportCallables() {
		CrashReportCallables.registerCrashCallable("FoundryEngine Bundles", () -> {
			if (!Common.getManagers().has(BundleManager.class)) {
				return "Disabled";
			}
			var bundles = Common.getBundleManager().getBundles();
			if (bundles.isEmpty()) {
				return "None";
			}
			var sb = new StringBuilder("\n");
			for (var bundle : bundles) {
				var info = bundle.info();
				sb.append("\t\t- ").append(info.id()).append(" v").append(info.versionInfo());
				if (!info.authors().isEmpty()) {
					sb.append(" by ").append(String.join(", ", info.authors()));
				}
				sb.append('\n');
			}
			return sb.toString().stripTrailing();
		}, () -> Common.getManagers().has(BundleManager.class)
			&& Common.getBundleManager().anyBundles());

		CrashReportCallables.registerCrashCallable("FoundryEngine Game Sessions", () -> {
			if (!Common.getManagers().has(GameManager.class)) {
				return "Disabled";
			}
			var sessions = Common.getGameManager().getAllSessions();
			if (sessions.isEmpty()) {
				return "None";
			}
			var sb = new StringBuilder("\n");
			for (var session : sessions) {
				sb.append("\t\t- ").append(session.id()).append('\n');
			}
			return sb.toString().stripTrailing();
		}, () -> Common.getManagers().has(GameManager.class)
			&& Common.getGameManager().anySession());
	}

	private void onItemModification(ModifyDefaultComponentsEvent event) {
		ItemModificationEvent.bind(event);
		for (Item item : BuiltInRegistries.ITEM) {
			var e = new ItemModificationEvent(item);
			BUS.post(e);
		}
		ItemModificationEvent.flush();
	}

	private void onLoadComplete(FMLLoadCompleteEvent event) {
		event.enqueueWork(() -> {
			logModuleStatus();
			for (Block block : BuiltInRegistries.BLOCK) {
				var e = new BlockModificationEvent(block);
				BUS.post(e);
			}
		});
	}

	private void logModuleStatus() {
		LOGGER.info(EngineModule.statusReport());
	}

	private void onRegisterCommands(RegisterCommandsEvent event) {
		FoundryCommands.registerCore(event.getDispatcher(), event.getBuildContext());
	}

}