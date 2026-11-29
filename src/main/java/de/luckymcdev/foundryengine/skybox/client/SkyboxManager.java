package de.luckymcdev.foundryengine.skybox.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.manager.api.EngineManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.CustomSkyboxRenderer;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4fc;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

//? if >=26.2 {
/*import com.mojang.blaze3d.PrimitiveTopology;
import net.minecraft.client.renderer.BindGroupLayouts;
*///?} else {
import com.mojang.blaze3d.vertex.VertexFormat;
 //?}

public class SkyboxManager implements EngineManager {

	public static final Identifier MANAGED_ID = Common.id("managed");

	private final RenderPipeline textureSkyboxPipeline;
	private final RenderPipeline shaderSkyboxPipeline;

	private final Map<SkyboxType, CustomSkyboxRenderer> renderers = new ConcurrentHashMap<>();
	private final Map<ResourceKey<Level>, SkyboxType> enabledByDimension = new ConcurrentHashMap<>();

	private final CustomSkyboxRenderer managedRenderer = new CustomSkyboxRenderer() {
		@Override
		public boolean renderSky(LevelRenderState levelRenderState,
								 SkyRenderState skyRenderState,
								 Matrix4fc modelViewMatrix,
								 Runnable setupFog) {
			return SkyboxManager.this.renderManagedSky(levelRenderState, skyRenderState, modelViewMatrix, setupFog);
		}
	};

	private volatile SkyboxType fallbackType = null;
	private boolean installed = false;

	public SkyboxManager() {
		//? if >=26.2 {
		/*this.textureSkyboxPipeline = RenderPipeline.builder()
			.withLocation(Common.id("pipeline/texture_skybox"))
			.withVertexShader(Common.id("core/engine_texture_skybox"))
			.withFragmentShader(Common.id("core/engine_texture_skybox"))
			.withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
			.withBindGroupLayout(BindGroupLayouts.SAMPLER0)
			.withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
			.withPrimitiveTopology(PrimitiveTopology.QUADS)
			.withCull(false)
			.withDepthStencilState(Optional.empty())
			.build();

		this.shaderSkyboxPipeline = RenderPipeline.builder()
			.withLocation(Common.id("pipeline/shader_skybox"))
			.withVertexShader(Common.id("core/engine_shader_skybox"))
			.withFragmentShader(Common.id("core/engine_shader_skybox"))
			.withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
			.withVertexBinding(0, DefaultVertexFormat.POSITION)
			.withPrimitiveTopology(PrimitiveTopology.QUADS)
			.withCull(false)
			.withDepthStencilState(Optional.empty())
			.build();
		*///?} else {
		this.textureSkyboxPipeline = RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
			.withLocation(Common.id("pipeline/texture_skybox"))
			.withVertexShader(Common.id("core/engine_texture_skybox"))
			.withFragmentShader(Common.id("core/engine_texture_skybox"))
			.withSampler("Sampler0")
			.withCull(false)
			.withDepthStencilState(Optional.empty())
			.withVertexFormat(DefaultVertexFormat.POSITION_TEX, VertexFormat.Mode.QUADS)
			.build();

		this.shaderSkyboxPipeline = RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
			.withLocation(Common.id("pipeline/shader_skybox"))
			.withVertexShader(Common.id("core/engine_shader_skybox"))
			.withFragmentShader(Common.id("core/engine_shader_skybox"))
			.withCull(false)
			.withDepthStencilState(Optional.empty())
			.withVertexFormat(DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS)
			.build();
		//?}
	}

	public RenderPipeline getTextureSkyboxPipeline() {
		return textureSkyboxPipeline;
	}

	public RenderPipeline getShaderSkyboxPipeline() {
		return shaderSkyboxPipeline;
	}

	public CustomSkyboxRenderer getManagedRenderer() {
		return managedRenderer;
	}

	public CustomSkyboxRenderer createRenderer(SkyboxType type) {
		return switch (type) {
			case TEXTURE -> new EngineTextureSkybox(textureSkyboxPipeline);
			case SHADER -> new EngineShaderSkybox(shaderSkyboxPipeline);
		};
	}

	public CustomSkyboxRenderer registerRenderer(SkyboxType type) {
		CustomSkyboxRenderer renderer = createRenderer(type);
		renderers.put(type, renderer);
		return renderer;
	}

	public void registerRenderer(SkyboxType type, CustomSkyboxRenderer renderer) {
		renderers.put(type, renderer);
	}

	public CustomSkyboxRenderer getRenderer(SkyboxType type) {
		return renderers.get(type);
	}

	public void enable(ResourceKey<Level> dimension, SkyboxType type) {
		if (type == null) {
			enabledByDimension.remove(dimension);
		} else {
			enabledByDimension.put(dimension, type);
		}
	}

	public void enable(Level level, SkyboxType type) {
		if (level != null) {
			enable(level.dimension(), type);
		}
	}

	public void disable(ResourceKey<Level> dimension) {
		enabledByDimension.remove(dimension);
	}

	public void disable(Level level) {
		if (level != null) {
			disable(level.dimension());
		}
	}

	public SkyboxType getEnabled(ResourceKey<Level> dimension) {
		return enabledByDimension.get(dimension);
	}

	public SkyboxType getFallback() {
		return fallbackType;
	}

	public void setFallback(SkyboxType type) {
		fallbackType = type;
	}

	public void install() {
		if (installed) {
			return;
		}
		installed = true;
		NeoForge.EVENT_BUS.addListener(this::onExtract);
	}

	private void onExtract(ExtractLevelRenderStateEvent event) {
		LevelRenderState state = event.getRenderState();
		if (resolve(event.getLevel()) != null) {
			state.customSkyboxRenderer = managedRenderer;
		}
	}

	private boolean renderManagedSky(LevelRenderState levelRenderState,
									 SkyRenderState skyRenderState,
									 Matrix4fc modelViewMatrix,
									 Runnable setupFog) {
		Minecraft mc = Minecraft.getInstance();
		SkyboxType type = mc.level != null ? resolve(mc.level) : fallbackType;
		if (type == null) {
			return false;
		}
		CustomSkyboxRenderer delegate = renderers.get(type);
		return delegate != null && delegate.renderSky(levelRenderState, skyRenderState, modelViewMatrix, setupFog);
	}

	private SkyboxType resolve(Level level) {
		if (level == null) {
			return fallbackType;
		}
		SkyboxType byDim = enabledByDimension.get(level.dimension());
		return byDim != null ? byDim : fallbackType;
	}
}