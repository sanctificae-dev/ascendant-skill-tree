package com.ascendtree;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.common.NeoForgeMod;

/** Turns saved data into attribute modifiers. Safe to call as often as needed. */
public final class Effects {
    public static void apply(ServerPlayer player) {
        SkillData data = player.getData(AscendTree.DATA);
        float health = player.getHealth();

        for (Skill s : Skill.values()) {
            int rank = data.ranks[s.ordinal()];
            set(player, s.attribute, AscendTree.id("skill/" + s.key),
                    rank * s.perRank * Skill.potency(data.ascension), s.operation);
            set(player, s.bonus, AscendTree.id("evolved/" + s.key),
                    s.evolved(data.ascension) ? rank * s.bonusPerRank : 0, s.bonusOperation);
        }
        // Two full hearts (4 health) per Ascension
        set(player, Attributes.MAX_HEALTH, AscendTree.id("ascension_hearts"),
                data.ascension * 4.0, AttributeModifier.Operation.ADD_VALUE);
        // Removes the flight modifier left on players by the earlier version
        set(player, NeoForgeMod.CREATIVE_FLIGHT, AscendTree.id("transcendence"),
                0, AttributeModifier.Operation.ADD_VALUE);

        player.setHealth(Math.min(health, player.getMaxHealth()));
    }

    private static void set(ServerPlayer player, Holder<Attribute> attribute, ResourceLocation id,
                            double amount, AttributeModifier.Operation op) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        instance.removeModifier(id);
        if (amount != 0) instance.addPermanentModifier(new AttributeModifier(id, amount, op));
    }
}
