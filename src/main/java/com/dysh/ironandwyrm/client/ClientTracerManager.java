package com.dysh.ironandwyrm.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Environment(EnvType.CLIENT)
public final class ClientTracerManager {
    private static final int MAX_TRACERS = 160;
    private static final List<TracerInstance> TRACERS = new ArrayList<>();

    private static final class TracerInstance {
        final double sx, sy, sz, ex, ey, ez;
        final int colorArgb;
        final int maxAge;
        int age = 0;

        TracerInstance(double sx, double sy, double sz, double ex, double ey, double ez, int colorArgb, int maxAge) {
            this.sx = sx; this.sy = sy; this.sz = sz;
            this.ex = ex; this.ey = ey; this.ez = ez;
            this.colorArgb = colorArgb;
            this.maxAge = maxAge;
        }
    }

    private ClientTracerManager() {
    }

    public static void addTracer(double sx, double sy, double sz, double ex, double ey, double ez, int colorArgb, boolean impactBlock) {
        if (!Double.isFinite(sx) || !Double.isFinite(sy) || !Double.isFinite(sz)
            || !Double.isFinite(ex) || !Double.isFinite(ey) || !Double.isFinite(ez)) {
            return;
        }
        synchronized (TRACERS) {
            if (TRACERS.size() >= MAX_TRACERS) {
                TRACERS.remove(0);
            }
            TRACERS.add(new TracerInstance(sx, sy, sz, ex, ey, ez, colorArgb, 5));
        }
        if (impactBlock) {
            MinecraftClient client = MinecraftClient.getInstance();
            client.execute(() -> {
                if (client.world != null) {
                    client.world.addParticle(ParticleTypes.SMOKE, ex, ey, ez, 0, 0.02, 0);
                }
            });
        }
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null) {
                clear();
                return;
            }
            if (client.isPaused()) {
                return;
            }
            synchronized (TRACERS) {
                Iterator<TracerInstance> it = TRACERS.iterator();
                while (it.hasNext()) {
                    TracerInstance t = it.next();
                    t.age++;
                    if (t.age >= t.maxAge) {
                        it.remove();
                    }
                }
            }
        });
        WorldRenderEvents.AFTER_ENTITIES.register(ClientTracerManager::render);
    }

    private static void render(WorldRenderContext context) {
        VertexConsumerProvider consumers = context.consumers();
        MatrixStack matrices = context.matrixStack();
        if (consumers == null || matrices == null) {
            return;
        }
        Vec3d cam = context.camera().getPos();
        VertexConsumer lineBuffer = consumers.getBuffer(RenderLayer.getLines());
        MatrixStack.Entry entry = matrices.peek();
        Matrix4f mat = entry.getPositionMatrix();

        synchronized (TRACERS) {
            for (TracerInstance tracer : TRACERS) {
                float alpha = Math.max(0.0f, 1.0f - ((tracer.age + context.tickDelta()) / (float) tracer.maxAge));
                float r = ((tracer.colorArgb >> 16) & 0xFF) / 255.0f;
                float g = ((tracer.colorArgb >> 8) & 0xFF) / 255.0f;
                float b = (tracer.colorArgb & 0xFF) / 255.0f;

                float sx = (float) (tracer.sx - cam.x);
                float sy = (float) (tracer.sy - cam.y);
                float sz = (float) (tracer.sz - cam.z);
                float ex = (float) (tracer.ex - cam.x);
                float ey = (float) (tracer.ey - cam.y);
                float ez = (float) (tracer.ez - cam.z);

                float dx = ex - sx;
                float dy = ey - sy;
                float dz = ez - sz;
                float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (!Float.isFinite(len) || len < 0.001f) continue;
                dx /= len; dy /= len; dz /= len;

                lineBuffer.vertex(mat, sx, sy, sz).color(r, g, b, alpha * 0.6f).normal(entry.getNormalMatrix(), dx, dy, dz).next();
                lineBuffer.vertex(mat, ex, ey, ez).color(r, g, b, alpha).normal(entry.getNormalMatrix(), dx, dy, dz).next();
            }
        }
    }

    public static void clear() {
        synchronized (TRACERS) {
            TRACERS.clear();
        }
    }
}
