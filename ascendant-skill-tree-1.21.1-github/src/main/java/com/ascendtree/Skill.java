package com.ascendtree;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import static net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
import static net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE;

/**
 * 10 skills x 25 ranks = 250 points. Each Ascension makes every skill 25% stronger,
 * and "evolves" specific skills, which gain a new name and a second effect.
 * Order matters: parents must come before children, and saves use the order.
 */
public enum Skill {
    VITALITY(-1, Items.GOLDEN_APPLE, "vitality", Attributes.MAX_HEALTH, 0.4, ADD_VALUE,
            3, Attributes.OXYGEN_BONUS, 0.12, ADD_VALUE),

    MIGHT(0, Items.IRON_SWORD, "might", Attributes.ATTACK_DAMAGE, 0.03, ADD_MULTIPLIED_BASE,
            1, Attributes.SWEEPING_DAMAGE_RATIO, 0.02, ADD_VALUE),
    GUARD(0, Items.IRON_CHESTPLATE, "guard", Attributes.ARMOR, 0.3, ADD_VALUE,
            2, Attributes.ARMOR_TOUGHNESS, 0.2, ADD_VALUE),
    MINER(0, Items.IRON_PICKAXE, "miner", Attributes.BLOCK_BREAK_SPEED, 0.02, ADD_MULTIPLIED_BASE,
            1, Attributes.SUBMERGED_MINING_SPEED, 0.02, ADD_VALUE),

    FRENZY(1, Items.BLAZE_POWDER, "frenzy", Attributes.ATTACK_SPEED, 0.012, ADD_MULTIPLIED_BASE,
            4, Attributes.ENTITY_INTERACTION_RANGE, 0.04, ADD_VALUE),
    POISE(2, Items.ANVIL, "poise", Attributes.KNOCKBACK_RESISTANCE, 0.012, ADD_VALUE,
            5, Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, 0.024, ADD_VALUE),
    STRIDE(3, Items.FEATHER, "stride", Attributes.MOVEMENT_SPEED, 0.006, ADD_MULTIPLIED_BASE,
            3, Attributes.STEP_HEIGHT, 0.02, ADD_VALUE),

    IMPACT(4, Items.PISTON, "impact", Attributes.ATTACK_KNOCKBACK, 0.03, ADD_VALUE,
            7, Attributes.ATTACK_DAMAGE, 0.12, ADD_VALUE),
    TEMPERED(5, Items.MAGMA_CREAM, "tempered", Attributes.BURNING_TIME, -0.012, ADD_MULTIPLIED_BASE,
            8, Attributes.MAX_HEALTH, 0.4, ADD_VALUE),
    FORTUNE(6, Items.EMERALD, "fortune", Attributes.LUCK, 0.08, ADD_VALUE,
            6, Attributes.BLOCK_INTERACTION_RANGE, 0.08, ADD_VALUE);

    public static final int MAX_RANK = 25;
    public static final int REQUIRED_PARENT_RANK = 10;

    public final int parent;
    public final Item icon;
    public final String key;
    public final Holder<Attribute> attribute;
    public final double perRank;
    public final Operation operation;
    public final int evolveAt;
    public final Holder<Attribute> bonus;
    public final double bonusPerRank;
    public final Operation bonusOperation;

    Skill(int parent, Item icon, String key, Holder<Attribute> attribute, double perRank, Operation operation,
          int evolveAt, Holder<Attribute> bonus, double bonusPerRank, Operation bonusOperation) {
        this.parent = parent;
        this.icon = icon;
        this.key = key;
        this.attribute = attribute;
        this.perRank = perRank;
        this.operation = operation;
        this.evolveAt = evolveAt;
        this.bonus = bonus;
        this.bonusPerRank = bonusPerRank;
        this.bonusOperation = bonusOperation;
    }

    public boolean evolved(int ascension) {
        return ascension >= evolveAt;
    }

    public static double potency(int ascension) {
        return 1.0 + 0.25 * ascension;
    }

    public String nameKey(int ascension) {
        return "skill.ascendtree." + key + (evolved(ascension) ? ".evolved" : "");
    }
}
