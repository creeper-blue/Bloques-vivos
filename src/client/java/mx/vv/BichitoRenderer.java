package mx.vv;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/** Bichito estilo lepisma: 4 segmentos de cajas grises, dibujados a mano. */
public class BichitoRenderer extends EntityRenderer<BichitoEntity, BichitoRenderer.State> {
	public static class State extends EntityRenderState {
		public float yaw, time;
	}

	private static final Identifier TEX = Identifier.fromNamespaceAndPath(VV.ID, "textures/entity/bichito.png");
	// z0, z1, ancho, alto
	private static final float[][] SEG = {{0.10f, 0.22f, 0.12f, 0.10f}, {-0.02f, 0.10f, 0.16f, 0.14f}, {-0.14f, -0.02f, 0.12f, 0.11f}, {-0.24f, -0.14f, 0.08f, 0.07f}};

	public BichitoRenderer(EntityRendererProvider.Context c) { super(c); }

	@Override
	public State createRenderState() { return new State(); }

	@Override
	public void extractRenderState(BichitoEntity e, State s, float pt) {
		super.extractRenderState(e, s, pt);
		s.yaw = e.getYRot();
		s.time = e.tickCount + pt;
	}

	@Override
	public void submit(State s, PoseStack ps, SubmitNodeCollector nc, CameraRenderState cam) {
		ps.pushPose();
		ps.rotate(Axis.YP, (float) -Math.toRadians(s.yaw));
		for (int i = 0; i < SEG.length; i++) {
			ps.pushPose();
			ps.translate((float) Math.sin(s.time * 0.6 + i) * 0.015f, 0, 0);
			final float[] g = SEG[i];
			final int light = s.lightCoords;
			nc.submitCustomGeometry(ps, RenderTypes.entityCutoutNoCull(TEX, true), (pose, b) -> box(pose, b, -g[2], 0, g[0], g[2], g[3] * 2, g[1], light));
			ps.popPose();
		}
		ps.popPose();
		super.submit(s, ps, nc, cam);
	}

	private static void box(PoseStack.Pose pose, com.mojang.blaze3d.vertex.VertexConsumer b, float x0, float y0, float z0, float x1, float y1, float z1, int light) {
		float[][] c = {{x0, y0, z0}, {x1, y0, z0}, {x1, y1, z0}, {x0, y1, z0}, {x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}, {x0, y1, z1}};
		int[][] f = {{0, 1, 2, 3}, {5, 4, 7, 6}, {4, 0, 3, 7}, {1, 5, 6, 2}, {3, 2, 6, 7}, {4, 5, 1, 0}};
		float[][] n = {{0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}, {0, 1, 0}, {0, -1, 0}};
		for (int q = 0; q < 6; q++) {
			for (int i = 0; i < 4; i++) {
				float[] v = c[f[q][i]];
				b.addVertex(pose, v[0], v[1], v[2]).setColor(-1).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY)
						.setLight(light).setNormal(pose, n[q][0], n[q][1], n[q][2]);
			}
		}
	}
}
