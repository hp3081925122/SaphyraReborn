package com.hp.saphyrareborn.item;

import com.hp.saphyrareborn.boss.BossConfig;
import com.hp.saphyrareborn.entity.MothbossEntity;
import com.hp.saphyrareborn.entity.NamelessEntity;
import com.hp.saphyrareborn.entity.PuppetOfYivaNemorEntity;
import com.hp.saphyrareborn.entity.WitchbossEntity;
import com.hp.saphyrareborn.procedures.StoryDialog;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Clearable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;

/**
 * 剧情结构原位重置工具：手持任意阶段赤日印记在结构内潜行右键（10 秒内二次确认），
 * 可将当前所在本模组结构还原为初始状态，供多人服其他玩家重新体验主线与 Boss 战。
 */
public final class StructureResetHelper {
    private static final long CONFIRM_WINDOW_TICKS = 200L;

    private static final List<ResetTarget> TARGETS = List.of(
            target("fractured_clock_tower", "fractured_clocktower", "text.saphyra_reborn.story.structure_clocktower"),
            target("the_three_hallowed_towers", "the_three_hallowed_towers", "text.saphyra_reborn.story.structure_towers"),
            target("church_of_the_oath_pus", "church_of_the_oath_pus", "text.saphyra_reborn.story.structure_church"),
            target("observatory", "observatory", "text.saphyra_reborn.story.structure_observatory")
    );

    private static final Map<UUID, PendingConfirm> PENDING = new ConcurrentHashMap<>();
    private static final Map<String, Long> COOLDOWNS = new ConcurrentHashMap<>();

    private StructureResetHelper() {}

    public static void addHint(Consumer<Component> tooltip) {
        tooltip.accept(Component.translatable("text.saphyra_reborn.story.reset_hint").withStyle(ChatFormatting.DARK_GRAY));
    }

    public static InteractionResult tryReset(Level level, Player player) {
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel server)) {
            return InteractionResult.SUCCESS;
        }
        if (!BossConfig.STRUCTURE_RESET_ENABLED.get()) {
            player.sendSystemMessage(Component.translatable("text.saphyra_reborn.story.reset_disabled"));
            return InteractionResult.FAIL;
        }
        if (BossConfig.STRUCTURE_RESET_REQUIRE_OP.get() && !player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            player.sendSystemMessage(Component.translatable("text.saphyra_reborn.story.reset_need_op"));
            return InteractionResult.FAIL;
        }

        FoundStructure found = findAt(server, player.blockPosition());
        if (found == null) {
            player.sendOverlayMessage(Component.translatable("text.saphyra_reborn.story.reset_not_in_structure"));
            return InteractionResult.FAIL;
        }

        BoundingBox box = found.start().getBoundingBox();
        Component name = Component.translatable(found.target().nameKey());
        if (hasActiveBoss(server, box)) {
            player.sendSystemMessage(Component.translatable("text.saphyra_reborn.story.reset_boss_active", name));
            return InteractionResult.FAIL;
        }

        long now = server.getGameTime();
        String key = structureKey(server, found.target(), box);
        int cooldownSec = BossConfig.STRUCTURE_RESET_COOLDOWN_SECONDS.get();
        if (cooldownSec > 0) {
            Long nextAllowed = COOLDOWNS.get(key);
            if (nextAllowed != null && now < nextAllowed) {
                long remain = (nextAllowed - now + 19L) / 20L;
                player.sendSystemMessage(Component.translatable("text.saphyra_reborn.story.reset_cooldown", name, remain));
                return InteractionResult.FAIL;
            }
        }

        PendingConfirm pending = PENDING.get(player.getUUID());
        if (pending == null || !pending.structureKey().equals(key) || now > pending.expireTick()) {
            PENDING.put(player.getUUID(), new PendingConfirm(key, now + CONFIRM_WINDOW_TICKS));
            player.sendSystemMessage(Component.translatable("text.saphyra_reborn.story.reset_confirm", name));
            return InteractionResult.SUCCESS;
        }

        PENDING.remove(player.getUUID());
        if (cooldownSec > 0) {
            COOLDOWNS.put(key, now + cooldownSec * 20L);
        }

        boolean ok = resetInPlace(server, found.target(), found.start());
        if (!ok) {
            player.sendSystemMessage(Component.translatable("text.saphyra_reborn.story.reset_failed", name));
            return InteractionResult.FAIL;
        }

        server.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8f, 1.15f);
        StoryDialog.sayNear(server, player, StoryDialog.BOSS_RADIUS,
                Component.translatable("text.saphyra_reborn.story.reset_done", name));
        return InteractionResult.SUCCESS;
    }

    private static FoundStructure findAt(ServerLevel server, BlockPos pos) {
        var registry = server.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        for (ResetTarget target : TARGETS) {
            Structure structure = registry.get(target.structureKey()).map(Holder::value).orElse(null);
            if (structure == null) {
                continue;
            }
            StructureStart start = server.structureManager().getStructureAt(pos, structure);
            if (start.isValid()) {
                return new FoundStructure(target, start);
            }
        }
        return null;
    }

    private static boolean hasActiveBoss(ServerLevel server, BoundingBox box) {
        AABB area = AABB.of(box).inflate(4.0);
        for (Entity entity : server.getEntities((Entity) null, area, Entity::isAlive)) {
            if (entity instanceof WitchbossEntity
                    || entity instanceof MothbossEntity
                    || entity instanceof NamelessEntity
                    || entity instanceof PuppetOfYivaNemorEntity) {
                return true;
            }
        }
        return false;
    }

    private static boolean resetInPlace(ServerLevel server, ResetTarget target, StructureStart start) {
        StructureTemplate template = server.getServer().getStructureManager().get(target.templateId()).orElse(null);
        if (template == null) {
            return false;
        }
        BoundingBox box = start.getBoundingBox();

        // 清理结构内旧的本模组实体（NPC、召唤体、结构小怪等），保留玩家与其他模组实体。
        AABB entityArea = AABB.of(box).inflate(2.0);
        for (Entity entity : server.getEntities((Entity) null, entityArea, e -> !(e instanceof Player))) {
            Identifier id = EntityType.getKey(entity.getType());
            if ("saphyra_reborn".equals(id.getNamespace())) {
                entity.discard();
            }
        }

        // 清空结构内旧容器，避免模板覆盖箱子时掉落残留物品。
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = box.minX(); x <= box.maxX(); x++) {
            for (int y = box.minY(); y <= box.maxY(); y++) {
                for (int z = box.minZ(); z <= box.maxZ(); z++) {
                    cursor.set(x, y, z);
                    BlockEntity be = server.getBlockEntity(cursor);
                    if (be instanceof Clearable clearable) {
                        clearable.clearContent();
                    }
                }
            }
        }

        boolean placed = false;
        for (StructurePiece piece : start.getPieces()) {
            if (piece instanceof PoolElementStructurePiece poolPiece) {
                BlockPos origin = poolPiece.getPosition();
                StructurePlaceSettings settings = new StructurePlaceSettings()
                        .setRotation(poolPiece.getRotation())
                        .setMirror(Mirror.NONE)
                        .setIgnoreEntities(false)
                        .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
                template.placeInWorld(server, origin, origin, settings, server.getRandom(), Block.UPDATE_CLIENTS);
                placed = true;
            }
        }
        return placed;
    }

    private static String structureKey(ServerLevel server, ResetTarget target, BoundingBox box) {
        return server.dimension().identifier() + "|" + target.structureKey().identifier()
                + "|" + box.minX() + "," + box.minY() + "," + box.minZ();
    }

    private static ResetTarget target(String structurePath, String templatePath, String nameKey) {
        return new ResetTarget(
                ResourceKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath("saphyra_reborn", structurePath)),
                Identifier.fromNamespaceAndPath("saphyra_reborn", templatePath),
                nameKey
        );
    }

    private record ResetTarget(ResourceKey<Structure> structureKey, Identifier templateId, String nameKey) {}

    private record FoundStructure(ResetTarget target, StructureStart start) {}

    private record PendingConfirm(String structureKey, long expireTick) {}
}
