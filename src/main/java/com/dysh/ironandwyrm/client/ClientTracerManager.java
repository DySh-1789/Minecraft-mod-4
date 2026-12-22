package com.dysh.ironandwyrm.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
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

/**
 * Purely client-side visual tracer line renderer for hitscan weapons and auto-turrets.
 * Keeps zero bullet entities on the server!
 */
@Environment(EnvType.CLIENT)
public final class ClientTracerManager {
    private static final int MAX_TRACERS = 160;
    private static final List<TracerInstance> TRACERS = new ArrayList<>();

    private static final class TracerInstance {
        final Vec3d start;
        final Vec3d end;
        final int colorArgb;
        int age = 0;
        final int maxAge;

        TracerInstance(Vec3d start, Vec3d end, int colorArgb, int maxAge) {
            this.start = start;
            this.end = end;
            this.colorArgb = colorArgb;
            this.maxAge = maxAge;
        }
    }

    private ClientTracerManager() {
    }

    public static void addTracer(double sx, double sy, double sz, double ex, double ey, double ez, int colorArgb, boolean impactBlock) {
        synchronized (TRACERS) {
            if (TRACERS.size() >= MAX_TRACERS) {
                TRACERS.remove(0);
            }
            TRACERS.add(new TracerInstance(new Vec3d(sx, sy, sz), new Vec3d(ex, ey, ez), colorArgb, 5));
        }
        if (impactBlock) {
            net.minecraft.client.MinecraftClient client = net.minecraft.client.MinecraftClient.getInstance();
            if (client.world != null) {
                client.world.addParticle(ParticleTypes.SMOKE, ex, ey, ez, 0, 0.02, 0);
            }
        }
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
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
        List<TracerInstance> snapshot;
        synchronized (TRACERS) {
            if (TRACERS.isEmpty()) {
                return;
            }
            snapshot = new ArrayList<>(TRACERS);
        }

        VertexConsumerProvider consumers = context.consumers();
        MatrixStack matrices = context.matrixStack();
        if (consumers == null || matrices == null) {
            return;
        }
        Vec3d cam = context.camera().getPos();
        VertexConsumer lineBuffer = consumers.getBuffer(RenderLayer.getLines());
        Matrix4f mat = matrices.peek().getPositionMatrix();

        for (TracerInstance tracer : snapshot) {
            float alpha = Math.max(0.0f, 1.0f - (tracer.age / (float) tracer.maxAge));
            float r = ((tracer.colorArgb >> 16) & 0xFF) / 255.0f;
            float g = ((tracer.colorArgb >> 8) & 0xFF) / 255.0f;
            float b = (tracer.colorArgb & 0xFF) / 255.0f;

            float sx = (float) (tracer.start.x - cam.x);
            float sy = (float) (tracer.start.y - cam.y);
            float sz = (float) (tracer.start.z - cam.z);
            float ex = (float) (tracer.end.x - cam.x);
            float ey = (float) (tracer.end.y - cam.y);
            float ez = (float) (tracer.end.z - cam.z);

            float dx = ex - sx;
            float dy = ey - sy;
            float dz = ez - sz;
            float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len < 0.001f) continue;
            dx /= len; dy /= len; dz /= len;

            lineBuffer.vertex(mat, sx, sy, sz).color(r, g, b, alpha * 0.6f).normal(dx, dy, dz).next();
            lineBuffer.vertex(mat, ex, ey, ez).color(r, g, b, alpha).normal(dx, dy, dz).next();
        }
    }

    public static void clear() {
        synchronized (TRACERS) {
            TRACERS.clear();
        }
    }
}
