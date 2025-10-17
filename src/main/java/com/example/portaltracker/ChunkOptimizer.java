package com.example.portaltracker;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = "portaltracker", value = Dist.CLIENT)
public class ChunkOptimizer {

    private static final double MAX_VIEW_ANGLE = 85.0;
    private static final double MAX_RENDER_DISTANCE = 128.0;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        Vector3f lookDir = mc.player.getLookAngle().toVector3f();
        BlockPos playerPos = mc.player.blockPosition();

        int radius = 8; // chunks around player to evaluate

        for (int cx = -radius; cx <= radius; cx++) {
            for (int cz = -radius; cz <= radius; cz++) {
                LevelChunk chunk = mc.level.getChunkSource().getChunkNow(
                        (playerPos.getX() >> 4) + cx,
                        (playerPos.getZ() >> 4) + cz
                );
                if (chunk == null) continue;

                double dx = ((chunk.getPos().x << 4) + 8) - playerPos.getX();
                double dz = ((chunk.getPos().z << 4) + 8) - playerPos.getZ();

                Vector3f toChunk = new Vector3f((float) dx, 0, (float) dz).normalize();
                double distance = Math.sqrt(dx * dx + dz * dz);
                double angle = Math.toDegrees(Math.acos(lookDir.dot(toChunk)));

                // (You can't disable chunks client-side; this just simulates "skipping" far chunks.)
                if (angle > MAX_VIEW_ANGLE || distance > MAX_RENDER_DISTANCE) {
                    // pretend to skip rendering these
                }
            }
        }
    }
}
