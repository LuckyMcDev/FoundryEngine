package de.luckymcdev.foundryengine.skybox.client;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import de.luckymcdev.foundryengine.Common;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.CustomSkyboxRenderer;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Optional;

//? if >=26.2 {
/*import org.joml.Vector4fc;
import com.mojang.blaze3d.PrimitiveTopology;
*///?} else {
import com.mojang.blaze3d.vertex.VertexFormat;
//?}

public class EngineTextureSkybox implements CustomSkyboxRenderer {

	/**
	 * Order: north, south, east, west, up, down.
	 */
	public static final int FACE_COUNT = 6;

	private static GpuBuffer cubeBuffer;
	private static int indexCount;
	private static GpuSampler sampler;

	private final RenderPipeline pipeline;
	private final Identifier[] faces;

	public EngineTextureSkybox(RenderPipeline pipeline, Identifier[] faces) {
		if (faces == null || faces.length != FACE_COUNT) {
			throw new IllegalArgumentException(
				"A texture skybox needs exactly " + FACE_COUNT
					+ " face textures (north, south, east, west, up, down)");
		}
		this.pipeline = pipeline;
		this.faces = faces.clone();
	}

	/**
	 * The six faces used by the default {@link SkyboxType#TEXTURE} skybox.
	 * Order: north, south, east, west, up, down.
	 */
	public static Identifier[] defaultFaces() {
		return new Identifier[]{
			Common.id("textures/skybox/north.png"),
			Common.id("textures/skybox/south.png"),
			Common.id("textures/skybox/east.png"),
			Common.id("textures/skybox/west.png"),
			Common.id("textures/skybox/up.png"),
			Common.id("textures/skybox/down.png")
		};
	}

	private static void initResources() {
		if (cubeBuffer != null) {
			return;
		}

		//? if >=26.2 {
		/*BufferBuilder bb = new BufferBuilder(
			ByteBufferBuilder.exactlySized(DefaultVertexFormat.POSITION_TEX.getVertexSize() * 24),
			PrimitiveTopology.QUADS,
			DefaultVertexFormat.POSITION_TEX
		);
		*///?} else {
		BufferBuilder bb = new BufferBuilder(
			ByteBufferBuilder.exactlySized(DefaultVertexFormat.POSITION_TEX.getVertexSize() * 24),
			VertexFormat.Mode.QUADS,
			DefaultVertexFormat.POSITION_TEX
		);
		//?}

		float R = 100.0f;
		addFace(bb, -R, -R, -R, R, -R, -R, R, R, -R, -R, R, -R, 0, 0, 1, 1);
		addFace(bb, R, -R, R, -R, -R, R, -R, R, R, R, R, R, 0, 0, 1, 1);
		addFace(bb, R, -R, -R, R, -R, R, R, R, R, R, R, -R, 0, 0, 1, 1);
		addFace(bb, -R, -R, R, -R, -R, -R, -R, R, -R, -R, R, R, 0, 0, 1, 1);
		addFace(bb, -R, R, -R, R, R, -R, R, R, R, -R, R, R, 0, 0, 1, 1);
		addFace(bb, -R, -R, R, R, -R, R, R, -R, -R, -R, -R, -R, 0, 0, 1, 1);

		try (MeshData mesh = bb.buildOrThrow()) {
			indexCount = mesh.drawState().indexCount();
			cubeBuffer = RenderSystem.getDevice().createBuffer(
				() -> "engine_texture_skybox",
				GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST,
				mesh.vertexBuffer()
			);
		}

		sampler = RenderSystem.getSamplerCache().getSampler(
			AddressMode.CLAMP_TO_EDGE,
			AddressMode.CLAMP_TO_EDGE,
			FilterMode.LINEAR,
			FilterMode.LINEAR,
			false
		);
	}

	private static void addFace(BufferBuilder bb, float x1, float y1, float z1,
								float x2, float y2, float z2,
								float x3, float y3, float z3,
								float x4, float y4, float z4,
								float u1, float v1, float u2, float v2) {
		bb.addVertex(x1, y1, z1).setUv(u1, v2);
		bb.addVertex(x2, y2, z2).setUv(u2, v2);
		bb.addVertex(x3, y3, z3).setUv(u2, v1);
		bb.addVertex(x4, y4, z4).setUv(u1, v1);
	}

	@Override
	public boolean renderSky(LevelRenderState levelRenderState, SkyRenderState skyRenderState,
							 Matrix4fc modelViewMatrix, Runnable setupFog) {
		initResources();
		setupFog.run();

		//? if >=26.2 {
		/*var seq = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
		 *///?} else {
		var seq = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
		//?}
		GpuBuffer indices = seq.getBuffer(indexCount);
		//? if >=26.2 {
		/*var target = Minecraft.getInstance().gameRenderer.mainRenderTarget();
		 *///?} else {
		var target = Minecraft.getInstance().getMainRenderTarget();
		//?}

		GpuBufferSlice transform = RenderSystem.getDynamicUniforms()
			.writeTransform(new Matrix4f(modelViewMatrix), new Vector4f(1, 1, 1, 1),
				new Vector3f(), new Matrix4f());

		//? if >=26.2 {
		/*Optional<Vector4fc> clearColor = Optional.empty();
		 *///?} else {
		OptionalInt clearColor = OptionalInt.empty();
		//?}

		for (int face = 0; face < FACE_COUNT; face++) {
			AbstractTexture tex = Minecraft.getInstance().getTextureManager().getTexture(this.faces[face]);
			try (var pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
				() -> "engine_texture_skybox_face",
				target.getColorTextureView(),
				clearColor,
				target.getDepthTextureView(),
				OptionalDouble.empty())) {
				pass.setPipeline(pipeline);
				RenderSystem.bindDefaultUniforms(pass);
				pass.setUniform("DynamicTransforms", transform);
				pass.bindTexture("Sampler0", tex.getTextureView(), sampler);
				//? if >=26.2 {
				/*pass.setVertexBuffer(0, cubeBuffer.slice());
				 *///?} else {
				pass.setVertexBuffer(0, cubeBuffer);
				//?}
				pass.setIndexBuffer(indices, seq.type());
				//? if >=26.2 {
				/*pass.drawIndexed(6, 1, face * 6, 0, 0);
				 *///?} else {
				pass.drawIndexed(0, face * 6, 6, 1);
				//?}
			}
		}
		return true;
	}
}