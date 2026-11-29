package de.luckymcdev.foundryengine.skybox;

import de.luckymcdev.foundryengine.Client;
import de.luckymcdev.foundryengine.config.ModuleConfig;
import de.luckymcdev.foundryengine.manager.api.ManagerKey;
import de.luckymcdev.foundryengine.skybox.client.SkyboxManager;
import de.luckymcdev.foundryengine.skybox.client.SkyboxType;
import de.luckymcdev.foundryengine.util.common.EngineModPart;
import de.luckymcdev.foundryengine.util.common.EngineModule;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.CustomSkyboxRenderer;
import net.neoforged.neoforge.client.event.RegisterCustomEnvironmentEffectRendererEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jspecify.annotations.Nullable;

@Mod(value = SkyboxMod.MODID, dist = Dist.CLIENT)
public class SkyboxMod implements EngineModPart {
	public static final String MODID = "foundryengine_skybox";
	private static final ModuleConfig MODULE = new ModuleConfig(EngineModule.SKYBOX);

	private final @Nullable SkyboxManager skyboxManager;

	public SkyboxMod(IEventBus modBus, ModContainer modContainer) {
		if (!MODULE.registerAndCheck(modContainer)) {
			this.skyboxManager = null;
			return;
		}
		this.wire(modBus);

		this.skyboxManager = new SkyboxManager();
		Client.getManagers().register(ManagerKey.SKYBOX, this.skyboxManager);
		NeoForge.EVENT_BUS.addListener(this.skyboxManager::onExtract);

		modBus.addListener(this::registerCustomEnvironmentEffect);
		modBus.addListener(this::registerRenderPipelines);
	}

	public static boolean isEnabled() {
		return MODULE.ENABLED.get();
	}

	@Override
	public void onClientSetup(FMLClientSetupEvent event) {
		SkyboxManager mgr = Client.getManagers().requireOrNull(ManagerKey.SKYBOX, SkyboxManager.class);
		assert mgr != null;
		//mgr.enable(Level.OVERWORLD, SkyboxType.SHADER);
	}

	private void registerCustomEnvironmentEffect(RegisterCustomEnvironmentEffectRendererEvent event) {
		if (skyboxManager == null) {
			return;
		}

		for (SkyboxType type : SkyboxType.values()) {
			CustomSkyboxRenderer renderer = skyboxManager.registerRenderer(type);
			event.registerSkyboxRenderer(type.identifier(), renderer);
		}

		event.registerSkyboxRenderer(SkyboxManager.MANAGED_ID, skyboxManager.getManagedRenderer());
	}

	private void registerRenderPipelines(RegisterRenderPipelinesEvent event) {
		if (skyboxManager == null) {
			return;
		}
		event.registerPipeline(skyboxManager.getTextureSkyboxPipeline());
		event.registerPipeline(skyboxManager.getShaderSkyboxPipeline());
	}
}