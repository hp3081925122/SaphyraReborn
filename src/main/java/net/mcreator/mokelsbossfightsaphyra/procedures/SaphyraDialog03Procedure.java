/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.item.ItemEntity
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.LevelAccessor
 */
package com.hp.saphyrareborn.procedures;

import com.hp.saphyrareborn.MokelsBossfightSaphyraMod;
import com.hp.saphyrareborn.init.MokelsBossfightSaphyraModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

public class SaphyraDialog03Procedure {
    public static void execute(LevelAccessor world, double x, double z, Entity entity) {
        if (entity == null) {
            return;
        }
        if (!world.isClientSide() && world.getServer() != null) {
            StoryDialog.sayNear(world, x, entity.getY(), z, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.1797993a1912"));
        }
        MokelsBossfightSaphyraMod.queueServerWork(80, () -> {
            if (entity.isAlive() && !world.isClientSide() && world.getServer() != null) {
                StoryDialog.sayNear(world, x, entity.getY(), z, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.323863bfc608"));
            }
            MokelsBossfightSaphyraMod.queueServerWork(100, () -> {
                if (entity.isAlive() && !world.isClientSide() && world.getServer() != null) {
                    StoryDialog.sayNear(world, x, entity.getY(), z, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.6d83a0c9b779"));
                }
                MokelsBossfightSaphyraMod.queueServerWork(140, () -> {
                    if (entity.isAlive() && !world.isClientSide() && world.getServer() != null) {
                        StoryDialog.sayNear(world, x, entity.getY(), z, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.32e124674e1e"));
                    }
                    MokelsBossfightSaphyraMod.queueServerWork(80, () -> {
                        if (entity.isAlive() && !world.isClientSide() && world.getServer() != null) {
                            StoryDialog.sayNear(world, x, entity.getY(), z, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.53725027b257"));
                        }
                        MokelsBossfightSaphyraMod.queueServerWork(100, () -> {
                            if (entity.isAlive() && !world.isClientSide() && world.getServer() != null) {
                                StoryDialog.sayNear(world, x, entity.getY(), z, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.5e76359dd941"));
                            }
                            MokelsBossfightSaphyraMod.queueServerWork(120, () -> {
                                if (entity.isAlive() && !world.isClientSide() && world.getServer() != null) {
                                    StoryDialog.sayNear(world, x, entity.getY(), z, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.911b6172a72e"));
                                }
                                MokelsBossfightSaphyraMod.queueServerWork(80, () -> {
                                    if (entity.isAlive() && !world.isClientSide() && world.getServer() != null) {
                                        StoryDialog.sayNear(world, x, entity.getY(), z, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.68f988765128"));
                                    }
                                    final double dropX = entity.getX();
                                    final double dropY = entity.getY();
                                    final double dropZ = entity.getZ();
                                    MokelsBossfightSaphyraMod.queueServerWork(20, () -> {
                                        if (world instanceof ServerLevel _level1) {
                                            for (int drop = 0; drop < 2; drop++) {
                                                ItemEntity entityToSpawn = new ItemEntity((Level)_level1, dropX, dropY, dropZ, new ItemStack((ItemLike)MokelsBossfightSaphyraModItems.HALLOWED_KEY_2.get()));
                                                entityToSpawn.setPickUpDelay(0);
                                                entityToSpawn.setUnlimitedLifetime();
                                                _level1.addFreshEntity((Entity)entityToSpawn);
                                            }
                                        }
                                    });
                                    MokelsBossfightSaphyraMod.queueServerWork(120, () -> {
                                        if (entity.isAlive() && !world.isClientSide() && world.getServer() != null) {
                                            StoryDialog.sayNear(world, x, entity.getY(), z, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.3a9db853bb56"));
                                        }
                                        MokelsBossfightSaphyraMod.queueServerWork(120, () -> {
                                            if (entity.isAlive() && !world.isClientSide() && world.getServer() != null) {
                                                StoryDialog.sayNear(world, x, entity.getY(), z, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.04421a79aaa0"));
                                            }
                                        });
                                    });
                                });
                            });
                        });
                    });
                });
            });
        });
    }
}






















