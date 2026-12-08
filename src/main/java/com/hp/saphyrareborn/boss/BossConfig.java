package com.hp.saphyrareborn.boss;

import net.minecraftforge.common.ForgeConfigSpec;

public final class BossConfig {
    public static final ForgeConfigSpec SPEC;
    public static final Entry WITCHBOSS;
    public static final Entry MOTHBOSS;
    public static final Entry NAMELESS;
    public static final Entry PUPPET;
    public static final Entry PUTRID_ROSE;
    public static final ForgeConfigSpec.BooleanValue NAMELESS_PHASE2_ENABLED;
    public static final ForgeConfigSpec.DoubleValue NAMELESS_PHASE2_RATIO;
    public static final ForgeConfigSpec.DoubleValue NAMELESS_PHASE2_CADENCE;
    public static final ForgeConfigSpec.DoubleValue NAMELESS_SHIELD_BREAK_RATIO;
    public static final ForgeConfigSpec.IntValue NAMELESS_STAGGER_TICKS;
    public static final ForgeConfigSpec.BooleanValue MOTH_PHASE2_ENABLED;
    public static final ForgeConfigSpec.DoubleValue MOTH_PHASE2_RATIO;
    public static final ForgeConfigSpec.DoubleValue MOTH_PHASE2_CADENCE;
    public static final ForgeConfigSpec.DoubleValue MOTH_PHASE2_NEW_SKILL_CHANCE;
    public static final ForgeConfigSpec.BooleanValue WITCH_PHASE2_ENABLED;
    public static final ForgeConfigSpec.DoubleValue WITCH_PHASE2_RATIO;
    public static final ForgeConfigSpec.DoubleValue WITCH_PHASE2_CADENCE;
    public static final ForgeConfigSpec.DoubleValue WITCH_PHASE2_NEW_SKILL_CHANCE;
    public static final ForgeConfigSpec.BooleanValue PUPPET_PHASE2_ENABLED;
    public static final ForgeConfigSpec.DoubleValue PUPPET_PHASE2_RATIO;
    public static final ForgeConfigSpec.DoubleValue PUPPET_PHASE2_CADENCE;
    public static final ForgeConfigSpec.DoubleValue PUPPET_PHASE2_NEW_SKILL_CHANCE;
    public static final ForgeConfigSpec.BooleanValue STRUCTURE_RESET_ENABLED;
    public static final ForgeConfigSpec.IntValue STRUCTURE_RESET_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.BooleanValue STRUCTURE_RESET_REQUIRE_OP;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Boss 属性，只在 Boss 首次进入世界时写入一次，之后指令、KubeJS 或增益做的调整不会被覆盖。",
                "技能伤害 = attack_damage × 技能倍率。").push("bosses");
        WITCHBOSS = new Entry(builder, "witchboss", 600.0, 14.0, 0.0);
        MOTHBOSS = new Entry(builder, "mothboss", 600.0, 14.0, 0.0);
        NAMELESS = new Entry(builder, "nameless", 450.0, 14.0, 0.0);
        PUPPET = new Entry(builder, "puppet_of_yiva_nemor", 300.0, 14.0, 0.0);
        PUTRID_ROSE = new Entry(builder, "putrid_rose", 1000.0, 0.0, 0.0);
        builder.push("nameless_mechanics");
        NAMELESS_PHASE2_ENABLED = builder.comment("是否启用无名守门人二阶段").define("phase2_enabled", true);
        NAMELESS_PHASE2_RATIO = builder.comment("血量低于最大生命的该比例时进入二阶段").defineInRange("phase2_health_ratio", 0.5, 0.01, 0.99);
        NAMELESS_PHASE2_CADENCE = builder.comment("二阶段出招节奏倍率，越小出招越快").defineInRange("phase2_cadence", 0.75, 0.3, 1.0);
        NAMELESS_SHIELD_BREAK_RATIO = builder.comment("举盾期间累计被格挡伤害达到最大生命的该比例时破防，0 为关闭").defineInRange("shield_break_ratio", 0.06, 0.0, 1.0);
        NAMELESS_STAGGER_TICKS = builder.comment("破防硬直时长（tick）").defineInRange("stagger_ticks", 60, 10, 400);
        builder.pop();
        builder.push("mothboss_mechanics");
        MOTH_PHASE2_ENABLED = builder.comment("是否启用象牙恶魔二阶段").define("phase2_enabled", true);
        MOTH_PHASE2_RATIO = builder.comment("血量低于最大生命的该比例时进入二阶段").defineInRange("phase2_health_ratio", 0.5, 0.01, 0.99);
        MOTH_PHASE2_CADENCE = builder.comment("二阶段出招节奏倍率，越小出招越快").defineInRange("phase2_cadence", 0.75, 0.3, 1.0);
        MOTH_PHASE2_NEW_SKILL_CHANCE = builder.comment("二阶段每个出招节点改用新招（突刺、三连斩、格挡反击）的概率").defineInRange("phase2_new_skill_chance", 0.34, 0.0, 1.0);
        builder.pop();
        builder.push("witchboss_mechanics");
        WITCH_PHASE2_ENABLED = builder.comment("是否启用萨菲拉二阶段").define("phase2_enabled", true);
        WITCH_PHASE2_RATIO = builder.comment("血量低于最大生命的该比例时进入二阶段").defineInRange("phase2_health_ratio", 0.5, 0.01, 0.99);
        WITCH_PHASE2_CADENCE = builder.comment("二阶段出招节奏倍率，越小出招越快").defineInRange("phase2_cadence", 0.75, 0.3, 1.0);
        WITCH_PHASE2_NEW_SKILL_CHANCE = builder.comment("二阶段每个出招节点改用新招（法杖三连、跳劈、旋转追斩）的概率").defineInRange("phase2_new_skill_chance", 0.34, 0.0, 1.0);
        builder.pop();
        builder.push("puppet_mechanics");
        PUPPET_PHASE2_ENABLED = builder.comment("是否启用伊瓦的傀儡二阶段").define("phase2_enabled", true);
        PUPPET_PHASE2_RATIO = builder.comment("血量低于最大生命的该比例时进入二阶段").defineInRange("phase2_health_ratio", 0.5, 0.01, 0.99);
        PUPPET_PHASE2_CADENCE = builder.comment("二阶段出招节奏倍率，越小出招越快").defineInRange("phase2_cadence", 0.75, 0.3, 1.0);
        PUPPET_PHASE2_NEW_SKILL_CHANCE = builder.comment("二阶段每个出招节点改用新招（炎狱双斩、十字炎刑）的概率").defineInRange("phase2_new_skill_chance", 0.34, 0.0, 1.0);
        builder.pop();
        builder.pop();
        builder.comment("多人服剧情结构重置配置（手持任意阶段赤日印记潜行右键触发）").push("structure_reset");
        STRUCTURE_RESET_ENABLED = builder.comment("是否允许玩家使用赤日印记潜行右键重置当前所在的本模组结构").define("enabled", true);
        STRUCTURE_RESET_COOLDOWN_SECONDS = builder.comment("同一座结构两次重置之间的冷却时间（秒），0 为无冷却").defineInRange("cooldown_seconds", 60, 0, 86400);
        STRUCTURE_RESET_REQUIRE_OP = builder.comment("是否仅允许管理员（权限等级 >= 2）执行结构重置").define("require_op", false);
        builder.pop();
        SPEC = builder.build();
    }

    private BossConfig() {
    }

    public static final class Entry {
        public final ForgeConfigSpec.DoubleValue maxHealth;
        public final ForgeConfigSpec.DoubleValue attackDamage;
        public final ForgeConfigSpec.DoubleValue armor;

        Entry(ForgeConfigSpec.Builder builder, String name, double health, double attack, double armor) {
            builder.push(name);
            this.maxHealth = builder.defineInRange("max_health", health, 1.0, 1.0E6);
            this.attackDamage = builder.defineInRange("attack_damage", attack, 0.0, 1.0E5);
            this.armor = builder.defineInRange("armor", armor, 0.0, 30.0);
            builder.pop();
        }
    }
}
