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
import com.hp.saphyrareborn.entity.SaphyraDialog2Entity;
import com.hp.saphyrareborn.init.MokelsBossfightSaphyraModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

public class WellItSeemeth2Procedure {
    public static void execute(LevelAccessor world, Entity entity) {
        if (entity == null) {
            return;
        }
        MokelsBossfightSaphyraMod.queueServerWork(40, () -> {
            if (entity.isAlive()) {
                if (!world.isClientSide() && world.getServer() != null) {
                    StoryDialog.sayNear(world, entity, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.ca8154d1a039"));
                }
                MokelsBossfightSaphyraMod.queueServerWork(80, () -> {
                    if (entity.isAlive()) {
                        if (entity instanceof SaphyraDialog2Entity) {
                            ((SaphyraDialog2Entity)entity).setAnimation("posing");
                        }
                        if (!world.isClientSide() && world.getServer() != null) {
                            StoryDialog.sayNear(world, entity, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.f3b88d7bf2e3"));
                        }
                        MokelsBossfightSaphyraMod.queueServerWork(200, () -> {
                            if (entity.isAlive()) {
                                if (!world.isClientSide() && world.getServer() != null) {
                                    StoryDialog.sayNear(world, entity, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.1add17851b8a"));
                                }
                                MokelsBossfightSaphyraMod.queueServerWork(80, () -> {
                                    if (entity.isAlive()) {
                                        if (!world.isClientSide() && world.getServer() != null) {
                                            StoryDialog.sayNear(world, entity, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.540120059876"));
                                        }
                                        MokelsBossfightSaphyraMod.queueServerWork(80, () -> {
                                            if (entity.isAlive()) {
                                                if (!world.isClientSide() && world.getServer() != null) {
                                                    StoryDialog.sayNear(world, entity, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.7028a76586ef"));
                                                }
                                                MokelsBossfightSaphyraMod.queueServerWork(120, () -> {
                                                    if (entity.isAlive()) {
                                                        if (!world.isClientSide() && world.getServer() != null) {
                                                            StoryDialog.sayNear(world, entity, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.503d04e75432"));
                                                        }
                                                        MokelsBossfightSaphyraMod.queueServerWork(200, () -> {
                                                            if (entity.isAlive()) {
                                                                if (!world.isClientSide() && world.getServer() != null) {
                                                                    StoryDialog.sayNear(world, entity, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.0d31cc530fd1"));
                                                                }
                                                                MokelsBossfightSaphyraMod.queueServerWork(20, () -> {
                                                                    if (world instanceof ServerLevel) {
                                                                        ServerLevel _level1 = (ServerLevel)world;
                                                                        ItemEntity entityToSpawn = new ItemEntity((Level)_level1, entity.getX(), entity.getY(), entity.getZ(), new ItemStack((ItemLike)MokelsBossfightSaphyraModItems.KEY_4.get()));
                                                                        entityToSpawn.setPickUpDelay(0);
                                                                        entityToSpawn.setUnlimitedLifetime();
                                                                        _level1.addFreshEntity((Entity)entityToSpawn);
                                                                    }
                                                                });
                                                                MokelsBossfightSaphyraMod.queueServerWork(80, () -> {
                                                                    if (entity.isAlive()) {
                                                                        if (!world.isClientSide() && world.getServer() != null) {
                                                                            StoryDialog.sayNear(world, entity, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.8acbeff166c3"));
                                                                        }
                                                                        MokelsBossfightSaphyraMod.queueServerWork(180, () -> {
                                                                            if (entity.isAlive()) {
                                                                                if (!world.isClientSide() && world.getServer() != null) {
                                                                                    StoryDialog.sayNear(world, entity, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.2c87d4eec678"));
                                                                                }
                                                                                MokelsBossfightSaphyraMod.queueServerWork(80, () -> {
                                                                                    if (entity.isAlive() && !world.isClientSide() && world.getServer() != null) {
                                                                                        StoryDialog.sayNear(world, entity, StoryDialog.DIALOG_RADIUS, (Component)Component.translatable("text.saphyra_reborn.hardcoded.10652f2249cd"));
                                                                                    }
                                                                                });
                                                                            }
                                                                        });
                                                                    }
                                                                });
                                                            }
                                                        });
                                                    }
                                                });
                                            }
                                        });
                                    }
                                });
                            }
                        });
                    }
                });
            }
        });
    }
}






















