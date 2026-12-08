package com.hp.saphyrareborn.procedures;

import com.hp.saphyrareborn.MokelsBossfightSaphyraMod;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

/** 剧情台词按同维度范围发送，避免多人服全服刷屏。 */
public final class StoryDialog {
    /** NPC 对话、钥匙与门扉交互默认可见半径。 */
    public static final double DIALOG_RADIUS = 32.0;
    /** Boss 战演出与支线召唤台词默认可见半径。 */
    public static final double BOSS_RADIUS = 64.0;

    private StoryDialog() {}

    /** 向同维度指定坐标半径内的所有玩家发送消息。 */
    public static void sayNear(LevelAccessor world, double x, double y, double z, double radius, Component message) {
        if (world == null || world.isClientSide() || !(world instanceof ServerLevel serverLevel)) {
            return;
        }
        double maxDistSq = radius * radius;
        for (ServerPlayer player : serverLevel.players()) {
            if (player.distanceToSqr(x, y, z) <= maxDistSq) {
                player.sendSystemMessage(message);
            }
        }
    }

    public static void sayNear(LevelAccessor world, double x, double y, double z, Component message) {
        sayNear(world, x, y, z, DIALOG_RADIUS, message);
    }

    public static void sayNear(LevelAccessor world, Entity anchor, double radius, Component message) {
        if (anchor == null) {
            return;
        }
        sayNear(world, anchor.getX(), anchor.getY(), anchor.getZ(), radius, message);
    }

    public static void sayNear(LevelAccessor world, Entity anchor, Component message) {
        sayNear(world, anchor, DIALOG_RADIUS, message);
    }

    public static void sayKey(LevelAccessor world, double x, double y, double z, double radius, String key) {
        sayNear(world, x, y, z, radius, Component.translatable("text.saphyra_reborn.story." + key));
    }

    /** lines 为 {延迟tick, 台词键} 交替，延迟从上一句开始累计，返回总时长。 */
    public static int sequenceNear(LevelAccessor world, double x, double y, double z, double radius, Object... lines) {
        int t = 0;
        for (int i = 0; i < lines.length; i += 2) {
            t += (Integer) lines[i];
            String key = (String) lines[i + 1];
            MokelsBossfightSaphyraMod.queueServerWork(t, () -> sayKey(world, x, y, z, radius, key));
        }
        return t;
    }

    public static int sequenceNear(LevelAccessor world, Entity anchor, double radius, Object... lines) {
        if (anchor == null) {
            return 0;
        }
        return sequenceNear(world, anchor.getX(), anchor.getY(), anchor.getZ(), radius, lines);
    }
}
