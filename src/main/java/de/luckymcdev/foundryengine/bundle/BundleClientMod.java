package de.luckymcdev.foundryengine.bundle;

import com.mojang.logging.LogUtils;
import de.luckymcdev.foundryengine.Client;
import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.EnginePaths;
import de.luckymcdev.foundryengine.bundle.common.BundleLifecycleListener;
import de.luckymcdev.foundryengine.bundle.common.modcompat.BundleModContainer;
import de.luckymcdev.foundryengine.config.StartupConfig;
import de.luckymcdev.foundryengine.debug.client.screen.BundleDebugEntry;
import de.luckymcdev.foundryengine.network.common.packet.BundleHashPacket;
import de.luckymcdev.foundryengine.script.client.MaliciousScriptScreen;
import de.luckymcdev.foundryengine.script.common.sandbox.SandboxWaiver;
import de.luckymcdev.foundryengine.util.common.FolderHash;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterDebugEntriesEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(value = BundleMod.MODID, dist = Dist.CLIENT)
public final class BundleClientMod {
	private static final Logger LOGGER = LogUtils.getLogger();

	public BundleClientMod(IEventBus modBus, ModContainer modContainer) {
		modBus.addListener(this::onRegisterDebugEntry);
		modBus.addListener(this::onClientSetup);
		Common.getBundleManager().getLifecycleDispatcher().register(new BundleLifecycleListener() {
			@Override
			public void onBundleReloadCompleted() {
				Minecraft.getInstance().execute(() -> {
					LOGGER.info("Reloading client bundle scripts...");
					Common.getBundleManager().loadClientScripts();
					Common.getBundleManager().reportScriptErrors();
				});
			}
		});
		var bus = NeoForge.EVENT_BUS;
		bus.addListener(this::onLoggingIn);
	}

	private void onClientSetup(FMLClientSetupEvent event) {
		if (!BundleMod.isEnabled()) {
			return;
		}

		event.enqueueWork(() -> {
			Common.getBundleManager().loadClientScripts();
			Common.getBundleManager().reportScriptErrors();

			for (var container : Common.getBundleManager().getBundleContainers()) {
				if (container instanceof BundleModContainer) {
					container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
				}
			}
		});
	}

	private void onRegisterDebugEntry(RegisterDebugEntriesEvent event) {
		if (!BundleMod.isEnabled()) {
			return;
		}
		event.register(Common.id("bundles_info"), new BundleDebugEntry(Common.getBundleManager()));
	}

	public static boolean shouldDeferCompleteModLoading() {
		return BundleMod.isEnabled()
			&& StartupConfig.DISABLE_CLASS_FILTER.get()
			&& !SandboxWaiver.isAccepted();
	}

	public static void showClassFilterScreen(Runnable onComplete) {
		var parent = Client.getCurrentScreen();
		Minecraft.getInstance().execute(() ->
			Client.setScreen(new MaliciousScriptScreen(parent,
				() -> {
					onClassFilterAccepted();
					onComplete.run();
				},
				() -> {
					onClassFilterDeclined();
					onComplete.run();
				})));
	}

	private static void onClassFilterAccepted() {
		try {
			SandboxWaiver.markAccepted();
		} catch (java.io.IOException e) {
			LOGGER.error("Failed to write acceptance file", e);
			return;
		}
		Common.getScriptManager().unloadAll();
	}

	private static void onClassFilterDeclined() {
		StartupConfig.DISABLE_CLASS_FILTER.set(false);
		StartupConfig.DISABLE_CLASS_FILTER.save();
		StartupConfig.SPEC.save();
		Common.getScriptManager().unloadAll();
	}

	private void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
		if (!BundleMod.isEnabled()) {
			return;
		}
		FolderHash.hashFolderAsync(EnginePaths.BUNDLES)
			.thenAccept(hash -> ClientPacketDistributor.sendToServer(new BundleHashPacket(hash)))
			.exceptionally(e -> {
				LOGGER.error("Failed to hash bundles folder", e);
				return null;
			});
	}
}