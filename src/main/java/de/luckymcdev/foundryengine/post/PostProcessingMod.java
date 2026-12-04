package de.luckymcdev.foundryengine.post;

import de.luckymcdev.foundryengine.Client;
import de.luckymcdev.foundryengine.config.ModuleConfig;
import de.luckymcdev.foundryengine.post.client.PostEffectManager;
import de.luckymcdev.foundryengine.util.common.EngineModPart;
import de.luckymcdev.foundryengine.util.common.EngineModule;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(PostProcessingMod.MODID)
public class PostProcessingMod implements EngineModPart {
	public static final String MODID = "foundryengine_postprocessing";
	private static final ModuleConfig MODULE = new ModuleConfig(EngineModule.POST_PROCESSING);

	public PostProcessingMod(IEventBus modBus, ModContainer modContainer) {
		if (!MODULE.registerAndCheck(modContainer)) {
			return;
		}
		this.wire(modBus);
		if (FMLEnvironment.getDist().isClient()) {
			var postEffectManager = Client.getManagers().register(new PostEffectManager());
			modBus.addListener(postEffectManager::onAddClientReloadListeners);
		}
	}

	public static boolean isEnabled() {
		return MODULE.ENABLED.get();
	}

}