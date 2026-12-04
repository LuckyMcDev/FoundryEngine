package de.luckymcdev.foundryengine.skybox.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.manager.common.EngineManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.CustomSkyboxRenderer;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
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
	private final Map<Identifier, CustomSkyboxRenderer> renderers = new ConcurrentHashMap<>();
	private final Map<ResourceKey<Level>, Identifier> enabledByDimension = new ConcurrentHashMap<>();

	private final CustomSkyboxRenderer managedRenderer = new CustomSkyboxRenderer() {
		@Override
		public boolean renderSky(LevelRenderState levelRenderState,
								 SkyRenderState skyRenderState,
								 Matrix4fc modelViewMatrix,
								 Runnable setupFog) {
			return SkyboxManager.this.renderManagedSky(levelRenderState, skyRenderState, modelViewMatrix, setupFog);
		}
	};
	private volatile Identifier fallbackId = null;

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

	private static SkyboxType fromIdentifier(Identifier id) {
		for (SkyboxType type : SkyboxType.values()) {
			if (type.identifier().equals(id)) {
				return type;
			}
		}
		return null;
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
			case TEXTURE -> new EngineTextureSkybox(textureSkyboxPipeline, EngineTextureSkybox.defaultFaces());
			case SHADER -> new EngineShaderSkybox(shaderSkyboxPipeline);
		};
	}

	/**
	 * Registers the built-in renderer for the given {@link SkyboxType}.
	 */
	public CustomSkyboxRenderer registerRenderer(SkyboxType type) {
		CustomSkyboxRenderer renderer = createRenderer(type);
		renderers.put(type.identifier(), renderer);
		return renderer;
	}

	/**
	 * Registers a custom renderer under the given identifier.
	 */
	public CustomSkyboxRenderer registerRenderer(Identifier id, CustomSkyboxRenderer renderer) {
		renderers.put(id, renderer);
		return renderer;
	}

	/**
	 * Registers a texture skybox with explicit face textures.
	 * Face order: north, south, east, west, up, down.
	 *
	 * @param id    the identifier used to enable this skybox with {@link #enable(ResourceKey, Identifier)}
	 * @param faces exactly six texture identifiers
	 */
	public CustomSkyboxRenderer registerTexture(Identifier id, Identifier[] faces) {
		return registerRenderer(id, new EngineTextureSkybox(textureSkyboxPipeline, faces));
	}

	/**
	 * Convenience overload taking the six textures explicitly.
	 */
	public CustomSkyboxRenderer registerTexture(Identifier id,
												Identifier north, Identifier south,
												Identifier east, Identifier west,
												Identifier up, Identifier down) {
		return registerTexture(id, new Identifier[]{north, south, east, west, up, down});
	}

	public CustomSkyboxRenderer getRenderer(SkyboxType type) {
		return renderers.get(type.identifier());
	}

	public CustomSkyboxRenderer getRenderer(Identifier id) {
		return renderers.get(id);
	}

	public void enable(ResourceKey<Level> dimension, SkyboxType type) {
		enable(dimension, type == null ? null : type.identifier());
	}

	public void enable(ResourceKey<Level> dimension, Identifier skyboxId) {
		if (skyboxId == null) {
			enabledByDimension.remove(dimension);
		} else {
			enabledByDimension.put(dimension, skyboxId);
		}
	}

	public void enable(Level level, SkyboxType type) {
		if (level != null) {
			enable(level.dimension(), type);
		}
	}

	public void enable(Level level, Identifier skyboxId) {
		if (level != null) {
			enable(level.dimension(), skyboxId);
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

	/**
	 * @return the enabled skybox id for the given dimension, or {@code null}.
	 */
	public Identifier getEnabled(ResourceKey<Level> dimension) {
		return enabledByDimension.get(dimension);
	}

	public SkyboxType getFallback() {
		return fallbackId == null ? null : fromIdentifier(fallbackId);
	}

	public void setFallback(SkyboxType type) {
		fallbackId = type == null ? null : type.identifier();
	}

	public void setFallback(Identifier skyboxId) {
		fallbackId = skyboxId;
	}

	public Identifier getFallbackId() {
		return fallbackId;
	}

	public void onExtract(ExtractLevelRenderStateEvent event) {
		LevelRenderState state = event.getRenderState();
		if (resolveRenderer(event.getLevel()) != null) {
			state.customSkyboxRenderer = managedRenderer;
		}
	}

	private boolean renderManagedSky(LevelRenderState levelRenderState,
									 SkyRenderState skyRenderState,
									 Matrix4fc modelViewMatrix,
									 Runnable setupFog) {
		Minecraft mc = Minecraft.getInstance();
		CustomSkyboxRenderer delegate = resolveRenderer(mc.level);
		if (delegate == null) {
			return false;
		}
		return delegate.renderSky(levelRenderState, skyRenderState, modelViewMatrix, setupFog);
	}

	private Identifier resolveId(Level level) {
		if (level == null) {
			return fallbackId;
		}
		Identifier id = enabledByDimension.get(level.dimension());
		return id != null ? id : fallbackId;
	}

	private CustomSkyboxRenderer resolveRenderer(Level level) {
		Identifier id = resolveId(level);
		return id == null ? null : renderers.get(id);
	}
}