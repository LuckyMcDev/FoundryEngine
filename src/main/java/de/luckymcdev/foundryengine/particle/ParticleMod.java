package de.luckymcdev.foundryengine.particle;

import de.luckymcdev.foundryengine.Client;
import de.luckymcdev.foundryengine.particle.client.ParticleManager;
import de.luckymcdev.foundryengine.config.ModuleConfig;
import de.luckymcdev.foundryengine.util.common.EngineModPart;
import de.luckymcdev.foundryengine.util.common.EngineModule;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(ParticleMod.MODID)
public class ParticleMod implements EngineModPart {
	public static final String MODID = "foundryengine_particle";
	private static final ModuleConfig MODULE = new ModuleConfig(EngineModule.PARTICLE);

	public ParticleMod(IEventBus modBus, ModContainer modContainer) {
		if (!MODULE.registerAndCheck(modContainer)) {
			return;
		}
		this.wire(modBus);
		if (FMLEnvironment.getDist().isClient()) {
			var particleManager = Client.getManagers().register(new ParticleManager());
			modBus.addListener(particleManager::onRegisterParticleProviders);
		}
	}

	public static boolean isEnabled() {
		return MODULE.ENABLED.get();
	}
}
