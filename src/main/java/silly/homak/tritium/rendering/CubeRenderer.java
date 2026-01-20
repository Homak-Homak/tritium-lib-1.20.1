package silly.homak.tritium.rendering;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * Licensed MIT, free to use with attribution to the author (Homak)
 *
 * <p>This class provides a renderer for 3D cubes in the world.</p>
 *
 * <p><b>Usage:</b> Call {@link #scheduleClient} to queue a cube for rendering.</p>
 *
 * <ul>
 *   <li><b>pos:</b> Position of the cube in world space (Vec3d)</li>
 *   <li><b>texture:</b> The texture of the cube, in the format of "namespace", "path/to/texture.png"</li>
 * </ul>
 *
 * @author Homak
 */
public final class CubeRenderer {

    private static final List<Cube> queuedCubes = new ArrayList<>();
    private static final List<CubeFrameTimed> queuedFrameCubes = new ArrayList<>();
    private static final List<Cube> cubesToRemove = new ArrayList<>();
    private static final List<CubeFrameTimed> frameCubesToRemove = new ArrayList<>();
    private static int tickCounter = 0;
    private static float partialTicks = 0f;
    private static int frameCounter = 0;

    private static final Identifier CUBE_PACKET_ID = new Identifier("tritium", "cube_render");

    static {
        init();
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            clientTick();
        });
    }

    /**
     * Schedule a cube to be rendered on the server and sent to all clients.
     * Call this from server-side code.
     */
    public static void scheduleCommon(ServerWorld world, Vec3d pos, float width, float height, float depth,
                                      Vec3d rotation, float scale, Identifier texture,
                                      int duration, boolean fade, int fadeStart,
                                      boolean scaleUp, int scaleStart, float scaleFactor,
                                      float alpha) {

        PacketByteBuf buf = PacketByteBufs.create();

        buf.writeDouble(pos.x);
        buf.writeDouble(pos.y);
        buf.writeDouble(pos.z);

        buf.writeFloat(width);
        buf.writeFloat(height);
        buf.writeFloat(depth);

        buf.writeDouble(rotation.x);
        buf.writeDouble(rotation.y);
        buf.writeDouble(rotation.z);

        buf.writeFloat(scale);
        buf.writeString(texture.toString());

        buf.writeInt(duration);
        buf.writeBoolean(fade);
        buf.writeInt(fadeStart);

        buf.writeBoolean(scaleUp);
        buf.writeInt(scaleStart);
        buf.writeFloat(scaleFactor);

        buf.writeFloat(alpha);

        for (ServerPlayerEntity player : world.getPlayers()) {
            ServerPlayNetworking.send(player, CUBE_PACKET_ID, buf);
        }
    }

    /**
     * Schedule a cube to be rendered only on the client with tick-based timing.
     * Call this from client-side code.
     */
    public static void scheduleClient(Vec3d pos, float width, float height, float depth,
                                      Vec3d rotation, float scale, Identifier texture,
                                      int duration, boolean fade, int fadeStart,
                                      boolean scaleUp, int scaleStart, float scaleFactor,
                                      float alpha) {
        if (duration <= 0) return;
        synchronized (queuedCubes) {
            queuedCubes.add(new Cube(pos, width, height, depth, rotation, scale, texture, duration,
                    fade, fadeStart, scaleUp, scaleStart, scaleFactor, alpha));
        }
    }

    /**
     * Schedule a cube to be rendered only on the client with a high precision timing.
     * This is useful for complex math-driven animations that need frame-accurate timing.
     * 240 Of the timing unit here equals 1 second.
     * Automatically translates the given timing variables to the player's current fps.
     * This means that the cube always runs in 240 fps.
     */
    public static void scheduleClient240Hz(Vec3d pos, float width, float height, float depth,
                                           Vec3d rotation, float scale, Identifier texture,
                                           int duration, boolean fade, int fadeStart,
                                           boolean scaleUp, int scaleStart, float scaleFactor,
                                           float baseAlpha) {

        int currentFPS = MinecraftClient.getInstance().getCurrentFps();
        if (duration == 1) {
            int durationA = 1;
            int fadeStartA = Math.round(fadeStart * (currentFPS / 240f));
            int scaleStartA = Math.round(scaleStart * (currentFPS / 240f));

            scheduleClientFrames(pos, width, height, depth,
                    rotation, scale, texture,
                    durationA, fade, fadeStartA,
                    scaleUp, scaleStartA, scaleFactor,
                    baseAlpha);
        }
        else {
            int durationA = Math.max(1, Math.round(duration * (currentFPS / 240f)));
            int fadeStartA = Math.round(fadeStart * (currentFPS / 240f));
            int scaleStartA = Math.round(scaleStart * (currentFPS / 240f));

            scheduleClientFrames(pos, width, height, depth,
                    rotation, scale, texture,
                    durationA, fade, fadeStartA,
                    scaleUp, scaleStartA, scaleFactor,
                    baseAlpha);
        }
    }

    private static void scheduleClientFrames(Vec3d pos, float width, float height, float depth,
                                             Vec3d rotation, float scale, Identifier texture,
                                             int durationFrames, boolean fade, int fadeStartFrame,
                                             boolean scaleUp, int scaleStartFrame, float scaleFactor,
                                             float baseAlpha) {
        if (durationFrames <= 0) return;
        synchronized (queuedFrameCubes) {
            queuedFrameCubes.add(new CubeFrameTimed(
                    pos, width, height, depth, rotation, scale, texture, durationFrames,
                    fade, fadeStartFrame, scaleUp, scaleStartFrame, scaleFactor, baseAlpha,
                    frameCounter
            ));
        }
    }

    private static void clientTick() {
        synchronized (queuedCubes) {
            if (!queuedCubes.isEmpty()) {
                tickCounter++;
                cubesToRemove.clear();
                for (Cube cube : queuedCubes) {
                    if (!MinecraftClient.getInstance().isPaused() || !MinecraftClient.getInstance().isInSingleplayer()) {
                        cube.prevDuration = cube.duration;
                        cube.duration--;
                    }
                    if (cube.duration <= 0) {
                        cubesToRemove.add(cube);
                    }
                }
                queuedCubes.removeAll(cubesToRemove);
            }
        }

        synchronized (queuedFrameCubes) {
            if (!queuedFrameCubes.isEmpty()) {
                frameCounter++;

                frameCubesToRemove.clear();
                for (CubeFrameTimed cube : queuedFrameCubes) {
                    int framesLived = frameCounter - cube.startFrame;

                    if (framesLived >= cube.durationFrames) {
                        frameCubesToRemove.add(cube);
                    }
                }
                queuedFrameCubes.removeAll(frameCubesToRemove);
            } else {
                frameCounter = 0;
            }
        }
    }

    private static void init() {
        ClientPlayNetworking.registerGlobalReceiver(CUBE_PACKET_ID,
                (client, handler, buf, responseSender) -> {

                    double x = buf.readDouble();
                    double y = buf.readDouble();
                    double z = buf.readDouble();
                    Vec3d pos = new Vec3d(x, y, z);

                    float width = buf.readFloat();
                    float height = buf.readFloat();
                    float depth = buf.readFloat();

                    double rotX = buf.readDouble();
                    double rotY = buf.readDouble();
                    double rotZ = buf.readDouble();
                    Vec3d rotation = new Vec3d(rotX, rotY, rotZ);

                    float scale = buf.readFloat();
                    String textureStr = buf.readString();
                    Identifier texture = new Identifier(textureStr);

                    int duration = buf.readInt();
                    boolean fade = buf.readBoolean();
                    int fadeStart = buf.readInt();

                    boolean scaleUp = buf.readBoolean();
                    int scaleStart = buf.readInt();
                    float scaleFactor = buf.readFloat();

                    float alpha = buf.readFloat();

                    client.execute(() -> {
                        scheduleClient(pos, width, height, depth, rotation, scale, texture,
                                duration, fade, fadeStart, scaleUp, scaleStart, scaleFactor, alpha);
                    });
                }
        );

        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> {
            synchronized (queuedCubes) {
                MatrixStack matrices = context.matrixStack();
                Vec3d camPos = context.camera().getPos();

                if (!queuedCubes.isEmpty()) {
                    partialTicks = context.tickDelta();

                    List<Cube> sortedCubes = new ArrayList<>(queuedCubes);
                    sortedCubes.sort((a, b) -> {
                        double distA = a.position.squaredDistanceTo(camPos);
                        double distB = b.position.squaredDistanceTo(camPos);
                        return Double.compare(distB, distA);
                    });

                    RenderSystem.disableCull();
                    RenderSystem.enableBlend();
                    RenderSystem.defaultBlendFunc();
                    RenderSystem.enableDepthTest();
                    RenderSystem.depthMask(false);

                    RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);

                    for (Cube cube : sortedCubes) {
                        renderCube(matrices, camPos, cube, partialTicks);
                    }

                    RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
                    RenderSystem.depthMask(true);
                    RenderSystem.enableCull();
                    RenderSystem.disableBlend();
                }
            }

            synchronized (queuedFrameCubes) {
                if (!queuedFrameCubes.isEmpty()) {
                    MatrixStack matrices = context.matrixStack();
                    Vec3d camPos = context.camera().getPos();
                    partialTicks = context.tickDelta();

                    List<CubeFrameTimed> sortedFrameCubes = new ArrayList<>(queuedFrameCubes);
                    sortedFrameCubes.sort((a, b) -> {
                        double distA = a.position.squaredDistanceTo(camPos);
                        double distB = b.position.squaredDistanceTo(camPos);
                        return Double.compare(distB, distA);
                    });

                    RenderSystem.disableCull();
                    RenderSystem.enableBlend();
                    RenderSystem.defaultBlendFunc();
                    RenderSystem.enableDepthTest();
                    RenderSystem.depthMask(false);

                    RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);

                    for (CubeFrameTimed cube : sortedFrameCubes) {
                        renderCubeFrameTimed(matrices, camPos, cube);
                    }

                    RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
                    RenderSystem.depthMask(true);
                    RenderSystem.enableCull();
                    RenderSystem.disableBlend();
                }
            }
        });
    }

    private static void renderCube(MatrixStack matrices, Vec3d camPos, Cube cube, float partialTicks) {
        float interpolatedDuration = cube.prevDuration + (cube.duration - cube.prevDuration) * partialTicks;
        float interpolatedTicksLived = cube.maxDuration - interpolatedDuration;

        float alpha = cube.baseAlpha;
        if (cube.fade) {
            if (interpolatedTicksLived >= cube.fadeStart) {
                int fadeTicks = cube.maxDuration - cube.fadeStart;
                float remainingDuration = Math.max(0, interpolatedDuration - cube.fadeStart);
                alpha = cube.baseAlpha * (remainingDuration / fadeTicks);
                if (alpha < 0f) alpha = 0f;
            }
        }

        float scale = cube.scale;
        if (cube.scaleUp) {
            if (interpolatedTicksLived >= cube.scaleStart) {
                float t = (interpolatedTicksLived - cube.scaleStart) / (cube.maxDuration - cube.scaleStart);
                if (t > 1f) t = 1f;
                scale = cube.scale * (1f + (cube.scaleFactor - 1f) * t * t);
            }
        }

        RenderSystem.setShaderTexture(0, cube.texture);
        RenderSystem.setShaderColor(1f, 1f, 1f, alpha);

        matrices.push();
        matrices.translate(cube.position.x - camPos.x, cube.position.y - camPos.y, cube.position.z - camPos.z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float) cube.rotation.y));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((float) cube.rotation.x));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) cube.rotation.z));

        matrices.scale(scale, scale, scale);

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        float hw = cube.width / 2f;
        float hh = cube.height / 2f;
        float hd = cube.depth / 2f;
        int r = 255, g = 255, b = 255;
        int a = (int) (alpha * 255);

        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        // Front face
        buffer.vertex(matrix, -hw, -hh, -hd).texture(0f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, -hh, -hd).texture(1f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, hh, -hd).texture(1f, 0f).color(r, g, b, a).next();
        buffer.vertex(matrix, -hw, hh, -hd).texture(0f, 0f).color(r, g, b, a).next();

        // Back face
        buffer.vertex(matrix, -hw, -hh, hd).texture(1f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, -hw, hh, hd).texture(1f, 0f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, hh, hd).texture(0f, 0f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, -hh, hd).texture(0f, 1f).color(r, g, b, a).next();

        // Top face
        buffer.vertex(matrix, -hw, hh, -hd).texture(0f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, hh, -hd).texture(1f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, hh, hd).texture(1f, 0f).color(r, g, b, a).next();
        buffer.vertex(matrix, -hw, hh, hd).texture(0f, 0f).color(r, g, b, a).next();

        // Bottom face
        buffer.vertex(matrix, -hw, -hh, -hd).texture(0f, 0f).color(r, g, b, a).next();
        buffer.vertex(matrix, -hw, -hh, hd).texture(0f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, -hh, hd).texture(1f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, -hh, -hd).texture(1f, 0f).color(r, g, b, a).next();

        // Right face
        buffer.vertex(matrix, hw, -hh, -hd).texture(0f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, -hh, hd).texture(1f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, hh, hd).texture(1f, 0f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, hh, -hd).texture(0f, 0f).color(r, g, b, a).next();

        // Left face
        buffer.vertex(matrix, -hw, -hh, -hd).texture(1f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, -hw, hh, -hd).texture(1f, 0f).color(r, g, b, a).next();
        buffer.vertex(matrix, -hw, hh, hd).texture(0f, 0f).color(r, g, b, a).next();
        buffer.vertex(matrix, -hw, -hh, hd).texture(0f, 1f).color(r, g, b, a).next();

        Tessellator.getInstance().draw();
        matrices.pop();
    }

    private static void renderCubeFrameTimed(MatrixStack matrices, Vec3d camPos, CubeFrameTimed cube) {
        int framesLived = frameCounter - cube.startFrame;
        float interpolatedFramesLived = framesLived + partialTicks;

        float progress = interpolatedFramesLived / cube.durationFrames;
        if (progress > 1f) progress = 1f;

        // Calculate alpha with fade
        float alpha = cube.baseAlpha;
        if (cube.fade) {
            float fadeStartProgress = (float) cube.fadeStartFrame / cube.durationFrames;
            if (progress >= fadeStartProgress) {
                float fadeRange = 1f - fadeStartProgress;
                float fadeProgress = (progress - fadeStartProgress) / fadeRange;
                alpha = cube.baseAlpha * (1f - fadeProgress);
                if (alpha < 0f) alpha = 0f;
            }
        }

        // Calculate scale with scale up
        float scale = cube.scale;
        if (cube.scaleUp) {
            float scaleStartProgress = (float) cube.scaleStartFrame / cube.durationFrames;
            if (progress >= scaleStartProgress) {
                float scaleRange = 1f - scaleStartProgress;
                float scaleProgress = (progress - scaleStartProgress) / scaleRange;
                // Quadratic easing
                scale = cube.scale * (1f + (cube.scaleFactor - 1f) * scaleProgress * scaleProgress);
            }
        }

        RenderSystem.setShaderTexture(0, cube.texture);
        RenderSystem.setShaderColor(1f, 1f, 1f, alpha);

        matrices.push();
        matrices.translate(cube.position.x - camPos.x, cube.position.y - camPos.y, cube.position.z - camPos.z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float) cube.rotation.y));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((float) cube.rotation.x));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) cube.rotation.z));

        matrices.scale(scale, scale, scale);

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        float hw = cube.width / 2f;
        float hh = cube.height / 2f;
        float hd = cube.depth / 2f;
        int r = 255, g = 255, b = 255;
        int a = (int) (alpha * 255);

        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        // Front face
        buffer.vertex(matrix, -hw, -hh, -hd).texture(0f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, -hh, -hd).texture(1f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, hh, -hd).texture(1f, 0f).color(r, g, b, a).next();
        buffer.vertex(matrix, -hw, hh, -hd).texture(0f, 0f).color(r, g, b, a).next();

        // Back face
        buffer.vertex(matrix, -hw, -hh, hd).texture(1f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, -hw, hh, hd).texture(1f, 0f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, hh, hd).texture(0f, 0f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, -hh, hd).texture(0f, 1f).color(r, g, b, a).next();

        // Top face
        buffer.vertex(matrix, -hw, hh, -hd).texture(0f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, hh, -hd).texture(1f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, hh, hd).texture(1f, 0f).color(r, g, b, a).next();
        buffer.vertex(matrix, -hw, hh, hd).texture(0f, 0f).color(r, g, b, a).next();

        // Bottom face
        buffer.vertex(matrix, -hw, -hh, -hd).texture(0f, 0f).color(r, g, b, a).next();
        buffer.vertex(matrix, -hw, -hh, hd).texture(0f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, -hh, hd).texture(1f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, -hh, -hd).texture(1f, 0f).color(r, g, b, a).next();

        // Right face
        buffer.vertex(matrix, hw, -hh, -hd).texture(0f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, -hh, hd).texture(1f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, hh, hd).texture(1f, 0f).color(r, g, b, a).next();
        buffer.vertex(matrix, hw, hh, -hd).texture(0f, 0f).color(r, g, b, a).next();

        // Left face
        buffer.vertex(matrix, -hw, -hh, -hd).texture(1f, 1f).color(r, g, b, a).next();
        buffer.vertex(matrix, -hw, hh, -hd).texture(1f, 0f).color(r, g, b, a).next();
        buffer.vertex(matrix, -hw, hh, hd).texture(0f, 0f).color(r, g, b, a).next();
        buffer.vertex(matrix, -hw, -hh, hd).texture(0f, 1f).color(r, g, b, a).next();

        Tessellator.getInstance().draw();
        matrices.pop();
    }

    private static class Cube {
        Vec3d position;
        float width, height, depth;
        Vec3d rotation;
        float scale;
        Identifier texture;
        int duration, maxDuration;
        int prevDuration; // For interpolation
        boolean fade;
        int fadeStart;
        boolean scaleUp;
        int scaleStart;
        float scaleFactor;
        float baseAlpha;

        Cube(Vec3d pos, float w, float h, float d, Vec3d rot, float s, Identifier tex,
             int duration, boolean fade, int fadeStart,
             boolean scaleUp, int scaleStart, float scaleFactor, float baseAlpha) {
            this.position = pos;
            this.width = w;
            this.height = h;
            this.depth = d;
            this.rotation = rot;
            this.scale = s;
            this.texture = tex;
            this.duration = duration;
            this.prevDuration = duration;
            this.maxDuration = duration;
            this.fade = fade;
            this.fadeStart = fadeStart;
            this.scaleUp = scaleUp;
            this.scaleStart = scaleStart;
            this.scaleFactor = scaleFactor;
            this.baseAlpha = baseAlpha;
        }
    }

    private static class CubeFrameTimed {
        Vec3d position;
        float width, height, depth;
        Vec3d rotation;
        float scale;
        Identifier texture;
        int durationFrames;
        int startFrame;
        boolean fade;
        int fadeStartFrame;
        boolean scaleUp;
        int scaleStartFrame;
        float scaleFactor;
        float baseAlpha;

        CubeFrameTimed(Vec3d pos, float w, float h, float d, Vec3d rot, float s, Identifier tex,
                       int durationFrames, boolean fade, int fadeStartFrame,
                       boolean scaleUp, int scaleStartFrame, float scaleFactor, float baseAlpha,
                       int startFrame) {
            this.position = pos;
            this.width = w;
            this.height = h;
            this.depth = d;
            this.rotation = rot;
            this.scale = s;
            this.texture = tex;
            this.durationFrames = durationFrames;
            this.startFrame = startFrame;
            this.fade = fade;
            this.fadeStartFrame = fadeStartFrame;
            this.scaleUp = scaleUp;
            this.scaleStartFrame = scaleStartFrame;
            this.scaleFactor = scaleFactor;
            this.baseAlpha = baseAlpha;
        }
    }

    public static void clearAllCubes() {
        synchronized (queuedCubes) {
            queuedCubes.clear();
        }
        synchronized (queuedCubes) {
            queuedCubes.clear();
        }
    }

    public static void clearFrameQuads() {
        synchronized (queuedCubes) {
            queuedCubes.clear();
        }
    }
}