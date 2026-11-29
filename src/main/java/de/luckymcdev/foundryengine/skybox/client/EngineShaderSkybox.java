package de.luckymcdev.foundryengine.skybox.client;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.neoforged.neoforge.client.CustomSkyboxRenderer;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;

//? if >=26.2 {
/*import org.joml.Vector4fc;
import com.mojang.blaze3d.PrimitiveTopology;
*///?} else {
import com.mojang.blaze3d.vertex.VertexFormat;
 //?}

public class EngineShaderSkybox implements CustomSkyboxRenderer {
	private static GpuBuffer cubeBuffer;
	private static int indexCount;
	private final RenderPipeline pipeline;

	public EngineShaderSkybox(RenderPipeline pipeline) {
		this.pipeline = pipeline;
	}

	private static void initResources() {
		if (cubeBuffer != null) {
			return;
		}

		//? if >=26.2 {
		/*BufferBuilder bb = new BufferBuilder(
			ByteBufferBuilder.exactlySized(DefaultVertexFormat.POSITION.getVertexSize() * 24),
			PrimitiveTopology.QUADS,
			DefaultVertexFormat.POSITION
		);
		*///?} else {
		BufferBuilder bb = new BufferBuilder(
			ByteBufferBuilder.exactlySized(DefaultVertexFormat.POSITION.getVertexSize() * 24),
			VertexFormat.Mode.QUADS,
			DefaultVertexFormat.POSITION
		);
		//?}

		float R = 100.0f;
		addFace(bb, -R, -R, -R, R, -R, -R, R, R, -R, -R, R, -R);
		addFace(bb, R, -R, R, -R, -R, R, -R, R, R, R, R, R);
		addFace(bb, R, -R, -R, R, -R, R, R, R, R, R, R, -R);
		addFace(bb, -R, -R, R, -R, -R, -R, -R, R, -R, -R, R, R);
		addFace(bb, -R, R, -R, R, R, -R, R, R, R, -R, R, R);
		addFace(bb, -R, -R, R, R, -R, R, R, -R, -R, -R, -R, -R);

		try (MeshData mesh = bb.buildOrThrow()) {
			indexCount = mesh.drawState().indexCount();
			cubeBuffer = RenderSystem.getDevice().createBuffer(
				() -> "engine_shader_skybox",
				GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST,
				mesh.vertexBuffer()
			);
		}
	}

	private static void addFace(BufferBuilder bb, float x1, float y1, float z1,
								float x2, float y2, float z2,
								float x3, float y3, float z3,
								float x4, float y4, float z4) {
		bb.addVertex(x1, y1, z1);
		bb.addVertex(x2, y2, z2);
		bb.addVertex(x3, y3, z3);
		bb.addVertex(x4, y4, z4);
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

		float gameTime = levelRenderState.gameTime;
		GpuBufferSlice transform = RenderSystem.getDynamicUniforms()
			.writeTransform(new Matrix4f(modelViewMatrix), new Vector4f(1, 1, 1, 1),
				new Vector3f(gameTime, 0, 0), new Matrix4f());

		//? if >=26.2 {
		/*Optional<Vector4fc> clearColor = Optional.empty();
		 *///?} else {
		OptionalInt clearColor = OptionalInt.empty();
		//?}

		try (var pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
			() -> "engine_shader_skybox",
			target.getColorTextureView(),
			clearColor,
			target.getDepthTextureView(),
			OptionalDouble.empty())) {
			pass.setPipeline(pipeline);
			RenderSystem.bindDefaultUniforms(pass);
			pass.setUniform("DynamicTransforms", transform);
			//? if >=26.2 {
			/*pass.setVertexBuffer(0, cubeBuffer.slice());
			 *///?} else {
			pass.setVertexBuffer(0, cubeBuffer);
			//?}
			pass.setIndexBuffer(indices, seq.type());
			//? if >=26.2 {
			/*pass.drawIndexed(indexCount, 1, 0, 0, 0);
			 *///?} else {
			pass.drawIndexed(0, 0, indexCount, 1);
			//?}
		}
		return true;
	}
}