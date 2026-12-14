package com.example;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.TrappedChestBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * BlockESP + меню настроек.
 * Команды в чате:  .blockesp on | .blockesp off | .gui
 * Маппинги Mojang (если в build.gradle yarn, замените на loom.officialMojangMappings()).
 */
public class ExampleModClient implements ClientModInitializer {
    private static volatile List<Target> targets = new ArrayList<>();
    private static volatile boolean openGui = false;

    private record Target(BlockPos pos, int color) {}

    @Override
    public void onInitializeClient() {
        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            String m = message.trim().toLowerCase();
            if (m.equals(".gui") || m.equals(".blockesp gui")) {
                openGui = true;
                return false;
            }
            if (!m.startsWith(".blockesp")) return true;

            if (m.equals(".blockesp on")) EspConfig.enabled = true;
            else if (m.equals(".blockesp off")) EspConfig.enabled = false;
            else {
                say("Команды: .blockesp on / .blockesp off / .gui");
                return false;
            }
            say("BlockESP: " + (EspConfig.enabled ? "ВКЛ" : "ВЫКЛ"));
            return false;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Меню открываем на следующем тике, когда чат уже закрылся
            if (openGui) {
                openGui = false;
                client.setScreen(new EspScreen());
            }

            if (!EspConfig.enabled || client.level == null || client.player == null) {
                targets = new ArrayList<>();
                return;
            }
            if (client.level.getGameTime() % 20 != 0) return;
            targets = scan(client.level, client.player.blockPosition());
        });

        WorldRenderEvents.BEFORE_TRANSLUCENT.register(ExampleModClient::render);
    }

    private static void say(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.displayClientMessage(Component.literal(text), false);
    }

    private static List<Target> scan(ClientLevel level, BlockPos center) {
        List<Target> out = new ArrayList<>();
        int range = EspConfig.RANGES[EspConfig.rangeIndex];
        int chunkRadius = range / 16 + 1;
        int pcx = center.getX() >> 4;
        int pcz = center.getZ() >> 4;
        long maxDistSq = (long) range * range;

        for (int cx = pcx - chunkRadius; cx <= pcx + chunkRadius; cx++) {
            for (int cz = pcz - chunkRadius; cz <= pcz + chunkRadius; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunk(cx, cz, ChunkStatus.FULL, false);
                if (chunk == null) continue;

                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    int type = typeOf(be);
                    if (type < 0 || !EspConfig.typeEnabled[type]) continue;
                    BlockPos p = be.getBlockPos();
                    if (p.distSqr(center) > maxDistSq) continue;
                    out.add(new Target(p, colorOf(type)));
                }
            }
        }
        return out;
    }

    // 0 сундук, 1 ловушка, 2 эндер-сундук, 3 шалкер, 4 бочка, -1 не нужен
    private static int typeOf(BlockEntity be) {
        if (be instanceof TrappedChestBlockEntity) return 1;
        if (be instanceof ChestBlockEntity) return 0;
        if (be instanceof EnderChestBlockEntity) return 2;
        if (be instanceof ShulkerBoxBlockEntity) return 3;
        if (be instanceof BarrelBlockEntity) return 4;
        return -1;
    }

    private static int colorOf(int type) {
        float[] c = EspConfig.COLORS[EspConfig.typeColor[type]];
        return ARGB.colorFromFloat(EspConfig.OPACITIES[EspConfig.opacityIndex], c[0], c[1], c[2]);
    }

    private static void render(WorldRenderContext context) {
        if (!EspConfig.enabled) return;
        List<Target> list = targets;
        if (list.isEmpty()) return;

        Vec3 cam = context.worldState().cameraRenderState.pos;
        PoseStack matrices = context.matrices();
        matrices.pushPose();
        matrices.translate(-cam.x, -cam.y, -cam.z);

        // Если ящики не видно сквозь стены, напишите мне: заменю этот слой отрисовки.
        VertexConsumer vc = context.consumers().getBuffer(RenderTypes.debugFilledBox());
        for (Target t : list) {
            drawFilledBox(matrices, vc, new AABB(t.pos()), t.color());
        }

        matrices.popPose();
    }

    private static void drawFilledBox(PoseStack matrices, VertexConsumer vc, AABB box, int color) {
        Matrix4f m = matrices.last().pose();
        float x0 = (float) box.minX, y0 = (float) box.minY, z0 = (float) box.minZ;
        float x1 = (float) box.maxX, y1 = (float) box.maxY, z1 = (float) box.maxZ;

        vc.addVertex(m, x0, y0, z0).setColor(color);
        vc.addVertex(m, x1, y0, z0).setColor(color);
        vc.addVertex(m, x1, y1, z0).setColor(color);
        vc.addVertex(m, x0, y1, z0).setColor(color);

        vc.addVertex(m, x1, y0, z1).setColor(color);
        vc.addVertex(m, x0, y0, z1).setColor(color);
        vc.addVertex(m, x0, y1, z1).setColor(color);
        vc.addVertex(m, x1, y1, z1).setColor(color);

        vc.addVertex(m, x0, y0, z1).setColor(color);
        vc.addVertex(m, x0, y0, z0).setColor(color);
        vc.addVertex(m, x0, y1, z0).setColor(color);
        vc.addVertex(m, x0, y1, z1).setColor(color);

        vc.addVertex(m, x1, y0, z0).setColor(color);
        vc.addVertex(m, x1, y0, z1).setColor(color);
        vc.addVertex(m, x1, y1, z1).setColor(color);
        vc.addVertex(m, x1, y1, z0).setColor(color);

        vc.addVertex(m, x0, y1, z0).setColor(color);
        vc.addVertex(m, x1, y1, z0).setColor(color);
        vc.addVertex(m, x1, y1, z1).setColor(color);
        vc.addVertex(m, x0, y1, z1).setColor(color);

        vc.addVertex(m, x0, y0, z1).setColor(color);
        vc.addVertex(m, x1, y0, z1).setColor(color);
        vc.addVertex(m, x1, y0, z0).setColor(color);
        vc.addVertex(m, x0, y0, z0).setColor(color);
    }
}
