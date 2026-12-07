package com.hp.saphyrareborn.highlight;

import com.hp.saphyrareborn.MokelsBossfightSaphyraMod;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.List;
import java.util.OptionalDouble;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = MokelsBossfightSaphyraMod.MODID, value = Dist.CLIENT)
public final class StoryHighlightRenderer {
    private static final double MAX_DIST_SQR = 64.0 * 64.0;
    private static final float FILL_ALPHA = 0.28f;
    private static final float LINE_WIDTH = 4.0f;
    private static final int FULL_BRIGHT = 0x00F000F0;
    private static final float[] GOLD = {1.0f, 0.75f, 0.0f};
    private static final float[] AQUA = {0.1f, 0.9f, 1.0f};
    private static final float[] VIOLET = {0.85f, 0.3f, 1.0f};
    private static final ResourceLocation WHITE = new ResourceLocation("minecraft", "textures/misc/white.png");

    // 使用原版实体发光管线与粒子目标，确保在 Oculus 等光影下正常渲染且可透视显示
    private static final class HighlightTypes extends RenderType {
        private static final RenderType FILL = create("saphyra_story_highlight_fill",
                DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, false, true,
                CompositeState.builder()
                        .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
                        .setTextureState(new TextureStateShard(WHITE, false, false))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setLightmapState(LIGHTMAP)
                        .setOverlayState(OVERLAY)
                        .setDepthTestState(NO_DEPTH_TEST)
                        .setWriteMaskState(COLOR_WRITE)
                        .setOutputState(PARTICLES_TARGET)
                        .createCompositeState(false));

        private static final RenderType LINES = create("saphyra_story_highlight_lines",
                DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES, 256, false, false,
                CompositeState.builder()
                        .setShaderState(RENDERTYPE_LINES_SHADER)
                        .setLineState(new RenderStateShard.LineStateShard(OptionalDouble.of(LINE_WIDTH)))
                        .setLayeringState(VIEW_OFFSET_Z_LAYERING)
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setOutputState(PARTICLES_TARGET)
                        .setWriteMaskState(COLOR_WRITE)
                        .setCullState(NO_CULL)
                        .setDepthTestState(NO_DEPTH_TEST)
                        .createCompositeState(false));

        private HighlightTypes() {
            super("", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, false, false, () -> {}, () -> {});
        }
    }

    private StoryHighlightRenderer() {
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        List<BlockPos> containers = StoryHighlightState.containers();
        List<BlockPos> targets = StoryHighlightState.targets();
        List<BlockPos> locks = KeyLockHighlight.locks();
        if ((containers.isEmpty() && targets.isEmpty() && locks.isEmpty()) || Minecraft.getInstance().level == null) {
            return;
        }
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);

        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        PoseStack.Pose last = pose.last();
        Matrix4f m = last.pose();
        Matrix3f n = last.normal();

        VertexConsumer fill = buffers.getBuffer(HighlightTypes.FILL);
        for (BlockPos p : containers) if (near(p, cam)) fillBox(fill, m, n, p, GOLD);
        for (BlockPos p : targets) if (near(p, cam)) fillBox(fill, m, n, p, AQUA);
        for (BlockPos p : locks) if (near(p, cam)) fillBox(fill, m, n, p, VIOLET);
        buffers.endBatch(HighlightTypes.FILL);

        VertexConsumer lines = buffers.getBuffer(HighlightTypes.LINES);
        for (BlockPos p : containers) if (near(p, cam)) LevelRenderer.renderLineBox(pose, lines, box(p), GOLD[0], GOLD[1], GOLD[2], 1.0f);
        for (BlockPos p : targets) if (near(p, cam)) LevelRenderer.renderLineBox(pose, lines, box(p), AQUA[0], AQUA[1], AQUA[2], 1.0f);
        for (BlockPos p : locks) if (near(p, cam)) LevelRenderer.renderLineBox(pose, lines, box(p), VIOLET[0], VIOLET[1], VIOLET[2], 1.0f);
        buffers.endBatch(HighlightTypes.LINES);

        pose.popPose();
    }

    private static boolean near(BlockPos p, Vec3 cam) {
        return p.distToCenterSqr(cam) <= MAX_DIST_SQR;
    }

    private static AABB box(BlockPos p) {
        return new AABB(p).inflate(0.005);
    }

    private static void fillBox(VertexConsumer b, Matrix4f m, Matrix3f n, BlockPos p, float[] c) {
        AABB a = box(p);
        float x0 = (float) a.minX, y0 = (float) a.minY, z0 = (float) a.minZ;
        float x1 = (float) a.maxX, y1 = (float) a.maxY, z1 = (float) a.maxZ;
        float r = c[0], g = c[1], bl = c[2], al = FILL_ALPHA;
        quad(b, m, n, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, r, g, bl, al);
        quad(b, m, n, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, r, g, bl, al);
        quad(b, m, n, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0, r, g, bl, al);
        quad(b, m, n, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, r, g, bl, al);
        quad(b, m, n, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, r, g, bl, al);
        quad(b, m, n, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1, r, g, bl, al);
    }

    private static void quad(VertexConsumer b, Matrix4f m, Matrix3f n,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz,
                             float r, float g, float bl, float a) {
        b.vertex(m, ax, ay, az).color(r, g, bl, a).uv(0.0f, 0.0f).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL_BRIGHT).normal(n, 0.0f, 1.0f, 0.0f).endVertex();
        b.vertex(m, bx, by, bz).color(r, g, bl, a).uv(1.0f, 0.0f).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL_BRIGHT).normal(n, 0.0f, 1.0f, 0.0f).endVertex();
        b.vertex(m, cx, cy, cz).color(r, g, bl, a).uv(1.0f, 1.0f).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL_BRIGHT).normal(n, 0.0f, 1.0f, 0.0f).endVertex();
        b.vertex(m, dx, dy, dz).color(r, g, bl, a).uv(0.0f, 1.0f).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL_BRIGHT).normal(n, 0.0f, 1.0f, 0.0f).endVertex();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        StoryHighlightState.clear();
    }
}
