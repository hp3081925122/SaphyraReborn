package com.hp.saphyrareborn.boss;

import com.hp.saphyrareborn.entity.MothbossEntity;
import com.hp.saphyrareborn.entity.NamelessEntity;
import com.hp.saphyrareborn.entity.PuppetOfYivaNemorEntity;
import com.hp.saphyrareborn.entity.PutridRoseEntity;
import com.hp.saphyrareborn.entity.WitchbossEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.hp.hpslib.entity.HpsCombatUtil;
import org.hp.hpslib.entity.HpsEntityAttributes;

// 首领基础属性一次性初始化与技能倍率伤害入口，委托 HPSlib 统一处理。
@Mod.EventBusSubscriber(modid = "saphyra_reborn")
public final class BossAttributes {
    public static final double SKILL_BASE_DAMAGE = 14.0;
    private static final String APPLIED_KEY = "SaphyraConfigApplied";

    private BossAttributes() {
    }

    public static float skillDamage(Entity caster, double multiplier) {
        return HpsCombatUtil.scaledSkillDamage(caster, multiplier, SKILL_BASE_DAMAGE);
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof LivingEntity boss)) {
            return;
        }
        BossConfig.Entry entry = entryFor(boss);
        if (entry == null) {
            return;
        }
        HpsEntityAttributes.applyBaseStatsOnce(
                boss,
                APPLIED_KEY,
                entry.maxHealth.get(),
                entry.attackDamage.get(),
                entry.armor.get(),
                Double.NaN,
                Double.NaN,
                true
        );
    }

    private static BossConfig.Entry entryFor(LivingEntity entity) {
        if (entity instanceof WitchbossEntity) {
            return BossConfig.WITCHBOSS;
        }
        if (entity instanceof MothbossEntity) {
            return BossConfig.MOTHBOSS;
        }
        if (entity instanceof NamelessEntity) {
            return BossConfig.NAMELESS;
        }
        if (entity instanceof PuppetOfYivaNemorEntity) {
            return BossConfig.PUPPET;
        }
        if (entity instanceof PutridRoseEntity) {
            return BossConfig.PUTRID_ROSE;
        }
        return null;
    }
}
