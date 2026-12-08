/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.LevelAccessor
 */
package com.hp.saphyrareborn.procedures;

import com.hp.saphyrareborn.MokelsBossfightSaphyraMod;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class MarleneDialog2Procedure {
    public static void execute(LevelAccessor world, Entity entity) {
        if (entity == null) {
            return;
        }
        if (entity.isAlive() && !world.isClientSide() && world.getServer() != null) {
            StoryDialog.sayNear(world, entity, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.24eba98311a1"));
        }
        MokelsBossfightSaphyraMod.queueServerWork(60, () -> {
            if (entity.isAlive() && !world.isClientSide() && world.getServer() != null) {
                StoryDialog.sayNear(world, entity, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.6c16af8781b5"));
            }
            MokelsBossfightSaphyraMod.queueServerWork(140, () -> {
                if (entity.isAlive() && !world.isClientSide() && world.getServer() != null) {
                    StoryDialog.sayNear(world, entity, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.67d689daa281"));
                }
            });
        });
    }
}






















